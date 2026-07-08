package com.kaan.cortex

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIntoContainer
import androidx.compose.animation.slideOutOfContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kaan.cortex.data.DEFAULT_SYSTEM_PROMPT
import com.kaan.cortex.ui.chat.ChatScreen
import com.kaan.cortex.ui.settings.SettingsScreen
import com.kaan.cortex.ui.theme.CortexTheme

private const val ROUTE_CHAT = "chat"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    private val pickGgufFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.onModelFilePicked(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CortexTheme {
                val navController = rememberNavController()
                CortexNavGraph(
                    navController = navController,
                    viewModel = viewModel,
                    onPickModel = { pickGgufFile.launch(arrayOf("*/*")) }
                )
            }
        }
    }
}

@Composable
private fun CortexNavGraph(
    navController: NavHostController,
    viewModel: ChatViewModel,
    onPickModel: () -> Unit,
) {
    val messages by viewModel.messages.collectAsState()
    val modelName by viewModel.modelName.collectAsState()
    val isModelReady by viewModel.isModelReady.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val systemPrompt by viewModel.systemPrompt.collectAsState()
    val predictLength by viewModel.predictLength.collectAsState()
    val errorEvent by viewModel.errorEvent.collectAsState()

    val context = LocalContext.current
    LaunchedEffect(errorEvent) {
        errorEvent?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.consumeError()
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_CHAT,
        modifier = Modifier,
        enterTransition = { fadeSlideIn() },
        exitTransition = { fadeSlideOut() },
        popEnterTransition = { fadeSlideIn() },
        popExitTransition = { fadeSlideOut() },
    ) {
        composable(ROUTE_CHAT) {
            ChatScreen(
                messages = messages,
                modelName = modelName,
                isModelReady = isModelReady,
                isBusy = isBusy,
                onSend = viewModel::sendMessage,
                onStop = viewModel::stopGenerating,
                onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                onPickModel = onPickModel,
            )
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(
                systemPrompt = systemPrompt,
                defaultSystemPrompt = DEFAULT_SYSTEM_PROMPT,
                modelName = modelName,
                isModelReady = isModelReady,
                isBusy = isBusy,
                predictLength = predictLength,
                onBack = { navController.popBackStack() },
                onSavePrompt = viewModel::updateSystemPrompt,
                onResetPrompt = { viewModel.updateSystemPrompt(DEFAULT_SYSTEM_PROMPT) },
                onPickModel = onPickModel,
                onPredictLengthChange = viewModel::updatePredictLength,
                onClearChat = viewModel::clearChat,
            )
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeSlideIn() =
    fadeIn(animationSpec = tween(220)) +
        slideIntoContainer(
            AnimatedContentTransitionScope.SlideDirection.Start,
            animationSpec = tween(220)
        )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.fadeSlideOut() =
    fadeOut(animationSpec = tween(220)) +
        slideOutOfContainer(
            AnimatedContentTransitionScope.SlideDirection.End,
            animationSpec = tween(220)
        )
