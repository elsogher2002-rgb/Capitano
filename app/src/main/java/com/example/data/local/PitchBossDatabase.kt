package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SaveSlotEntity::class], version = 1, exportSchema = false)
abstract class PitchBossDatabase : RoomDatabase() {
    abstract fun saveSlotDao(): SaveSlotDao

    companion object {
        @Volatile
        private var INSTANCE: PitchBossDatabase? = null

        fun getInstance(context: Context): PitchBossDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PitchBossDatabase::class.java,
                    "pitch_boss_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
