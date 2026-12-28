package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ActivityProgressEntity::class,
        SavedDrawingEntity::class,
        GardenFlowerEntity::class,
        UsageLogEntity::class,
        DailyMissionEntity::class,
        AchievementBadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MittuDatabase : RoomDatabase() {
    abstract fun mittuDao(): MittuDao

    companion object {
        @Volatile
        private var instance: MittuDatabase? = null

        fun getInstance(context: Context): MittuDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MittuDatabase::class.java,
                    "mittu_kids_world.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
        }
    }
}
