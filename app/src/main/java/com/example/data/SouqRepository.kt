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
            coins = 5_500L,
            peakCoins = 5_500L,
            usdExport = 0L,
            totalCoinsEarned = 5_500L,
            exportShipments = 0,
            activeCityKey = CityId.OMDURMAN.key,
            penLevel = 1,
            workerCount = 0,
            feedRemainingSec = 0,
            doubleCoinsRemainingSec = 0,
            coinAdProgress = 0,
            lastSavedMs = System.currentTimeMillis()
        )
        dao.saveGameState(initial)

        val starterSheep = listOf(
            AnimalEntity(
                typeKey = AnimalType.SHEEP.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.34f,
                normY = 0.50f,
                facingRight = true,
                coinProgressSec = 3.2f,
                hasReadyCoin = false,
                isSick = false
            ),
            AnimalEntity(
                typeKey = AnimalType.SHEEP.key,
                cityKey = CityId.OMDURMAN.key,
                normX = 0.68f,
                normY = 0.66f,
                facingRight = false,
                coinProgressSec = 4.5f,
                hasReadyCoin = true,
                isSick = false
            )
        )
        dao.insertAnimals(starterSheep)
        return initial to dao.getAnimalsOnce()
    }

    suspend fun saveSnapshot(state: GameUiState) {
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
                lastSavedMs = System.currentTimeMillis()
            )
        )
        dao.updateAnimals(
            state.animals.map { it.toEntity() }
        )
    }

    suspend fun insertAnimal(animal: PenAnimal): Long =
        dao.insertAnimal(animal.toEntity())

    private fun PenAnimal.toEntity() = AnimalEntity(
        id = id,
        typeKey = type.key,
        cityKey = cityId.key,
        normX = normX,
        normY = normY,
        facingRight = facingRight,
        coinProgressSec = coinProgressSec,
        hasReadyCoin = hasReadyCoin,
        isSick = isSick
    )
}
