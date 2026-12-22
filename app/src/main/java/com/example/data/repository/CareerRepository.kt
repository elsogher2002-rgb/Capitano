package com.example.data.repository

import com.example.data.local.SaveSlotDao
import com.example.data.local.SaveSlotEntity
import com.example.data.model.CareerSaveState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

data class CareerSlotSummary(
    val slotId: Int,
    val slotName: String,
    val managerName: String,
    val clubName: String,
    val seasonNumber: Int,
    val currentWeek: Int,
    val reputation: Int,
    val lastSavedMillis: Long
)

class CareerRepository(private val dao: SaveSlotDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(CareerSaveState::class.java)

    val slotSummaries: Flow<List<CareerSlotSummary>> = dao.observeAllSlots().map { list ->
        list.map {
            CareerSlotSummary(
                slotId = it.slotId,
                slotName = it.slotName,
                managerName = it.managerName,
                clubName = it.clubName,
                seasonNumber = it.seasonNumber,
                currentWeek = it.currentWeek,
                reputation = it.reputation,
                lastSavedMillis = it.lastSavedMillis
            )
        }
    }

    suspend fun saveCareer(state: CareerSaveState) = withContext(Dispatchers.IO) {
        val updated = state.copy(lastSavedMillis = System.currentTimeMillis())
        val json = adapter.toJson(updated)
        val compressed = gzipCompress(json.toByteArray(Charsets.UTF_8))
        val activeClubName = updated.clubs.firstOrNull { it.id == updated.activeClubId }?.nameEn ?: "Unemployed"
        dao.upsertSlot(
            SaveSlotEntity(
                slotId = updated.slotId,
                slotName = updated.slotName,
                managerName = updated.manager.name,
                clubName = activeClubName,
                seasonNumber = updated.seasonNumber,
                currentWeek = updated.currentWeek,
                reputation = updated.manager.reputation,
                lastSavedMillis = updated.lastSavedMillis,
                compressedPayload = compressed
            )
        )
    }

    suspend fun loadCareer(slotId: Int): CareerSaveState? = withContext(Dispatchers.IO) {
        val entity = dao.getSlotById(slotId) ?: return@withContext null
        val jsonBytes = gzipDecompress(entity.compressedPayload)
        adapter.fromJson(String(jsonBytes, Charsets.UTF_8))
    }

    suspend fun deleteCareer(slotId: Int) = withContext(Dispatchers.IO) {
        dao.deleteSlot(slotId)
    }

    private fun gzipCompress(input: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream(maxOf(16384, input.size / 4))
        GZIPOutputStream(BufferedOutputStream(bos, 16384)).use { it.write(input) }
        return bos.toByteArray()
    }

    private fun gzipDecompress(compressed: ByteArray): ByteArray {
        val bis = BufferedInputStream(ByteArrayInputStream(compressed), 16384)
        return GZIPInputStream(bis, 16384).use { it.readBytes() }
    }
}
