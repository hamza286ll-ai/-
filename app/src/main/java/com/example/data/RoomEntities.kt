package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Long = 5_500L,
    val peakCoins: Long = 5_500L,
    val usdExport: Long = 0L,
    val totalCoinsEarned: Long = 5_500L,
    val exportShipments: Int = 0,
    val activeCityKey: String = CityId.OMDURMAN.key,
    val penLevel: Int = 1,
    val workerCount: Int = 0,
    val feedRemainingSec: Int = 0,
    val doubleCoinsRemainingSec: Int = 0,
    val coinAdProgress: Int = 0,
    val lastSavedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "animals")
data class AnimalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val typeKey: String,
    val cityKey: String,
    val normX: Float,
    val normY: Float,
    val facingRight: Boolean,
    val coinProgressSec: Float = 0f,
    val hasReadyCoin: Boolean = false,
    val isSick: Boolean = false
)
