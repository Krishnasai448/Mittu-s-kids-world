package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.MittuAppScaffold
import com.example.ui.theme.MittuKidsTheme
import com.example.ui.viewmodel.MittuViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as MittuApplication).container

        setContent {
            val vm: MittuViewModel = viewModel(
                factory = MittuViewModel.Factory(
                    repository = container.repository,
                    audioEngine = container.audioEngine,
                    voiceEngine = container.voiceEngine,
                    speechHelper = container.speechHelper
                )
            )
            val state by vm.uiState.collectAsStateWithLifecycle()

            // Pause music & voice immediately when app moves to background or receives an incoming call
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> vm.onLifecyclePause()
                        Lifecycle.Event.ON_RESUME -> vm.onLifecycleResume()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            MittuKidsTheme(language = state.settings.language) {
                MittuAppScaffold(
                    state = state,
                    viewModel = vm,
                    onToggleLockTask = { enable ->
                        runCatching {
                            if (enable) startLockTask() else stopLockTask()
                        }
                    }
                )
            }
        }
    }
}
