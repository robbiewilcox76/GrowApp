package com.grow.application.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.grow.application.data.local.entities.ClaudeInsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClaudeInsightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsight(insight: ClaudeInsightEntity)

    @Query("SELECT * FROM claude_insights WHERE plant_id = :plantId ORDER BY generated_at DESC LIMIT 1")
    fun getLatestForPlant(plantId: String): Flow<ClaudeInsightEntity?>
}
