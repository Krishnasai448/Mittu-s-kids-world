package com.example

import android.app.Application
import com.example.audio.ProceduralAudioEngine
import com.example.audio.SpeechRecognizerHelper
import com.example.audio.VoiceEngine
import com.example.data.local.MittuDatabase
import com.example.data.local.MittuPreferences
import com.example.data.local.MittuRepository

class AppContainer(application: Application) {
    val database: MittuDatabase by lazy { MittuDatabase.getInstance(application) }
    val preferences: MittuPreferences by lazy { MittuPreferences(application) }
    val repository: MittuRepository by lazy {
        MittuRepository(application, database.mittuDao(), preferences)
    }
    val audioEngine: ProceduralAudioEngine by lazy { ProceduralAudioEngine(application) }
    val voiceEngine: VoiceEngine by lazy { VoiceEngine(application) }
    val speechHelper: SpeechRecognizerHelper by lazy { SpeechRecognizerHelper(application) }
}

class MittuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
