package com.kaan.cortex

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import com.arm.aichat.InferenceEngine.State
import com.arm.aichat.UnsupportedArchitectureException
import com.arm.aichat.gguf.GgufMetadataReader
import com.arm.aichat.isModelLoaded
import com.kaan.cortex.data.SettingsRepository
import com.kaan.cortex.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val engine: InferenceEngine = AiChat.getInferenceEngine(application)

    val engineState: StateFlow<State> = engine.state

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _modelName = MutableStateFlow<String?>(null)
    val modelName: StateFlow<String?> = _modelName.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _errorEvent = MutableStateFlow<String?>(null)
    val errorEvent: StateFlow<String?> = _errorEvent.asStateFlow()

    val systemPrompt: StateFlow<String> = settingsRepo.systemPrompt
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val predictLength: StateFlow<Int> = settingsRepo.predictLength
        .stateIn(viewModelScope, SharingStarted.Eagerly, 512)

    val isModelReady: StateFlow<Boolean> = engineState
        .combine(_modelName) { state, name -> state.isModelLoaded && name != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private var generationJob: Job? = null

    init {
        // Try to silently reload the last used model on launch.
        restoreLastModel()
    }

    /** Small helper exception used to grab a single Flow value without extra deps. */
    private class StopCollecting : Exception()

    private fun restoreLastModel() {
        viewModelScope.launch {
            val path = firstOrNull(settingsRepo.lastModelPath)
            val name = firstOrNull(settingsRepo.lastModelName)
            if (path != null && name != null && File(path).exists()) {
                loadModelFromFile(File(path), name)
            }
        }
    }

    private suspend fun <T> firstOrNull(flow: kotlinx.coroutines.flow.Flow<T>): T? {
        var result: T? = null
        try {
            flow.collect {
                result = it
                throw StopCollecting()
            }
        } catch (e: StopCollecting) {
            // expected, we only wanted the first emission
        }
        return result
    }

    fun onModelFilePicked(uri: Uri) {
        _isBusy.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val metadata = context.contentResolver.openInputStream(uri)?.use {
                    GgufMetadataReader.create().readStructuredMetadata(it)
                }
                val niceName = metadata?.let { m ->
                    m.basic.name?.let { n -> m.basic.sizeLabel?.let { s -> "$n-$s" } ?: n }
                } ?: queryDisplayName(uri) ?: "model-${System.currentTimeMillis()}"

                val fileName = if (niceName.endsWith(".gguf")) niceName else "$niceName.gguf"
                val modelsDir = File(context.filesDir, "models").apply { if (!exists()) mkdirs() }
                val destFile = File(modelsDir, fileName)

                if (!destFile.exists()) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output -> input.copyTo(output) }
                    }
                }

                loadModelFromFile(destFile, fileName)
                settingsRepo.setLastModel(destFile.path, fileName)
            } catch (e: UnsupportedArchitectureException) {
                _errorEvent.value = "That GGUF file's architecture isn't supported."
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Failed to load model", e)
                _errorEvent.value = "Couldn't load that model: ${e.message ?: "unknown error"}"
            } finally {
                _isBusy.value = false
            }
        }
    }

    private suspend fun loadModelFromFile(file: File, name: String) {
        withContext(Dispatchers.IO) {
            engine.loadModel(file.path)
            engine.setSystemPrompt(systemPrompt.value.ifBlank { com.kaan.cortex.data.DEFAULT_SYSTEM_PROMPT })
        }
        _modelName.value = name
    }

    private fun queryDisplayName(uri: Uri): String? {
        val context = getApplication<Application>()
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isBusy.value) return

        _messages.value = _messages.value + ChatMessage(text = trimmed, isUser = true)
        val assistantMsg = ChatMessage(text = "", isUser = false)
        _messages.value = _messages.value + assistantMsg
        _isBusy.value = true

        val buffer = StringBuilder()
        generationJob = viewModelScope.launch(Dispatchers.Default) {
            engine.sendUserPrompt(trimmed, predictLength.value)
                .onCompletion { cause ->
                    withContext(Dispatchers.Main) {
                        _isBusy.value = false
                        if (cause != null && cause !is kotlinx.coroutines.CancellationException) {
                            _errorEvent.value = "Generation stopped: ${cause.message ?: "error"}"
                        }
                    }
                }
                .collect { token ->
                    buffer.append(token)
                    withContext(Dispatchers.Main) {
                        val current = _messages.value
                        val lastIndex = current.size - 1
                        if (lastIndex >= 0 && !current[lastIndex].isUser) {
                            _messages.value = current.toMutableList().also {
                                it[lastIndex] = it[lastIndex].copy(text = buffer.toString())
                            }
                        }
                    }
                }
        }
    }

    fun stopGenerating() {
        generationJob?.cancel()
        _isBusy.value = false
    }

    fun updateSystemPrompt(prompt: String) {
        viewModelScope.launch {
            settingsRepo.setSystemPrompt(prompt)
            if (isModelReady.value) {
                withContext(Dispatchers.IO) {
                    engine.setSystemPrompt(prompt.ifBlank { com.kaan.cortex.data.DEFAULT_SYSTEM_PROMPT })
                }
            }
        }
    }

    fun updatePredictLength(length: Int) {
        viewModelScope.launch { settingsRepo.setPredictLength(length) }
    }

    fun clearChat() {
        generationJob?.cancel()
        _messages.value = emptyList()
        _isBusy.value = false
    }

    fun consumeError() {
        _errorEvent.value = null
    }

    override fun onCleared() {
        generationJob?.cancel()
        engine.destroy()
        super.onCleared()
    }
}
