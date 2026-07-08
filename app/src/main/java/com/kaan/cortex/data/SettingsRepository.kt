package com.kaan.cortex.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cortex_settings")

const val DEFAULT_SYSTEM_PROMPT =
    "You are Cortex, a helpful, direct AI assistant running entirely offline on the user's phone. " +
        "Keep answers concise and to the point unless asked for detail."

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SYSTEM_PROMPT = stringPreferencesKey("system_prompt")
        val LAST_MODEL_PATH = stringPreferencesKey("last_model_path")
        val LAST_MODEL_NAME = stringPreferencesKey("last_model_name")
        val PREDICT_LENGTH = intPreferencesKey("predict_length")
    }

    val systemPrompt: Flow<String> = context.dataStore.data.map {
        it[Keys.SYSTEM_PROMPT] ?: DEFAULT_SYSTEM_PROMPT
    }

    val lastModelPath: Flow<String?> = context.dataStore.data.map { it[Keys.LAST_MODEL_PATH] }
    val lastModelName: Flow<String?> = context.dataStore.data.map { it[Keys.LAST_MODEL_NAME] }
    val predictLength: Flow<Int> = context.dataStore.data.map { it[Keys.PREDICT_LENGTH] ?: 512 }

    suspend fun setSystemPrompt(prompt: String) {
        context.dataStore.edit { it[Keys.SYSTEM_PROMPT] = prompt }
    }

    suspend fun setLastModel(path: String, name: String) {
        context.dataStore.edit {
            it[Keys.LAST_MODEL_PATH] = path
            it[Keys.LAST_MODEL_NAME] = name
        }
    }

    suspend fun setPredictLength(length: Int) {
        context.dataStore.edit { it[Keys.PREDICT_LENGTH] = length }
    }
}
