package com.example.data

import kotlinx.coroutines.flow.Flow

class SouqRepository(private val dao: SouqDao) {
    val gameStateFlow: Flow<GameStateEntity?> = dao.observeGameState()
    val animalsFlow: Flow<List<AnimalEntity>> = dao.observeAnimals()

    suspend fun getOrCreateInitialState(): Pair<GameStateEntity, List<AnimalEntity>> {
        val existing = dao.getGameStateOnce()
        val existingAnimals = dao.getAnimalsOnce()
        if (existing != null) {
            return existing to existingAnimals
        }

        val initial = GameStateEntity(
            id = 1,
            coins = 8_500L,
            peakCoins = 8_500L,
            usdExport = 0L,
            totalCoinsEarned = 8_500L,
            exportShipments = 0,
            activeCityKey = CityId.OMDURMAN.key,
            penLevel = 1,
            workerCount = 0,
            feedRemainingSec = 0,
            doubleCoinsRemainingSec = 0,
            coinAdProgress = 0,
            gems = 10L,
            sheepMeat = 0,
            goatMeat = 0,
            cowMeat = 0,
            camelMeat = 0,
            pendingFarmCash = 0L,
            pendingFarmUsd = 0L,
            pendingMeatCash = 0L,
            xp = 0,
            playerLevel = 1,
            speedLevel = 1,
            qualityLevel = 1,
            equipmentLevel = 1,
            storedMilk = 2,
            storedEggs = 3,
            storedWool = 1,
            storedFur = 0,
            buildingsRaw = "",
            questsRaw = "",
            claimedQuestsRaw = "",
            wheatFieldLevel = 1,
            wheatPlotsRaw = "",
            cornFieldLevel = 1,
            cornPlotsRaw = "",
            storedWheat = 0,
            storedCorn = 0,
            lastSavedMs = System.currentTimeMillis()
        )
        dao.saveGameState(initial)

        // Stage 1: Small Farm starts with 1 Cow, 1 Sheep, and 2 Chickens
        val starterAnimals = listOf(
            AnimalEntity(
                typeKey = AnimalType.COW.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.42f,
                normY = 0.16f,
                facingRight = true,
                coinProgressSec = 2.0f,
                hasReadyCoin = false,
                isSick = false,
                hunger = 88f,
                water = 92f,
                happiness = 90f,
                productionLevel = 1
            ),
            AnimalEntity(
                typeKey = AnimalType.SHEEP.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.58f,
                normY = 0.21f,
                facingRight = false,
                coinProgressSec = 3.2f,
                hasReadyCoin = false,
                isSick = false,
                hunger = 85f,
                water = 88f,
                happiness = 86f,
                productionLevel = 1
            ),
            AnimalEntity(
                typeKey = AnimalType.CHICKEN.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.48f,
                normY = 0.23f,
                facingRight = true,
                coinProgressSec = 1.6f,
                hasReadyCoin = false,
                isSick = false,
                hunger = 90f,
                water = 90f,
                happiness = 92f,
                productionLevel = 1
            ),
            AnimalEntity(
                typeKey = AnimalType.CHICKEN.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.65f,
                normY = 0.18f,
                facingRight = false,
                coinProgressSec = 2.4f,
                hasReadyCoin = false,
                isSick = false,
                hunger = 90f,
                water = 90f,
                happiness = 90f,
                productionLevel = 1
            )
        )
        dao.insertAnimals(starterAnimals)
        return initial to dao.getAnimalsOnce()
    }

    suspend fun saveSnapshot(state: GameUiState) {
        val buildingsRaw = GameUiState.encodeMap(
            state.buildingLevels.mapKeys { it.key.key }
        )
        val questsRaw = GameUiState.encodeMap(
            state.questProgress.mapKeys { it.key.key }
        )
        val claimedRaw = state.claimedQuests.joinToString(",") { it.key }

        dao.saveGameState(
            GameStateEntity(
                id = 1,
                coins = state.coins,
                peakCoins = state.peakCoins,
                usdExport = state.usdExport,
                totalCoinsEarned = state.totalCoinsEarned,
                exportShipments = state.exportShipments,
                activeCityKey = state.activeCity.key,
                penLevel = state.penLevel,
                workerCount = state.workerCount,
                feedRemainingSec = state.feedRemainingSec,
                doubleCoinsRemainingSec = state.doubleCoinsRemainingSec,
                coinAdProgress = state.coinAdProgress,
                gems = state.gems,
                sheepMeat = state.sheepMeat,
                goatMeat = state.goatMeat,
                cowMeat = state.cowMeat,
                camelMeat = state.camelMeat,
                pendingFarmCash = state.pendingFarmCash,
                pendingFarmUsd = state.pendingFarmUsd,
                pendingMeatCash = state.pendingMeatCash,
                xp = state.xp,
                playerLevel = state.playerLevel,
                speedLevel = state.speedLevel,
                qualityLevel = state.qualityLevel,
                equipmentLevel = state.equipmentLevel,
                storedMilk = state.storedMilk,
                storedEggs = state.storedEggs,
                storedWool = state.storedWool,
                storedFur = state.storedFur,
                buildingsRaw = buildingsRaw,
                questsRaw = questsRaw,
                claimedQuestsRaw = claimedRaw,
                wheatFieldLevel = state.wheatFieldLevel,
                wheatPlotsRaw = GameUiState.encodeWheatPlots(state.wheatPlots),
                cornFieldLevel = state.cornFieldLevel,
                cornPlotsRaw = GameUiState.encodeCropPlots(state.cornPlots),
                storedWheat = state.storedWheat,
                storedCorn = state.storedCorn,
                lastSavedMs = System.currentTimeMillis()
            )
        )
        dao.updateAnimals(
            state.animals.map { it.toEntity() }
        )
    }

    suspend fun insertAnimal(animal: PenAnimal): Long =
        dao.insertAnimal(animal.toEntity())

    suspend fun deleteAnimalById(id: Long) {
        dao.deleteAnimalById(id)
    }

    private fun PenAnimal.toEntity() = AnimalEntity(
        id = id,
        typeKey = type.key,
        cityKey = cityId.key,
        normX = normX,
        normY = normY,
        facingRight = facingRight,
        coinProgressSec = coinProgressSec,
        hasReadyCoin = hasReadyCoin,
        isSick = isSick,
        hunger = hunger,
        water = water,
        happiness = happiness,
        productionLevel = productionLevel
    )
}
