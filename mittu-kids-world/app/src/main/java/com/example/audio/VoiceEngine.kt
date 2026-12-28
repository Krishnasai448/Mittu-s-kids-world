package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.example.core.model.AppLanguage
import com.example.core.model.CompanionCharacter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceEngine(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _voicePackWarning = MutableStateFlow<String?>(null)
    val voicePackWarning: StateFlow<String?> = _voicePackWarning.asStateFlow()

    @Volatile
    var volume: Float = 0.9f

    override fun onInit(status: Int) {
        _isReady.value = status == TextToSpeech.SUCCESS
    }

    fun speak(
        text: String,
        language: AppLanguage,
        character: CompanionCharacter = CompanionCharacter.MITTU,
        queueFlush: Boolean = true
    ) {
        val engine = tts ?: return
        if (!_isReady.value || volume <= 0.01f || text.isBlank()) return

        val desiredLocale = Locale.forLanguageTag(language.ttsLanguageTag)
        val availability = engine.isLanguageAvailable(desiredLocale)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallback = if (language == AppLanguage.ENGLISH) Locale.US else desiredLocale
            val fallbackAvail = engine.isLanguageAvailable(fallback)
            if (fallbackAvail < TextToSpeech.LANG_AVAILABLE) {
                engine.language = Locale.US
                _voicePackWarning.value = language.nativeLabel
            } else {
                engine.language = fallback
                _voicePackWarning.value = null
            }
        } else {
            engine.language = desiredLocale
            _voicePackWarning.value = null
        }

        engine.setPitch(character.pitch)
        engine.setSpeechRate(character.speechRate)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
        }
        val mode = if (queueFlush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        engine.speak(text, mode, params, "mittu_${System.currentTimeMillis()}")
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun clearWarning() {
        _voicePackWarning.value = null
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
