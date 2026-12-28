package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_progress")
data class ActivityProgressEntity(
    @PrimaryKey val id: String,
    val worldKey: String,
    val lessonId: String,
    val completed: Boolean,
    val score: Int,
    val starsEarned: Int,
    val updatedAt: Long
)

@Entity(tableName = "saved_drawings")
data class SavedDrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val templateId: String,
    val filePath: String,
    val createdAt: Long
)

@Entity(tableName = "garden_flowers")
data class GardenFlowerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flowerTypeId: String,
    val stage: Int,
    val wateredCount: Int,
    val plantedAt: Long,
    val bloomed: Boolean
)

@Entity(tableName = "usage_logs")
data class UsageLogEntity(
    @PrimaryKey val dateKey: String,
    val durationMinutes: Int,
    val activitiesCompleted: Int,
    val songsPlayed: Int,
    val storiesCompleted: Int,
    val drawingsSaved: Int
)

@Entity(tableName = "daily_missions")
data class DailyMissionEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val missionId: String,
    val currentCount: Int,
    val targetCount: Int,
    val completed: Boolean,
    val bonusAwarded: Boolean
)

@Entity(tableName = "achievement_badges")
data class AchievementBadgeEntity(
    @PrimaryKey val badgeId: String,
    val unlocked: Boolean,
    val unlockedAt: Long
)
