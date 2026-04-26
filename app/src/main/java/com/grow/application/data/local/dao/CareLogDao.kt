package com.grow.application.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.grow.application.data.local.entities.CareLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CareLogDao {
    @Insert
    suspend fun insertCareLog(log: CareLogEntity)

    @Update
    suspend fun updateCareLog(log: CareLogEntity)

    @Delete
    suspend fun deleteCareLog(log: CareLogEntity)

    @Query("SELECT * FROM care_logs WHERE id = :id")
    suspend fun getCareLogById(id: String): CareLogEntity?

    @Query("SELECT * FROM care_logs WHERE plant_id = :plantId ORDER BY timestamp DESC")
    fun getCareLogsForPlant(plantId: String): Flow<List<CareLogEntity>>

    @Query("SELECT * FROM care_logs WHERE plant_id = :plantId AND action = :action ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastActionForPlant(plantId: String, action: String): CareLogEntity?

    @Query("DELETE FROM care_logs WHERE plant_id = :plantId")
    suspend fun deleteCareLogs(plantId: String)
}
