package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [GameStateEntity::class, AnimalEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SouqDatabase : RoomDatabase() {
    abstract fun souqDao(): SouqDao

    companion object {
        @Volatile
        private var INSTANCE: SouqDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE game_state ADD COLUMN coinAdProgress INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getInstance(context: Context): SouqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SouqDatabase::class.java,
                    "souq_al_mawashi.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
