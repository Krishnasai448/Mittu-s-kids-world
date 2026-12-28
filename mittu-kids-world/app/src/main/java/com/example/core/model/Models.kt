package com.example.core.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val ttsLanguageTag: String
) {
    ENGLISH("en", "English", "English", "en-IN"),
    TELUGU("te", "తెలుగు", "Telugu", "te-IN"),
    TAMIL("ta", "தமிழ்", "Tamil", "ta-IN"),
    HINDI("hi", "हिन्दी", "Hindi", "hi-IN");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class LocalizedText(
    val en: String,
    val te: String,
    val ta: String,
    val hi: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.TELUGU -> te
        AppLanguage.TAMIL -> ta
        AppLanguage.HINDI -> hi
    }
}

enum class CompanionCharacter(
    val id: String,
    val displayName: LocalizedText,
    @DrawableRes val avatarRes: Int,
    val pitch: Float,
    val speechRate: Float
) {
    MITTU(
        id = "mittu",
        displayName = LocalizedText("Mittu", "మిట్టు", "மிட்டு", "मिट्टू"),
        avatarRes = R.drawable.img_mittu_mascot,
        pitch = 1.12f,
        speechRate = 0.88f
    ),
    BUNNY(
        id = "bunny",
        displayName = LocalizedText("Bunny", "బన్నీ", "பன்னி", "बन्नी"),
        avatarRes = R.drawable.img_bunny_mascot,
        pitch = 1.24f,
        speechRate = 0.95f
    ),
    LEO(
        id = "leo",
        displayName = LocalizedText("Leo", "లియో", "லியோ", "लियो"),
        avatarRes = R.drawable.img_leo_mascot,
        pitch = 0.95f,
        speechRate = 0.90f
    )
}

enum class WorldId(val key: String) {
    ABC_GARDEN("abc"),
    NUMBER_LAND("math"),
    ANIMAL_KINGDOM("animals"),
    CREATIVE_WORLD("creative"),
    BRAIN_GAMES("games"),
    DAILY_LIFE("daily"),
    CLASS_1("class1"),
    STORIES("stories"),
    SONGS("songs")
}

data class MissionDefinition(
    val id: String,
    val title: LocalizedText,
    val worldKey: String,
    val targetCount: Int,
    val rewardStars: Int
)

data class BadgeDefinition(
    val id: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val iconKey: String,
    val requiredStars: Int = 0,
    val requiredWorld: String? = null,
    val requiredWorldCount: Int = 0
)

enum class FlowerType(
    val id: String,
    val label: LocalizedText,
    val petalColorHex: Long,
    val centerColorHex: Long,
    val costStars: Int
) {
    SUNFLOWER("sunflower", LocalizedText("Sunflower", "పొద్దుతిరుగుడు", "சூரியகாந்தி", "सूरजमुखी"), 0xFFFFC93C, 0xFF7B4A12, 3),
    ROSE("rose", LocalizedText("Rose", "గులాబీ", "ரோஜா", "गुलाब"), 0xFFFF5C8A, 0xFFFFD166, 4),
    LOTUS("lotus", LocalizedText("Lotus", "తామర", "தாமரை", "कमल"), 0xFFF48FB1, 0xFFFFC93C, 5),
    TULIP("tulip", LocalizedText("Tulip", "ట్యూలిప్", "டூலிப்", "ट्यूलिप"), 0xFF7B61FF, 0xFFFFE66D, 4),
    DAISY("daisy", LocalizedText("Daisy", "డైసీ", "டெய்ஸி", "डेज़ी"), 0xFFFFFFFF, 0xFFFFA94D, 2),
    MARIGOLD("marigold", LocalizedText("Marigold", "బంతి పువ్వు", "சாமந்தி", "गेंदा"), 0xFFFF8C42, 0xFF5D3A00, 3);

    companion object {
        fun fromId(id: String): FlowerType = entries.firstOrNull { it.id == id } ?: SUNFLOWER
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val onboardingDone: Boolean = false,
    val childNickname: String = "",
    val musicEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val quietMode: Boolean = false,
    val musicVolume: Float = 0.55f,
    val voiceVolume: Float = 0.90f,
    val sfxVolume: Float = 0.75f,
    val maxParentVolume: Float = 0.85f,
    val parentPinHash: String = "",
    val dailyLimitMinutes: Int = 45,
    val bedtimeEnabled: Boolean = false,
    val bedtimeStartHour: Int = 21,
    val bedtimeEndHour: Int = 6,
    val childModeEnabled: Boolean = false,
    val spentStars: Int = 0
) {
    val hasParentPin: Boolean get() = parentPinHash.isNotBlank()
    val effectiveMusicVolume: Float
        get() = if (!musicEnabled || quietMode) 0f else (musicVolume * maxParentVolume).coerceIn(0f, 1f)
    val effectiveVoiceVolume: Float
        get() = if (!voiceEnabled) 0f else (if (quietMode) voiceVolume * 0.45f else voiceVolume * maxParentVolume).coerceIn(0f, 1f)
    val effectiveSfxVolume: Float
        get() = if (!sfxEnabled || quietMode) 0f else (sfxVolume * maxParentVolume).coerceIn(0f, 1f)
}
