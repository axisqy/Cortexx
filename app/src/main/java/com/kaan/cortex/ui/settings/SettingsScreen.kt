package com.kaan.cortex.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kaan.cortex.ui.theme.AccentEnd
import com.kaan.cortex.ui.theme.AccentStart
import com.kaan.cortex.ui.theme.CortexBackground
import com.kaan.cortex.ui.theme.CortexSurface
import com.kaan.cortex.ui.theme.StatusError
import com.kaan.cortex.ui.theme.StatusOffline
import com.kaan.cortex.ui.theme.StatusReady
import com.kaan.cortex.ui.theme.TextPrimary
import com.kaan.cortex.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    systemPrompt: String,
    defaultSystemPrompt: String,
    modelName: String?,
    isModelReady: Boolean,
    isBusy: Boolean,
    predictLength: Int,
    onBack: () -> Unit,
    onSavePrompt: (String) -> Unit,
    onResetPrompt: () -> Unit,
    onPickModel: () -> Unit,
    onPredictLengthChange: (Int) -> Unit,
    onClearChat: () -> Unit,
) {
    var promptDraft by remember(systemPrompt) { mutableStateOf(systemPrompt) }
    var sliderValue by remember(predictLength) { mutableStateOf(predictLength.toFloat()) }

    Scaffold(
        containerColor = CortexBackground,
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CortexBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            SectionLabel("Model")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CortexSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val statusColor = if (isBusy) StatusOffline else if (isModelReady) StatusReady else StatusOffline
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(statusColor.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isModelReady) StatusReady else StatusOffline)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isModelReady) "Loaded" else "No model",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = modelName ?: "No GGUF model selected yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onPickModel,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentStart,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isModelReady) "Change GGUF file" else "Choose GGUF file")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("System prompt")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CortexSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TextField(
                        value = promptDraft,
                        onValueChange = { promptDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 12,
                        placeholder = { Text("Describe how Cortex should behave…", color = TextSecondary) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = CortexBackground,
                            unfocusedContainerColor = CortexBackground,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = AccentEnd,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onSavePrompt(promptDraft) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentStart,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50),
                        ) { Text("Save prompt") }

                        OutlinedButton(
                            onClick = {
                                promptDraft = defaultSystemPrompt
                                onResetPrompt()
                            },
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("Response length")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CortexSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Max tokens per reply: ${sliderValue.toInt()}",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        onValueChangeFinished = { onPredictLengthChange(sliderValue.toInt()) },
                        valueRange = 64f..2048f,
                        steps = 30,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentEnd,
                            activeTrackColor = AccentStart,
                        )
                    )
                    Text(
                        "Higher values allow longer answers but take more time and memory.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("Conversation")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CortexSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Clear chat history", color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Deletes all messages on screen. The model stays loaded.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextButton(onClick = onClearChat) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = StatusError)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp, top = 4.dp)
    )
}
