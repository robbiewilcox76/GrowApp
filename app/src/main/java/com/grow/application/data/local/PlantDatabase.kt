package com.grow.application.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import com.grow.application.data.local.dao.CareLogDao
import com.grow.application.data.local.dao.ClaudeInsightDao
import com.grow.application.data.local.dao.PhotoDao
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.data.local.entities.CareLogEntity
import com.grow.application.data.local.entities.ClaudeInsightEntity
import com.grow.application.data.local.entities.PhotoEntity
import com.grow.application.data.local.entities.PlantEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `claude_insights` (
                `id` TEXT NOT NULL,
                `plant_id` TEXT NOT NULL,
                `watering` TEXT NOT NULL,
                `light` TEXT NOT NULL,
                `feedback` TEXT NOT NULL,
                `generated_at` INTEGER NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`plant_id`) REFERENCES `plants`(`id`) ON DELETE CASCADE
            )
        """)
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_claude_insights_plant_id` ON `claude_insights` (`plant_id`)"
        )
    }
}

@Database(
    entities = [
        PlantEntity::class,
        PhotoEntity::class,
        CareLogEntity::class,
        ClaudeInsightEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun photoDao(): PhotoDao
    abstract fun careLogDao(): CareLogDao
    abstract fun claudeInsightDao(): ClaudeInsightDao
}
