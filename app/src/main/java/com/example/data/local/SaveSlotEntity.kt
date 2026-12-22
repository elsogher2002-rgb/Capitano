package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "career_save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int,
    val slotName: String,
    val managerName: String,
    val clubName: String,
    val seasonNumber: Int,
    val currentWeek: Int,
    val reputation: Int,
    val lastSavedMillis: Long,
    val compressedPayload: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SaveSlotEntity) return false
        return slotId == other.slotId && lastSavedMillis == other.lastSavedMillis
    }

    override fun hashCode(): Int = 31 * slotId + lastSavedMillis.hashCode()
}
