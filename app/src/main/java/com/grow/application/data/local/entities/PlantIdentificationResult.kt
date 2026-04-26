package com.grow.application.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "plant_identification_results")
data class PlantIdentificationResult(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scientific_name")
    val scientificName: String,
    @ColumnInfo(name = "common_names")
    val commonNames: String, // JSON array string
    @ColumnInfo(name = "confidence")
    val confidence: String, // high|medium|low
    @ColumnInfo(name = "likely_varieties")
    val likelyVarieties: String, // JSON array string
    @ColumnInfo(name = "plant_family")
    val plantFamily: String,
    @ColumnInfo(name = "description")
    val description: String,
    @ColumnInfo(name = "identification_notes")
    val identificationNotes: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "raw_response")
    val rawResponse: String // Full JSON from Claude
)
