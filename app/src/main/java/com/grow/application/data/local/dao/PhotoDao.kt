package com.grow.application.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.grow.application.data.local.entities.PhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Insert
    suspend fun insertPhoto(photo: PhotoEntity)

    @Update
    suspend fun updatePhoto(photo: PhotoEntity)

    @Delete
    suspend fun deletePhoto(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE id = :id")
    suspend fun getPhotoById(id: String): PhotoEntity?

    @Query("SELECT * FROM photos WHERE plant_id = :plantId ORDER BY timestamp DESC")
    fun getPhotosForPlant(plantId: String): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE plant_id = :plantId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestPhotoForPlant(plantId: String): PhotoEntity?

    @Query("DELETE FROM photos WHERE plant_id = :plantId")
    suspend fun deletePhotosForPlant(plantId: String)
}
