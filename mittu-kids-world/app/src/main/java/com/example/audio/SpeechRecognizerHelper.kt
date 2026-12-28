package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.core.model.AppLanguage

sealed interface VoiceListenState {
    data object Idle : VoiceListenState
    data object Listening : VoiceListenState
    data class Result(val transcript: String) : VoiceListenState
    data class Unavailable(val reason: String) : VoiceListenState
}

/**
 * Optional, child-safe SpeechRecognizer helper.
 * - Never listens continuously; starts only after explicit button tap.
 * - Never records, saves, or uploads audio.
 * - Prefers offline recognition when available on device.
 */
class SpeechRecognizerHelper(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = runCatching {
        SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)

    fun startListening(
        language: AppLanguage,
        onState: (VoiceListenState) -> Unit
    ) {
        if (!isAvailable()) {
            onState(VoiceListenState.Unavailable("Voice quiz is not available on this device. You can tap the answer picture instead!"))
            return
        }
        stop()
        val sr = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            ) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            } else {
                SpeechRecognizer.createSpeechRecognizer(context)
            }
        }.getOrNull() ?: run {
            onState(VoiceListenState.Unavailable("Voice service unavailable. Use touch buttons instead."))
            return
        }
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = onState(VoiceListenState.Listening)
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                onState(VoiceListenState.Unavailable("Could not hear clearly. Try again or tap the picture!"))
                stop()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull().orEmpty()
                if (top.isNotBlank()) {
                    onState(VoiceListenState.Result(top))
                } else {
                    onState(VoiceListenState.Idle)
                }
                stop()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.ttsLanguageTag)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        runCatching { sr.startListening(intent) }.onFailure {
            onState(VoiceListenState.Unavailable("Offline speech recognition unavailable. Tap the picture instead!"))
        }
    }

    fun stop() {
        runCatching {
            recognizer?.stopListening()
            recognizer?.destroy()
        }
        recognizer = null
    }
}
