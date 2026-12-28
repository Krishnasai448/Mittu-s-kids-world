package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import com.example.core.model.AppLanguage
import com.example.core.model.BadgeDefinition
import com.example.core.model.FlowerType
import com.example.core.model.LocalizedText
import com.example.core.model.MissionDefinition
import com.example.core.model.UserSettings
import com.example.core.model.WorldId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MittuRepository(
    private val context: Context,
    private val dao: MittuDao,
    val preferences: MittuPreferences
) {
    val settingsFlow: Flow<UserSettings> = preferences.settingsFlow
    val allProgressFlow: Flow<List<ActivityProgressEntity>> = dao.observeAllProgress()
    val totalActivityStarsFlow: Flow<Int> = dao.observeTotalActivityStars()
    val drawingsFlow: Flow<List<SavedDrawingEntity>> = dao.observeDrawings()
    val gardenFlowersFlow: Flow<List<GardenFlowerEntity>> = dao.observeGardenFlowers()
    val usageLogsFlow: Flow<List<UsageLogEntity>> = dao.observeUsageLogs()
    val badgesFlow: Flow<List<AchievementBadgeEntity>> = dao.observeBadges()

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeTodayMissions(): Flow<List<DailyMissionEntity>> =
        dao.observeMissionsForDate(todayKey())

    suspend fun ensureTodayMissions() {
        val dateKey = todayKey()
        val existing = dao.getMissionsForDate(dateKey)
        if (existing.isEmpty()) {
            val defaults = DAILY_MISSION_DEFINITIONS.map { def ->
                DailyMissionEntity(
                    id = "${dateKey}_${def.id}",
                    dateKey = dateKey,
                    missionId = def.id,
                    currentCount = 0,
                    targetCount = def.targetCount,
                    completed = false,
                    bonusAwarded = false
                )
            }
            dao.upsertMissions(defaults)
        }
    }

    suspend fun recordActivityComplete(
        world: WorldId,
        lessonId: String,
        score: Int = 100,
        stars: Int = 2
    ): Int {
        val now = System.currentTimeMillis()
        val id = "${world.key}_$lessonId"
        val previous = dao.getProgressById(id)
        val starsToSave = if (previous == null) stars else maxOf(previous.starsEarned, stars)
        val bestScore = if (previous == null) score else maxOf(previous.score, score)
        val newlyEarned = if (previous == null) stars else (starsToSave - previous.starsEarned).coerceAtLeast(0)

        dao.upsertProgress(
            ActivityProgressEntity(
                id = id,
                worldKey = world.key,
                lessonId = lessonId,
                completed = true,
                score = bestScore,
                starsEarned = starsToSave,
                updatedAt = now
            )
        )

        bumpUsage(
            activitiesDelta = 1,
            songsDelta = if (world == WorldId.SONGS) 1 else 0,
            storiesDelta = if (world == WorldId.STORIES) 1 else 0,
            drawingsDelta = if (world == WorldId.CREATIVE_WORLD) 1 else 0
        )
        advanceMission(world.key)
        checkAndUnlockBadges()
        return newlyEarned
    }

    suspend fun recordSongPlayed() {
        bumpUsage(songsDelta = 1)
        advanceMission(WorldId.SONGS.key)
    }

    suspend fun addUsageMinute() {
        bumpUsage(minutesDelta = 1)
    }

    private suspend fun bumpUsage(
        minutesDelta: Int = 0,
        activitiesDelta: Int = 0,
        songsDelta: Int = 0,
        storiesDelta: Int = 0,
        drawingsDelta: Int = 0
    ) {
        val dateKey = todayKey()
        val current = dao.getUsageLog(dateKey) ?: UsageLogEntity(
            dateKey = dateKey,
            durationMinutes = 0,
            activitiesCompleted = 0,
            songsPlayed = 0,
            storiesCompleted = 0,
            drawingsSaved = 0
        )
        dao.upsertUsageLog(
            current.copy(
                durationMinutes = current.durationMinutes + minutesDelta,
                activitiesCompleted = current.activitiesCompleted + activitiesDelta,
                songsPlayed = current.songsPlayed + songsDelta,
                storiesCompleted = current.storiesCompleted + storiesDelta,
                drawingsSaved = current.drawingsSaved + drawingsDelta
            )
        )
    }

    private suspend fun advanceMission(worldKey: String) {
        ensureTodayMissions()
        val dateKey = todayKey()
        val missions = dao.getMissionsForDate(dateKey)
        missions.filter { !it.completed }.forEach { mission ->
            val def = DAILY_MISSION_DEFINITIONS.firstOrNull { it.id == mission.missionId } ?: return@forEach
            if (def.worldKey == worldKey || (def.worldKey == "math" && worldKey == "class1")) {
                val nextCount = (mission.currentCount + 1).coerceAtMost(mission.targetCount)
                val done = nextCount >= mission.targetCount
                dao.upsertMission(
                    mission.copy(
                        currentCount = nextCount,
                        completed = done,
                        bonusAwarded = done
                    )
                )
            }
        }
    }

    private suspend fun checkAndUnlockBadges() {
        val progress = dao.observeAllProgress().first()
        val totalStars = progress.sumOf { it.starsEarned }
        val existing = dao.observeBadges().first().associateBy { it.badgeId }
        val now = System.currentTimeMillis()

        BADGE_DEFINITIONS.forEach { def ->
            if (existing[def.id]?.unlocked == true) return@forEach
            val unlocked = when {
                def.requiredStars > 0 -> totalStars >= def.requiredStars
                def.requiredWorld != null ->
                    progress.count { it.worldKey == def.requiredWorld && it.completed } >= def.requiredWorldCount
                else -> false
            }
            if (unlocked) {
                dao.upsertBadge(
                    AchievementBadgeEntity(
                        badgeId = def.id,
                        unlocked = true,
                        unlockedAt = now
                    )
                )
            }
        }
    }

    suspend fun plantFlower(flowerType: FlowerType, availableStars: Int): Boolean {
        if (availableStars < flowerType.costStars) return false
        preferences.addSpentStars(flowerType.costStars)
        dao.upsertFlower(
            GardenFlowerEntity(
                flowerTypeId = flowerType.id,
                stage = 0,
                wateredCount = 0,
                plantedAt = System.currentTimeMillis(),
                bloomed = false
            )
        )
        return true
    }

    suspend fun waterFlower(flowerId: Long): Boolean {
        val flower = dao.getFlowerById(flowerId) ?: return false
        if (flower.bloomed) return false
        val nextWater = flower.wateredCount + 1
        val nextStage = nextWater.coerceAtMost(3)
        val bloomed = nextStage >= 3
        dao.upsertFlower(
            flower.copy(
                stage = nextStage,
                wateredCount = nextWater,
                bloomed = bloomed
            )
        )
        return bloomed
    }

    suspend fun saveDrawingBitmap(bitmap: Bitmap, title: String, templateId: String): SavedDrawingEntity =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "drawings").apply { mkdirs() }
            val fileName = "mittu_art_${System.currentTimeMillis()}.png"
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val entity = SavedDrawingEntity(
                title = title,
                templateId = templateId,
                filePath = file.absolutePath,
                createdAt = System.currentTimeMillis()
            )
            val id = dao.insertDrawing(entity)
            recordActivityComplete(WorldId.CREATIVE_WORLD, "art_$id", score = 100, stars = 3)
            entity.copy(id = id)
        }

    suspend fun deleteDrawing(drawing: SavedDrawingEntity) = withContext(Dispatchers.IO) {
        runCatching { File(drawing.filePath).delete() }
        dao.deleteDrawingById(drawing.id)
    }

    suspend fun resetAllChildData() = withContext(Dispatchers.IO) {
        dao.clearProgress()
        dao.clearFlowers()
        dao.clearUsageLogs()
        dao.clearMissions()
        dao.clearBadges()
        dao.clearDrawings()
        File(context.filesDir, "drawings").deleteRecursively()
        preferences.resetSpentStars()
        ensureTodayMissions()
    }

    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)

    companion object {
        val DAILY_MISSION_DEFINITIONS = listOf(
            MissionDefinition(
                id = "m_abc",
                title = LocalizedText(
                    "Explore 3 ABC letters",
                    "3 అక్షరాలు నేర్చుకోండి",
                    "3 எழுத்துகள் கற்கவும்",
                    "3 अक्षर सीखें"
                ),
                worldKey = WorldId.ABC_GARDEN.key,
                targetCount = 3,
                rewardStars = 3
            ),
            MissionDefinition(
                id = "m_math",
                title = LocalizedText(
                    "Solve 3 number activities",
                    "3 సంఖ్యల ఆటలు ఆడండి",
                    "3 எண் செயல்பாடுகள்",
                    "3 संख्या खेल खेलें"
                ),
                worldKey = WorldId.NUMBER_LAND.key,
                targetCount = 3,
                rewardStars = 3
            ),
            MissionDefinition(
                id = "m_animals",
                title = LocalizedText(
                    "Meet 2 animals",
                    "2 జంతువులను కలవండి",
                    "2 விலங்குகளைப் பார்க்கவும்",
                    "2 जानवरों से मिलें"
                ),
                worldKey = WorldId.ANIMAL_KINGDOM.key,
                targetCount = 2,
                rewardStars = 2
            ),
            MissionDefinition(
                id = "m_story",
                title = LocalizedText(
                    "Listen to 1 story",
                    "1 కథ వినండి",
                    "1 கதை கேளுங்கள்",
                    "1 कहानी सुनें"
                ),
                worldKey = WorldId.STORIES.key,
                targetCount = 1,
                rewardStars = 3
            ),
            MissionDefinition(
                id = "m_creative",
                title = LocalizedText(
                    "Create 1 drawing",
                    "1 బొమ్మ గీయండి",
                    "1 படம் வரையுங்கள்",
                    "1 चित्र बनाएं"
                ),
                worldKey = WorldId.CREATIVE_WORLD.key,
                targetCount = 1,
                rewardStars = 3
            )
        )

        val BADGE_DEFINITIONS = listOf(
            BadgeDefinition(
                id = "badge_first_star",
                title = LocalizedText("Rising Star", "ఉదయ తార", "வளரும் நட்சத்திரம்", "उभरता सितारा"),
                description = LocalizedText("Earn 5 stars", "5 నక్షత్రాలు సంపాదించండి", "5 நட்சத்திரங்கள் பெறுங்கள்", "5 सितारे कमाएं"),
                iconKey = "star",
                requiredStars = 5
            ),
            BadgeDefinition(
                id = "badge_super_reader",
                title = LocalizedText("Super Reader", "సూపర్ రీడర్", "சூப்பர் வாசிப்பாளர்", "सुपर पाठक"),
                description = LocalizedText("Complete 5 ABC activities", "5 ABC కార్యక్రమాలు పూర్తి చేయండి", "5 ABC செயல்பாடுகள் முடிக்கவும்", "5 ABC गतिविधियां पूरी करें"),
                iconKey = "book",
                requiredWorld = WorldId.ABC_GARDEN.key,
                requiredWorldCount = 5
            ),
            BadgeDefinition(
                id = "badge_math_wizard",
                title = LocalizedText("Math Buddy", "గణిత మిత్రుడు", "கணித நண்பன்", "गणित मित्र"),
                description = LocalizedText("Complete 5 Number activities", "5 సంఖ్యల కార్యక్రమాలు పూర్తి చేయండి", "5 எண் செயல்பாடுகள் முடிக்கவும்", "5 संख्या गतिविधियां पूरी करें"),
                iconKey = "math",
                requiredWorld = WorldId.NUMBER_LAND.key,
                requiredWorldCount = 5
            ),
            BadgeDefinition(
                id = "badge_animal_friend",
                title = LocalizedText("Nature Friend", "ప్రకృతి మిత్రుడు", "இயற்கை நண்பன்", "प्रकृति मित्र"),
                description = LocalizedText("Discover 4 animals", "4 జంతువులను తెలుసుకోండి", "4 விலங்குகளை அறியுங்கள்", "4 जानवरों को जानें"),
                iconKey = "pets",
                requiredWorld = WorldId.ANIMAL_KINGDOM.key,
                requiredWorldCount = 4
            ),
            BadgeDefinition(
                id = "badge_little_artist",
                title = LocalizedText("Little Artist", "చిట్టి చిత్రకారుడు", "சிறு ஓவியர்", "नन्हा कलाकार"),
                description = LocalizedText("Save 2 drawings", "2 బొమ్మలు సేవ్ చేయండి", "2 படங்கள் சேமிக்கவும்", "2 चित्र सहेजें"),
                iconKey = "palette",
                requiredWorld = WorldId.CREATIVE_WORLD.key,
                requiredWorldCount = 2
            ),
            BadgeDefinition(
                id = "badge_brain_hero",
                title = LocalizedText("Brain Hero", "మేధావి హీరో", "புத்திசாலி ஹீரோ", "ब्रेन हीरो"),
                description = LocalizedText("Win 3 Brain Games", "3 బ్రెయిన్ గేమ్స్ గెలవండి", "3 மூளை விளையாட்டுகள் வெல்லுங்கள்", "3 ब्रेन गेम्स जीतें"),
                iconKey = "brain",
                requiredWorld = WorldId.BRAIN_GAMES.key,
                requiredWorldCount = 3
            ),
            BadgeDefinition(
                id = "badge_star_champion",
                title = LocalizedText("Superstar", "సూపర్ స్టార్", "சூப்பர்ஸ்டார்", "सुपरस्टार"),
                description = LocalizedText("Earn 30 stars", "30 నక్షత్రాలు సంపాదించండి", "30 நட்சத்திரங்கள் பெறுங்கள்", "30 सितारे कमाएं"),
                iconKey = "trophy",
                requiredStars = 30
            )
        )
    }
}
