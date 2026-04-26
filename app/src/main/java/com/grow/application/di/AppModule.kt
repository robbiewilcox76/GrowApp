package com.grow.application.di

import android.content.Context
import androidx.room.Room
import com.grow.application.config.ApiConfig
import com.grow.application.data.local.PlantDatabase
import com.grow.application.data.local.dao.CareLogDao
import com.grow.application.data.local.dao.ClaudeInsightDao
import com.grow.application.data.local.dao.PhotoDao
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.data.remote.claude.ClaudeVisionService

object AppDependencies {
    private var _database: PlantDatabase? = null
    private var _claudeVisionService: ClaudeVisionService? = null

    fun database(context: Context): PlantDatabase {
        return _database ?: Room.databaseBuilder(
            context.applicationContext,
            PlantDatabase::class.java,
            "plant_database"
        ).addMigrations(com.grow.application.data.local.MIGRATION_1_2).build().also { _database = it }
    }

    fun plantDao(context: Context): PlantDao = database(context).plantDao()

    fun photoDao(context: Context): PhotoDao = database(context).photoDao()

    fun careLogDao(context: Context): CareLogDao = database(context).careLogDao()

    fun claudeInsightDao(context: Context): ClaudeInsightDao = database(context).claudeInsightDao()

    fun claudeVisionService(): ClaudeVisionService {
        return _claudeVisionService ?: ClaudeVisionService(apiKey = ApiConfig.CLAUDE_API_KEY).also {
            _claudeVisionService = it
        }
    }
}
