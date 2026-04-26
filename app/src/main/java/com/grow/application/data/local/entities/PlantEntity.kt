package com.grow.application.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "scientific_name")
    val scientificName: String,
    @ColumnInfo(name = "user_nickname")
    val userNickname: String? = null,
    @ColumnInfo(name = "date_planted")
    val datePlanted: Long, // Unix timestamp
    @ColumnInfo(name = "location")
    val location: String, // "grow_light" | "sunny_window" | "shade"
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
