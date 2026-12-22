package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GameStateEntity::class, AnimalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SouqDatabase : RoomDatabase() {
    abstract fun souqDao(): SouqDao

    companion object {
        @Volatile
        private var INSTANCE: SouqDatabase? = null

        fun getInstance(context: Context): SouqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SouqDatabase::class.java,
                    "souq_al_mawashi.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
