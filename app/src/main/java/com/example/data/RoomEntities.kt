package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Long = 8_500L,
    val peakCoins: Long = 8_500L,
    val usdExport: Long = 0L,
    val totalCoinsEarned: Long = 8_500L,
    val exportShipments: Int = 0,
    val activeCityKey: String = CityId.OMDURMAN.key,
    val penLevel: Int = 1,
    val workerCount: Int = 0,
    val feedRemainingSec: Int = 0,
    val doubleCoinsRemainingSec: Int = 0,
    val coinAdProgress: Int = 0,
    val gems: Long = 10L,
    val sheepMeat: Int = 0,
    val goatMeat: Int = 0,
    val cowMeat: Int = 0,
    val camelMeat: Int = 0,
    val pendingFarmCash: Long = 0L,
    val pendingFarmUsd: Long = 0L,
    val pendingMeatCash: Long = 0L,
    val xp: Int = 0,
    val playerLevel: Int = 1,
    val speedLevel: Int = 1,
    val qualityLevel: Int = 1,
    val equipmentLevel: Int = 1,
    val storedMilk: Int = 0,
    val storedEggs: Int = 0,
    val storedWool: Int = 0,
    val storedFur: Int = 0,
    val buildingsRaw: String = "",
    val questsRaw: String = "",
    val claimedQuestsRaw: String = "",
    val wheatFieldLevel: Int = 1,
    val wheatPlotsRaw: String = "",
    val cornFieldLevel: Int = 1,
    val cornPlotsRaw: String = "",
    val storedWheat: Int = 0,
    val storedCorn: Int = 0,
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
    val isSick: Boolean = false,
    val hunger: Float = 88f,
    val water: Float = 90f,
    val happiness: Float = 86f,
    val productionLevel: Int = 1
)
