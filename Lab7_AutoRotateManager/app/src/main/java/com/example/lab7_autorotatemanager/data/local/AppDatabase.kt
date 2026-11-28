package com.example.lab7_autorotatemanager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lab7_autorotatemanager.data.local.dao.ScenarioDao
import com.example.lab7_autorotatemanager.data.local.dao.SensorDao
import com.example.lab7_autorotatemanager.data.local.entity.ScenarioRecord
import com.example.lab7_autorotatemanager.data.local.entity.SensorRecord

/**
 * Room database (SQLite). Singleton: opening a database is expensive
 * and multiple instances could conflict.
 */
@Database(
    entities = [SensorRecord::class, ScenarioRecord::class],
    // v2: x, y, z, synced columns (upload queue)
    // v3: activity column and scenario_rules table
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sensorDao(): SensorDao

    abstract fun scenarioDao(): ScenarioDao

    companion object {
        const val DB_NAME = "auto_rotate.db"

        /** Writes are immediately visible to all threads. */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Double-checked locking: created once even with concurrent calls. */
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,   // application context avoids leaking an Activity
                    AppDatabase::class.java,
                    DB_NAME
                )
                    // Schema still changes during development; recreating the DB is simpler
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
