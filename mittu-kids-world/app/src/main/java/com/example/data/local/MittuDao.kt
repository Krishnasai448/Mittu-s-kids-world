package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MittuDao {
    // Progress
    @Query("SELECT * FROM activity_progress ORDER BY updatedAt DESC")
    fun observeAllProgress(): Flow<List<ActivityProgressEntity>>

    @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM activity_progress")
    fun observeTotalActivityStars(): Flow<Int>

    @Query("SELECT * FROM activity_progress WHERE id = :id LIMIT 1")
    suspend fun getProgressById(id: String): ActivityProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: ActivityProgressEntity)

    @Query("DELETE FROM activity_progress")
    suspend fun clearProgress()

    // Drawings
    @Query("SELECT * FROM saved_drawings ORDER BY createdAt DESC")
    fun observeDrawings(): Flow<List<SavedDrawingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(entity: SavedDrawingEntity): Long

    @Query("DELETE FROM saved_drawings WHERE id = :id")
    suspend fun deleteDrawingById(id: Long)

    @Query("DELETE FROM saved_drawings")
    suspend fun clearDrawings()

    // Garden
    @Query("SELECT * FROM garden_flowers ORDER BY plantedAt DESC")
    fun observeGardenFlowers(): Flow<List<GardenFlowerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlower(entity: GardenFlowerEntity): Long

    @Query("SELECT * FROM garden_flowers WHERE id = :id LIMIT 1")
    suspend fun getFlowerById(id: Long): GardenFlowerEntity?

    @Query("DELETE FROM garden_flowers")
    suspend fun clearFlowers()

    // Usage Logs
    @Query("SELECT * FROM usage_logs ORDER BY dateKey DESC")
    fun observeUsageLogs(): Flow<List<UsageLogEntity>>

    @Query("SELECT * FROM usage_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getUsageLog(dateKey: String): UsageLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsageLog(entity: UsageLogEntity)

    @Query("DELETE FROM usage_logs")
    suspend fun clearUsageLogs()

    // Daily Missions
    @Query("SELECT * FROM daily_missions WHERE dateKey = :dateKey ORDER BY missionId ASC")
    fun observeMissionsForDate(dateKey: String): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions WHERE dateKey = :dateKey")
    suspend fun getMissionsForDate(dateKey: String): List<DailyMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(entities: List<DailyMissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(entity: DailyMissionEntity)

    @Query("DELETE FROM daily_missions")
    suspend fun clearMissions()

    // Badges
    @Query("SELECT * FROM achievement_badges ORDER BY badgeId ASC")
    fun observeBadges(): Flow<List<AchievementBadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadge(entity: AchievementBadgeEntity)

    @Query("DELETE FROM achievement_badges")
    suspend fun clearBadges()
}
