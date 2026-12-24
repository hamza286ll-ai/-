package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [GameStateEntity::class, AnimalEntity::class],
    version = 7,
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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_state ADD COLUMN gems INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN sheepMeat INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN goatMeat INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN cowMeat INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN camelMeat INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_state ADD COLUMN pendingFarmCash INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN pendingFarmUsd INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN pendingMeatCash INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_state ADD COLUMN xp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN playerLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN speedLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN qualityLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN equipmentLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedMilk INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedEggs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedWool INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedFur INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN buildingsRaw TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE game_state ADD COLUMN questsRaw TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE game_state ADD COLUMN claimedQuestsRaw TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE animals ADD COLUMN hunger REAL NOT NULL DEFAULT 88")
                db.execSQL("ALTER TABLE animals ADD COLUMN water REAL NOT NULL DEFAULT 90")
                db.execSQL("ALTER TABLE animals ADD COLUMN happiness REAL NOT NULL DEFAULT 86")
                db.execSQL("ALTER TABLE animals ADD COLUMN productionLevel INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_state ADD COLUMN wheatFieldLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN wheatPlotsRaw TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_state ADD COLUMN cornFieldLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE game_state ADD COLUMN cornPlotsRaw TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedWheat INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_state ADD COLUMN storedCorn INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SouqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SouqDatabase::class.java,
                    "souq_al_mawashi.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
