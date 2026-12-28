package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.MelodyTrack
import com.example.audio.ProceduralAudioEngine
import com.example.audio.SoundEffect
import com.example.audio.SpeechRecognizerHelper
import com.example.audio.VoiceEngine
import com.example.audio.VoiceListenState
import com.example.content.AppStrings
import com.example.core.model.AppLanguage
import com.example.core.model.CompanionCharacter
import com.example.core.model.FlowerType
import com.example.core.model.UserSettings
import com.example.core.model.WorldId
import com.example.data.local.AchievementBadgeEntity
import com.example.data.local.ActivityProgressEntity
import com.example.data.local.DailyMissionEntity
import com.example.data.local.GardenFlowerEntity
import com.example.data.local.MittuRepository
import com.example.data.local.PinSecurity
import com.example.data.local.SavedDrawingEntity
import com.example.data.local.UsageLogEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class MittuUiState(
    val settings: UserSettings = UserSettings(),
    val progress: List<ActivityProgressEntity> = emptyList(),
    val totalStarsEarned: Int = 0,
    val availableStars: Int = 0,
    val missions: List<DailyMissionEntity> = emptyList(),
    val badges: List<AchievementBadgeEntity> = emptyList(),
    val gardenFlowers: List<GardenFlowerEntity> = emptyList(),
    val savedDrawings: List<SavedDrawingEntity> = emptyList(),
    val usageLogs: List<UsageLogEntity> = emptyList(),
    val todayUsageMinutes: Int = 0,
    val isBedtimeBlocked: Boolean = false,
    val isScreenLimitReached: Boolean = false,
    val activeSongId: String? = null,
    val activeSongLineRatio: Float = 0f,
    val celebrationText: String? = null,
    val voiceListenState: VoiceListenState = VoiceListenState.Idle
)

