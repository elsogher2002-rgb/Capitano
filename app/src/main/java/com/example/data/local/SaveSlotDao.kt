package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveSlotDao {
    @Query("SELECT * FROM career_save_slots ORDER BY lastSavedMillis DESC")
    fun observeAllSlots(): Flow<List<SaveSlotEntity>>

    @Query("SELECT * FROM career_save_slots WHERE slotId = :slotId LIMIT 1")
    suspend fun getSlotById(slotId: Int): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(slot: SaveSlotEntity)

    @Query("DELETE FROM career_save_slots WHERE slotId = :slotId")
    suspend fun deleteSlot(slotId: Int)
}
