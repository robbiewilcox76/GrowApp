package com.grow.application.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.grow.application.data.local.entities.PlantEntity

@Entity(
    tableName = "claude_insights",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plant_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plant_id")]
)
data class ClaudeInsightEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "plant_id") val plantId: String,
    @ColumnInfo(name = "watering") val watering: String,
    @ColumnInfo(name = "light") val light: String,
    @ColumnInfo(name = "feedback") val feedback: String,
    @ColumnInfo(name = "generated_at") val generatedAt: Long
)