class MittuViewModel(
    private val repository: MittuRepository,
    val audioEngine: ProceduralAudioEngine,
    val voiceEngine: VoiceEngine,
    val speechHelper: SpeechRecognizerHelper
) : ViewModel() {

    private val _activeSongId = MutableStateFlow<String?>(null)
    private val _activeSongRatio = MutableStateFlow(0f)
    private val _celebrationText = MutableStateFlow<String?>(null)
    private val _voiceListenState = MutableStateFlow<VoiceListenState>(VoiceListenState.Idle)
    private val _parentOverrideToday = MutableStateFlow(false)

    val voicePackWarning: StateFlow<String?> = voiceEngine.voicePackWarning

    val uiState: StateFlow<MittuUiState> = combine(
        repository.settingsFlow,
        repository.allProgressFlow,
        repository.totalActivityStarsFlow,
        repository.observeTodayMissions(),
        repository.badgesFlow,
        repository.gardenFlowersFlow,
        repository.drawingsFlow,
        repository.usageLogsFlow,
        _activeSongId,
        _activeSongRatio,
        _celebrationText,
        _voiceListenState,
        _parentOverrideToday
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val settings = arr[0] as UserSettings
        @Suppress("UNCHECKED_CAST")
        val progress = arr[1] as List<ActivityProgressEntity>
        val totalEarned = arr[2] as Int
        @Suppress("UNCHECKED_CAST")
        val missions = arr[3] as List<DailyMissionEntity>
        @Suppress("UNCHECKED_CAST")
        val badges = arr[4] as List<AchievementBadgeEntity>
        @Suppress("UNCHECKED_CAST")
        val flowers = arr[5] as List<GardenFlowerEntity>
        @Suppress("UNCHECKED_CAST")
        val drawings = arr[6] as List<SavedDrawingEntity>
        @Suppress("UNCHECKED_CAST")
        val usageLogs = arr[7] as List<UsageLogEntity>
        val activeSong = arr[8] as String?
        val ratio = arr[9] as Float
        val celebration = arr[10] as String?
        val voiceState = arr[11] as VoiceListenState
        val override = arr[12] as Boolean

        val todayKey = repository.todayKey()
        val todayMinutes = usageLogs.firstOrNull { it.dateKey == todayKey }?.durationMinutes ?: 0
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val bedtimeBlocked = !override && settings.bedtimeEnabled &&
            PinSecurity.isBedtimeNow(currentHour, settings.bedtimeStartHour, settings.bedtimeEndHour)
        val limitReached = !override && settings.dailyLimitMinutes > 0 &&
            todayMinutes >= settings.dailyLimitMinutes

        // Sync live engine volumes
        audioEngine.updateLiveMusicVolume(settings.effectiveMusicVolume)
        audioEngine.sfxVolume = settings.effectiveSfxVolume
        voiceEngine.volume = settings.effectiveVoiceVolume

        MittuUiState(
            settings = settings,
            progress = progress,
            totalStarsEarned = totalEarned,
            availableStars = (totalEarned - settings.spentStars).coerceAtLeast(0),
            missions = missions,
            badges = badges,
            gardenFlowers = flowers,
            savedDrawings = drawings,
            usageLogs = usageLogs,
            todayUsageMinutes = todayMinutes,
            isBedtimeBlocked = bedtimeBlocked,
            isScreenLimitReached = limitReached,
            activeSongId = activeSong,
            activeSongLineRatio = ratio,
            celebrationText = celebration,
            voiceListenState = voiceState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MittuUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureTodayMissions()
        }
        // Lightweight foreground usage tracker: logs 1 active minute per 60s
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                if (!audioEngine.isPausedByLifecycle) {
                    repository.addUsageMinute()
                }
            }
        }
    }

    fun playTap() = audioEngine.playSfx(SoundEffect.TAP)

    fun playSfx(effect: SoundEffect) = audioEngine.playSfx(effect)

    fun speak(text: String, character: CompanionCharacter = CompanionCharacter.MITTU) {
        val lang = uiState.value.settings.language
        voiceEngine.speak(text, lang, character)
    }

    fun stopAudioAll() {
        audioEngine.stopMusic()
        voiceEngine.stop()
        speechHelper.stop()
        _activeSongId.value = null
        _activeSongRatio.value = 0f
    }

    fun playWelcomeSequence() {
        audioEngine.playMelody(MelodyTrack.WELCOME, repeatCount = 1)
        val lang = uiState.value.settings.language
        val nick = uiState.value.settings.childNickname
        val base = AppStrings.welcomeGreeting.get(lang)
        val greeting = if (nick.isNotBlank()) "$nick! $base" else base
        voiceEngine.speak(greeting, lang, CompanionCharacter.MITTU)
    }

    fun playSong(songId: String, melody: MelodyTrack) {
        if (_activeSongId.value == songId) {
            stopSong()
            return
        }
        _activeSongId.value = songId
        _activeSongRatio.value = 0f
        viewModelScope.launch { repository.recordSongPlayed() }
        audioEngine.playMelody(
            track = melody,
            repeatCount = 1,
            onProgress = { idx, total ->
                _activeSongRatio.value = if (total > 0) idx.toFloat() / total.toFloat() else 0f
            },
            onFinished = {
                _activeSongId.value = null
                _activeSongRatio.value = 0f
            }
        )
    }

    fun stopSong() {
        audioEngine.stopMusic()
        _activeSongId.value = null
        _activeSongRatio.value = 0f
    }

    fun startStoryMusic() {
        audioEngine.playMelody(MelodyTrack.STORY_HARP, repeatCount = 2)
    }

    fun completeActivity(world: WorldId, lessonId: String, score: Int = 100, stars: Int = 2, celebrate: Boolean = true) {
        viewModelScope.launch {
            val newlyEarned = repository.recordActivityComplete(world, lessonId, score, stars)
            if (celebrate) {
                audioEngine.playSfx(if (newlyEarned > 0) SoundEffect.STAR else SoundEffect.CORRECT)
                val lang = uiState.value.settings.language
                val praise = AppStrings.praiseMessages.random().get(lang)
                showCelebration(if (newlyEarned > 0) "+$newlyEarned ★  $praise" else praise)
            }
        }
    }

    fun showCelebration(message: String) {
        viewModelScope.launch {
            _celebrationText.value = message
            delay(2200L)
            if (_celebrationText.value == message) {
                _celebrationText.value = null
            }
        }
    }

    fun plantFlower(flowerType: FlowerType) {
        viewModelScope.launch {
            val ok = repository.plantFlower(flowerType, uiState.value.availableStars)
            if (ok) {
                audioEngine.playSfx(SoundEffect.WATER)
                showCelebration("Seed planted! Tap to water!")
            } else {
                audioEngine.playSfx(SoundEffect.WRONG)
            }
        }
    }

    fun waterFlower(flowerId: Long) {
        viewModelScope.launch {
            val bloomed = repository.waterFlower(flowerId)
            audioEngine.playSfx(if (bloomed) SoundEffect.UNLOCK else SoundEffect.WATER)
            if (bloomed) {
                showCelebration("Bloom! A new flower grew in your garden!")
            }
        }
    }

    fun saveDrawing(bitmap: Bitmap, title: String, templateId: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveDrawingBitmap(bitmap, title, templateId)
            audioEngine.playSfx(SoundEffect.STAR)
            val lang = uiState.value.settings.language
            showCelebration(AppStrings.saved.get(lang) + " +3 ★")
            onSaved()
        }
    }

    fun deleteDrawing(drawing: SavedDrawingEntity) {
        viewModelScope.launch { repository.deleteDrawing(drawing) }
    }

    // Voice recognition (optional, child-initiated only)
    fun startOptionalVoiceListen(onMatchText: (String) -> Unit) {
        val lang = uiState.value.settings.language
        speechHelper.startListening(lang) { state ->
            _voiceListenState.value = state
            if (state is VoiceListenState.Result) {
                onMatchText(state.transcript)
            }
        }
    }

    fun clearVoiceListenState() {
        speechHelper.stop()
        _voiceListenState.value = VoiceListenState.Idle
    }

    // Settings & Parent Controls
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.preferences.setOnboardingDone(true) }
    }

    fun setChildNickname(name: String) {
        viewModelScope.launch { repository.preferences.setChildNickname(name) }
    }

    fun toggleQuickMute() {
        val current = uiState.value.settings
        viewModelScope.launch {
            val nextQuiet = !current.quietMode
            repository.preferences.setQuietMode(nextQuiet)
            if (nextQuiet) audioEngine.stopMusic()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setMusicEnabled(enabled)
            if (!enabled) audioEngine.stopMusic()
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setVoiceEnabled(enabled)
            if (!enabled) voiceEngine.stop()
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setSfxEnabled(enabled) }
    }

    fun setQuietMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setQuietMode(enabled)
            if (enabled) audioEngine.stopMusic()
        }
    }

    fun setMusicVolume(v: Float) {
        viewModelScope.launch { repository.preferences.setMusicVolume(v) }
    }

    fun setVoiceVolume(v: Float) {
        viewModelScope.launch { repository.preferences.setVoiceVolume(v) }
    }

    fun setSfxVolume(v: Float) {
        viewModelScope.launch { repository.preferences.setSfxVolume(v) }
    }

    fun setMaxParentVolume(v: Float) {
        viewModelScope.launch { repository.preferences.setMaxParentVolume(v) }
    }

    fun saveParentPin(pin: String): Boolean {
        if (!PinSecurity.isValidFormat(pin)) return false
        val hash = PinSecurity.hashPin(pin)
        viewModelScope.launch { repository.preferences.setParentPinHash(hash) }
        return true
    }

    fun verifyParentPin(pin: String): Boolean {
        return PinSecurity.verifyPin(pin, uiState.value.settings.parentPinHash)
    }

    fun setDailyLimitMinutes(minutes: Int) {
        viewModelScope.launch { repository.preferences.setDailyLimitMinutes(minutes) }
    }

    fun setBedtime(enabled: Boolean, startHour: Int, endHour: Int) {
        viewModelScope.launch { repository.preferences.setBedtime(enabled, startHour, endHour) }
    }

    fun setChildModeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setChildModeEnabled(enabled) }
    }

    fun grantParentOverrideToday() {
        _parentOverrideToday.value = true
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllChildData()
            showCelebration("Progress reset complete.")
        }
    }

    fun onLifecyclePause() {
        audioEngine.isPausedByLifecycle = true
        stopAudioAll()
    }

    fun onLifecycleResume() {
        audioEngine.isPausedByLifecycle = false
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        voiceEngine.release()
        speechHelper.stop()
    }

    class Factory(
        private val repository: MittuRepository,
        private val audioEngine: ProceduralAudioEngine,
        private val voiceEngine: VoiceEngine,
        private val speechHelper: SpeechRecognizerHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MittuViewModel(repository, audioEngine, voiceEngine, speechHelper) as T
        }
    }
}
