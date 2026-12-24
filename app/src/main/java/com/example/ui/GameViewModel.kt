package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdBreakState
import com.example.data.AdRewardType
import com.example.data.AnimalType
import com.example.data.BuildingId
import com.example.data.CityId
import com.example.data.FarmProductType
import com.example.data.FloatingPopup
import com.example.data.FlyingCashParticle
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.GemAction
import com.example.data.OfflineReport
import com.example.data.PenAnimal
import com.example.data.PendingGemPurchase
import com.example.data.QuestId
import com.example.data.ShopTab
import com.example.data.SouqDatabase
import com.example.data.SouqRepository
import com.example.data.WheatPlotState
import com.example.util.FarmSoundManager
import com.example.util.NetworkMonitor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SouqRepository(SouqDatabase.getInstance(application).souqDao())
    private val networkMonitor = NetworkMonitor(application)
    private val soundManager = FarmSoundManager(application)

    private val _uiState = MutableStateFlow(
        GameUiState(
            isOnline = networkMonitor.isCurrentlyOnline(),
            isSoundEnabled = soundManager.isEnabled
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var bannerClearJob: Job? = null
    private var popupIdSeq = 1L
    private var cashParticleSeq = 1L

    private var tickAccumulator = 0f
    private var autoSaveAccumulator = 0f
    private var workerCollectAccumulator = 0f
    private var sicknessAccumulator = 0f
    private var sleepCycleAccumulator = 0f
    private var adTickAccumulator = 0f
    private var birdSoundAccumulator = 0f
    private var nextBirdDelaySec = 6f + Random.nextFloat() * 6f
    private var animalAmbientAccumulator = 0f
    private var nextAnimalDelaySec = 10f + Random.nextFloat() * 8f

    init {
        observeConnectivity()
        loadGame()
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnlineFlow.collect { online ->
                _uiState.update { state ->
                    state.copy(
                        isOnline = online,
                        adBreak = if (online) state.adBreak else null,
                        pendingAdOffer = if (online) state.pendingAdOffer else null
                    )
                }
            }
        }
    }

    private fun loadGame() {
        viewModelScope.launch {
            val (saved, savedAnimals) = repository.getOrCreateInitialState()
            val mappedAnimals = savedAnimals.map { entity ->
                PenAnimal(
                    id = entity.id,
                    type = AnimalType.fromKey(entity.typeKey),
                    cityId = CityId.fromKey(entity.cityKey),
                    normX = entity.normX,
                    normY = entity.normY,
                    facingRight = entity.facingRight,
                    coinProgressSec = entity.coinProgressSec,
                    hasReadyCoin = entity.hasReadyCoin,
                    isSick = entity.isSick,
                    hunger = entity.hunger.coerceIn(0f, 100f),
                    water = entity.water.coerceIn(0f, 100f),
                    happiness = entity.happiness.coerceIn(0f, 100f),
                    productionLevel = entity.productionLevel.coerceIn(1, 5)
                )
            }

            val buildingLevels = GameUiState.decodeMap(saved.buildingsRaw)
                .mapNotNull { (k, v) -> BuildingId.fromKey(k)?.let { it to v } }
                .toMap()
            val questProgress = GameUiState.decodeMap(saved.questsRaw)
                .mapNotNull { (k, v) -> QuestId.fromKey(k)?.let { it to v } }
                .toMap()
            val claimedQuests = saved.claimedQuestsRaw
                .split(",")
                .mapNotNull { QuestId.fromKey(it.trim()) }
                .toSet()

            val now = System.currentTimeMillis()
            val elapsedSec = ((now - saved.lastSavedMs) / 1000L).coerceIn(0L, 28_800L)

            val newFeedSec = (saved.feedRemainingSec - elapsedSec.toInt()).coerceAtLeast(0)
            val newDoubleSec = (saved.doubleCoinsRemainingSec - elapsedSec.toInt()).coerceAtLeast(0)

            var offlineCoins = 0L
            if (saved.workerCount > 0 && elapsedSec >= 20L && mappedAnimals.isNotEmpty()) {
                val healthyPerCycle = mappedAnimals.filterNot { it.isSick }.sumOf { it.type.coinValue }
                val avgCycles = (elapsedSec / 6.0)
                val workerEfficiency = 0.55 + (saved.workerCount - 1) * 0.25
                offlineCoins = (healthyPerCycle * avgCycles * workerEfficiency).toLong().coerceAtLeast(500L)
            }

            val startingCoins = saved.coins + offlineCoins
            val startingPeak = maxOf(saved.peakCoins, startingCoins)
            val startingTotal = saved.totalCoinsEarned + offlineCoins

            val report = if (offlineCoins > 0L) {
                OfflineReport(
                    awayMinutes = (elapsedSec / 60L).toInt().coerceAtLeast(1),
                    coinsEarned = offlineCoins,
                    workerCount = saved.workerCount
                )
            } else null

            _uiState.value = GameUiState(
                isLoaded = true,
                isOnline = networkMonitor.isCurrentlyOnline(),
                isSoundEnabled = soundManager.isEnabled,
                coins = startingCoins,
                peakCoins = startingPeak,
                usdExport = saved.usdExport,
                totalCoinsEarned = startingTotal,
                exportShipments = saved.exportShipments,
                xp = saved.xp.coerceAtLeast(0),
                playerLevel = saved.playerLevel.coerceAtLeast(1),
                activeCity = CityId.fromKey(saved.activeCityKey),
                penLevel = saved.penLevel.coerceAtLeast(1),
                workerCount = saved.workerCount.coerceAtLeast(0),
                feedRemainingSec = newFeedSec,
                doubleCoinsRemainingSec = newDoubleSec,
                coinAdProgress = saved.coinAdProgress.coerceIn(0, 2),
                speedLevel = saved.speedLevel.coerceAtLeast(1),
                qualityLevel = saved.qualityLevel.coerceAtLeast(1),
                equipmentLevel = saved.equipmentLevel.coerceAtLeast(1),
                gems = saved.gems.coerceAtLeast(0L),
                sheepMeat = saved.sheepMeat.coerceAtLeast(0),
                goatMeat = saved.goatMeat.coerceAtLeast(0),
                cowMeat = saved.cowMeat.coerceAtLeast(0),
                camelMeat = saved.camelMeat.coerceAtLeast(0),
                storedMilk = saved.storedMilk.coerceAtLeast(0),
                storedEggs = saved.storedEggs.coerceAtLeast(0),
                storedWool = saved.storedWool.coerceAtLeast(0),
                storedFur = saved.storedFur.coerceAtLeast(0),
                pendingFarmCash = saved.pendingFarmCash.coerceAtLeast(0L),
                pendingFarmUsd = saved.pendingFarmUsd.coerceAtLeast(0L),
                pendingMeatCash = saved.pendingMeatCash.coerceAtLeast(0L),
                wheatFieldLevel = saved.wheatFieldLevel.coerceIn(1, 3),
                wheatPlots = GameUiState.decodeWheatPlots(saved.wheatPlotsRaw),
                cornFieldLevel = saved.cornFieldLevel.coerceIn(1, 3),
                cornPlots = GameUiState.decodeCropPlots(saved.cornPlotsRaw, GameUiState.MAX_CORN_PLOTS),
                storedWheat = saved.storedWheat.coerceAtLeast(0),
                storedCorn = saved.storedCorn.coerceAtLeast(0),
                buildingLevels = buildingLevels,
                questProgress = questProgress,
                claimedQuests = claimedQuests,
                animals = mappedAnimals,
                offlineReport = report
            )

            if (offlineCoins > 0L) {
                repository.saveSnapshot(_uiState.value)
            }

            startLoop()
        }
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            val stepMs = 250L
            val dt = stepMs / 1000f
            while (isActive) {
                delay(stepMs)
                tick(dt)
            }
        }
    }

    private fun tick(dt: Float) {
        val current = _uiState.value
        if (!current.isLoaded || current.isPaused) return

        // Update flying cash particles toward player
        val updatedParticles = if (current.flyingCash.isNotEmpty()) {
            current.flyingCash.mapNotNull { p ->
                val np = p.progress + dt * 2.2f
                if (np >= 1f) null else p.copy(progress = np)
            }
        } else current.flyingCash

        tickAccumulator += dt
        var decSecond = false
        if (tickAccumulator >= 1f) {
            tickAccumulator -= 1f
            decSecond = true
        }

        // Gentle sleep cycle every 28s so animals feel genuinely alive (walking, eating, sleeping)
        sleepCycleAccumulator += dt
        var toggleSleep = false
        if (sleepCycleAccumulator >= 28f) {
            sleepCycleAccumulator = 0f
            toggleSleep = true
        }

        val interval = current.coinIntervalSec
        val allowUsd = current.isCityUnlocked(CityId.PORT_SUDAN) || current.activeCity == CityId.PORT_SUDAN
        val feedStorageBonus = 1f - (current.buildingLevel(BuildingId.FEED_STORAGE) * 0.12f).coerceAtMost(0.5f)
        val hungerDrain = (if (current.isFeedActive) 0.15f else 0.55f) * feedStorageBonus * dt
        val waterDrain = 0.48f * dt

        var farmCashAdded = 0L
        var farmUsdAdded = 0L
        var milkAdd = 0
        var eggAdd = 0
        var woolAdd = 0
        var furAdd = 0

        val storageCap = current.storageCapacity
        var storedCount = current.totalStoredProducts

        val updatedAnimals = current.animals.map { animal ->
            if (animal.isSick) {
                return@map animal.copy(
                    hunger = (animal.hunger - hungerDrain * 0.5f).coerceAtLeast(10f),
                    water = (animal.water - waterDrain * 0.5f).coerceAtLeast(10f),
                    happiness = (animal.happiness - 0.5f * dt).coerceAtLeast(15f),
                    isSleeping = false
                )
            }

            val nextSleep = if (toggleSleep) {
                if (animal.isSleeping) false else Random.nextFloat() < 0.18f && animal.hunger > 50f
            } else animal.isSleeping

            val nextHunger = (animal.hunger - hungerDrain).coerceAtLeast(12f)
            val nextWater = (animal.water - waterDrain).coerceAtLeast(12f)
            val careFactor = when {
                nextHunger < 35f || nextWater < 35f -> 0.55f
                nextHunger > 75f && nextWater > 75f -> 1.25f
                else -> 1.0f
            }
            val targetHappiness = ((nextHunger + nextWater) * 0.5f).coerceIn(20f, 100f)
            val nextHappiness = animal.happiness + (targetHappiness - animal.happiness) * (dt * 0.25f).coerceIn(0f, 1f)

            val rateMult = if (nextSleep) 0.35f else careFactor
            val nextProgress = animal.coinProgressSec + dt * rateMult
            if (nextProgress >= interval) {
                val barnLevel = when (animal.type) {
                    AnimalType.COW -> current.buildingLevel(BuildingId.COW_BARN)
                    AnimalType.SHEEP, AnimalType.CAMEL -> current.buildingLevel(BuildingId.SHEEP_BARN)
                    AnimalType.GOAT -> current.buildingLevel(BuildingId.GOAT_BARN)
                    AnimalType.CHICKEN, AnimalType.DUCK -> current.buildingLevel(BuildingId.CHICKEN_COOP)
                    AnimalType.RABBIT -> current.equipmentLevel
                }
                val bonusMult = 1f + barnLevel * 0.20f + (animal.productionLevel - 1) * 0.18f
                farmCashAdded += (current.valueForAnimal(animal.type) * bonusMult).toLong()
                if (allowUsd) farmUsdAdded += animal.type.exportUsdValue.toLong()

                // Produce actual collectible crates into storage pad
                if (storedCount < storageCap) {
                    val qty = (animal.type.productYield + if (barnLevel >= 3) 1 else 0).coerceAtMost(storageCap - storedCount)
                    when (animal.type.productType) {
                        FarmProductType.MILK -> milkAdd += qty
                        FarmProductType.EGG -> eggAdd += qty
                        FarmProductType.WOOL -> woolAdd += qty
                        FarmProductType.FUR -> furAdd += qty
                    }
                    storedCount += qty
                }
                animal.copy(
                    coinProgressSec = 0f,
                    hasReadyCoin = false,
                    hunger = nextHunger,
                    water = nextWater,
                    happiness = nextHappiness,
                    isSleeping = nextSleep
                )
            } else {
                animal.copy(
                    coinProgressSec = nextProgress,
                    hasReadyCoin = false,
                    hunger = nextHunger,
                    water = nextWater,
                    happiness = nextHappiness,
                    isSleeping = nextSleep
                )
            }
        }

        // Grow planted wheat plots smoothly from seeds (0f) -> ripe golden wheat (1f)
        val growStep = dt / current.wheatGrowDurationSec
        val activeWheatCount = current.wheatSquareCount
        var anyWheatReadyNow = false
        val updatedWheatPlots = current.wheatPlots.map { plot ->
            if (plot.index < activeWheatCount && plot.state == WheatPlotState.GROWING) {
                val np = (plot.progress + growStep).coerceIn(0f, 1f)
                if (np >= 1f) {
                    anyWheatReadyNow = true
                    plot.copy(state = WheatPlotState.READY, progress = 1f)
                } else {
                    plot.copy(progress = np)
                }
            } else plot
        }
        if (anyWheatReadyNow) {
            spawnPopup("القمح جاهز للحصاد!", 0.44f, 0.75f)
        }

        // Grow planted corn plots smoothly from seeds (0f) -> ripe golden corn (1f)
        val cornStep = dt / current.cornGrowDurationSec
        val activeCornCount = current.cornSquareCount
        var anyCornReadyNow = false
        val updatedCornPlots = current.cornPlots.map { plot ->
            if (plot.index < activeCornCount && plot.state == WheatPlotState.GROWING) {
                val np = (plot.progress + cornStep).coerceIn(0f, 1f)
                if (np >= 1f) {
                    anyCornReadyNow = true
                    plot.copy(state = WheatPlotState.READY, progress = 1f)
                } else {
                    plot.copy(progress = np)
                }
            } else plot
        }
        if (anyCornReadyNow) {
            spawnPopup("الذرة جاهزة للحصاد!", 0.80f, 0.80f)
        }

        var updatedState = current.copy(
            animals = updatedAnimals,
            wheatPlots = updatedWheatPlots,
            cornPlots = updatedCornPlots,
            flyingCash = updatedParticles,
            pendingFarmCash = current.pendingFarmCash + farmCashAdded,
            pendingFarmUsd = current.pendingFarmUsd + farmUsdAdded,
            storedMilk = current.storedMilk + milkAdd,
            storedEggs = current.storedEggs + eggAdd,
            storedWool = current.storedWool + woolAdd,
            storedFur = current.storedFur + furAdd,
            feedRemainingSec = if (decSecond && current.feedRemainingSec > 0) {
                current.feedRemainingSec - 1
            } else current.feedRemainingSec,
            doubleCoinsRemainingSec = if (decSecond && current.doubleCoinsRemainingSec > 0) {
                current.doubleCoinsRemainingSec - 1
            } else current.doubleCoinsRemainingSec
        )

        // Worker auto-collects cash pads & gently feeds/waters hungry animals while open!
        if (updatedState.workerCount > 0) {
            val collectInterval = (5.5f / updatedState.workerCount.coerceAtLeast(1)).coerceAtLeast(1.8f)
            workerCollectAccumulator += dt
            if (workerCollectAccumulator >= collectInterval) {
                workerCollectAccumulator = 0f
                if (updatedState.pendingTotalCash > 0L) {
                    updatedState = performCollectAll(updatedState, silentIfZero = true, byWorker = true)
                }
                // Workers also keep animals fed & hydrated when stock is high
                if (updatedState.hungryOrThirstyCount > 0 && updatedState.workerCount >= 2) {
                    updatedState = updatedState.copy(
                        animals = updatedState.animals.map {
                            it.copy(
                                hunger = (it.hunger + 12f).coerceAtMost(100f),
                                water = (it.water + 12f).coerceAtMost(100f)
                            )
                        }
                    )
                }
            }
        }

        // Gentle sickness chance
        if (updatedState.animals.count { !it.isSick } >= 4) {
            sicknessAccumulator += dt
            if (sicknessAccumulator >= 135f) {
                sicknessAccumulator = 0f
                val healthyInCity = updatedState.animals.filter { it.cityId == updatedState.activeCity && !it.isSick }
                val sickInCity = updatedState.animals.count { it.cityId == updatedState.activeCity && it.isSick }
                if (healthyInCity.isNotEmpty() && sickInCity < 1 && Random.nextFloat() < 0.35f) {
                    val target = healthyInCity.random()
                    updatedState = updatedState.copy(
                        animals = updatedState.animals.map {
                            if (it.id == target.id) it.copy(isSick = true, hasReadyCoin = false) else it
                        }
                    )
                    spawnPopup("عيان!", target.normX, (target.normY - 0.14f).coerceAtLeast(0.12f), isAlert = true)
                    showBanner("في ${target.type.titleAr} محتاج دكتور — العلاج بـ ${GameFormat.coins(updatedState.vetCost)}")
                }
            }
        }

        // Rewarded ad break countdown
        val activeAd = updatedState.adBreak
        if (activeAd != null) {
            adTickAccumulator += dt
            if (adTickAccumulator >= 1f) {
                adTickAccumulator -= 1f
                val nextSec = activeAd.secondsRemaining - 1
                updatedState = if (nextSec <= 0) {
                    grantAdReward(updatedState, activeAd.rewardType)
                } else {
                    updatedState.copy(adBreak = activeAd.copy(secondsRemaining = nextSec))
                }
            }
        } else {
            adTickAccumulator = 0f
        }

        _uiState.value = updatedState

        // Gentle ambient bird chirps & occasional animal sounds (NO music!)
        if (updatedState.isSoundEnabled && updatedState.adBreak == null) {
            birdSoundAccumulator += dt
            if (birdSoundAccumulator >= nextBirdDelaySec) {
                birdSoundAccumulator = 0f
                nextBirdDelaySec = 7f + Random.nextFloat() * 9f
                soundManager.playBird(volume = 0.24f)
            }
            val cityAnimals = updatedState.animals.filter { it.cityId == updatedState.activeCity && !it.isSick && !it.isSleeping }
            if (cityAnimals.isNotEmpty()) {
                animalAmbientAccumulator += dt
                if (animalAmbientAccumulator >= nextAnimalDelaySec) {
                    animalAmbientAccumulator = 0f
                    nextAnimalDelaySec = 13f + Random.nextFloat() * 11f
                    soundManager.playAnimal(cityAnimals.random().type, volume = 0.28f)
                }
            }
        }

        autoSaveAccumulator += dt
        if (autoSaveAccumulator >= 4f) {
            autoSaveAccumulator = 0f
            persistNow()
        }
    }

    // ---- Core Animal Care & Product Tycoon Actions ----

    fun feedAndWaterAnimals() {
        val current = _uiState.value
        val cityAnimals = current.animals.filter { it.cityId == current.activeCity }
        if (cityAnimals.isEmpty()) {
            showBanner("اشتري حيوانات الأول!")
            return
        }
        val needFood = cityAnimals.any { it.hunger < 92f }
        val needWater = cityAnimals.any { it.water < 92f }

        var updated = current.copy(
            animals = current.animals.map { a ->
                if (a.cityId == current.activeCity) {
                    a.copy(
                        hunger = 100f,
                        water = 100f,
                        happiness = (a.happiness + 18f).coerceAtMost(100f),
                        isSleeping = false
                    )
                } else a
            }
        )
        if (needFood) updated = bumpQuest(updated, QuestId.FEED_ANIMALS, 1)
        if (needWater) updated = bumpQuest(updated, QuestId.WATER_ANIMALS, 1)
        updated = awardXp(updated, 18)
        _uiState.value = updated
        soundManager.playAnimal(cityAnimals.random().type, volume = 0.55f)
        spawnPopup("طعام وماء +18 XP", 0.48f, 0.22f)
        showBanner("أطعمت وسقيت الحيوانات — الإنتاج صار أسرع!")
        persistNow()
    }

    fun collectProductsFromPad() {
        val current = _uiState.value
        val total = current.totalStoredProducts
        if (total <= 0) return

        val m = current.storedMilk
        val e = current.storedEggs
        val w = current.storedWool
        val f = current.storedFur

        var updated = current.copy(
            carriedMilk = current.carriedMilk + m,
            carriedEggs = current.carriedEggs + e,
            carriedWool = current.carriedWool + w,
            carriedFur = current.carriedFur + f,
            storedMilk = 0,
            storedEggs = 0,
            storedWool = 0,
            storedFur = 0
        )
        if (m > 0) updated = bumpQuest(updated, QuestId.COLLECT_MILK, m)
        if (e > 0) updated = bumpQuest(updated, QuestId.COLLECT_EGGS, e)
        if (w > 0) updated = bumpQuest(updated, QuestId.COLLECT_WOOL, w)
        updated = awardXp(updated, (total * 3).coerceIn(8, 60))
        _uiState.value = updated
        spawnPopup("+$total منتجات", 0.78f, 0.26f)
        showBanner("شلت $total منتجات — وصّلها مركز البيع!")
        persistNow()
    }

    fun sellCarriedProductsAtMarket() {
        val current = _uiState.value
        val totalCarried = current.carriedProductsTotal
        if (totalCarried <= 0) {
            if (current.totalStoredProducts > 0) {
                showBanner("اجمع المنتجات من الصناديق الأول!")
            }
            return
        }

        val revenue = current.carriedProductsValue()
        var updated = current.copy(
            carriedMilk = 0,
            carriedEggs = 0,
            carriedWool = 0,
            carriedFur = 0,
            pendingMeatCash = current.pendingMeatCash + revenue
        )
        updated = bumpQuest(updated, QuestId.SELL_PRODUCTS, totalCarried)
        updated = awardXp(updated, (totalCarried * 5).coerceIn(12, 90))
        _uiState.value = updated
        spawnPopup("+${GameFormat.coins(revenue)} أوراق", 0.78f, 0.50f)
        showBanner("بعت $totalCarried منتجات! استلم ${GameFormat.coins(revenue)} من مربع القروش")
        persistNow()
    }

    fun breedAnimal(type: AnimalType) {
        val current = _uiState.value
        val sameSpecies = current.animals.count { it.cityId == current.activeCity && it.type == type }
        if (sameSpecies < 2) {
            showBanner("لازم يكون عندك 2 من ${type.titleAr} للتكاثر!")
            return
        }
        if (current.currentPenCount >= current.penCapacity) {
            showBanner("الحظيرة اتملت! وسّع مربع جديد للتكاثر")
            return
        }
        val fee = (type.cost / 4L).coerceAtLeast(500L)
        if (current.coins < fee) {
            showBanner("التكاثر محتاج ${GameFormat.coins(fee)} قروش رعاية")
            return
        }
        completeBuyAnimal(type = type, targetCity = current.activeCity, gemsSpent = 0L, coinCost = fee, isBreed = true)
    }

    fun upgradeBuilding(id: BuildingId) {
        val current = _uiState.value
        val level = current.buildingLevel(id)
        if (level >= id.maxLevel) {
            showBanner("${id.titleAr} وصلت أقصى مستوى!")
            return
        }
        if (current.farmStage.level < id.unlockStageLevel) {
            showBanner("بتفتح في المرحلة ${id.unlockStageLevel}!")
            return
        }
        val cost = id.upgradeCost(level)
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لتطوير ${id.titleAr}")
            return
        }
        val newLevel = level + 1
        var updated = current.copy(
            coins = current.coins - cost,
            buildingLevels = current.buildingLevels + (id to newLevel)
        )
        updated = bumpQuest(updated, QuestId.UPGRADE_BARN, 1)
        updated = awardXp(updated, 55 + newLevel * 20)
        _uiState.value = updated
        spawnPopup("${id.titleAr} Lv.$newLevel", 0.50f, 0.34f)
        showBanner("طوّرت ${id.titleAr} للمستوى $newLevel!")
        persistNow()
    }

    fun upgradeSpeed() {
        val current = _uiState.value
        val cost = current.speedUpgradeCost
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لسرعة الإنتاج")
            return
        }
        var updated = current.copy(
            coins = current.coins - cost,
            speedLevel = current.speedLevel + 1
        )
        updated = awardXp(updated, 45)
        _uiState.value = updated
        showBanner("سرعة الإنتاج بقت مستوى ${updated.speedLevel}!")
        persistNow()
    }

    fun upgradeQuality() {
        val current = _uiState.value
        val cost = current.qualityUpgradeCost
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لجودة المنتجات")
            return
        }
        var updated = current.copy(
            coins = current.coins - cost,
            qualityLevel = current.qualityLevel + 1
        )
        updated = awardXp(updated, 45)
        _uiState.value = updated
        showBanner("جودة المنتجات بقت مستوى ${updated.qualityLevel}!")
        persistNow()
    }

    fun upgradeEquipment() {
        val current = _uiState.value
        val cost = current.equipmentUpgradeCost
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لتطوير المعدات")
            return
        }
        var updated = current.copy(
            coins = current.coins - cost,
            equipmentLevel = current.equipmentLevel + 1
        )
        updated = awardXp(updated, 55)
        _uiState.value = updated
        showBanner("المعدات الزراعية بقت مستوى ${updated.equipmentLevel}!")
        persistNow()
    }

    // ---- Big Upgradeable Wheat & Corn Fields + Dedicated Crop Market (سوق المحاصيل) ----

    fun setShowCropMarket(show: Boolean) {
        _uiState.value = _uiState.value.copy(showCropMarket = show)
    }

    fun plantAllWheat() {
        val current = _uiState.value
        val activeCount = current.wheatSquareCount
        var planted = 0
        val nextPlots = current.wheatPlots.map { plot ->
            if (plot.index < activeCount && plot.state == WheatPlotState.EMPTY) {
                planted++
                plot.copy(state = WheatPlotState.GROWING, progress = 0.04f)
            } else plot
        }
        if (planted <= 0) {
            if (current.readyWheatCount > 0) {
                harvestWheat()
            } else {
                showBanner("القمح بينمو هسي — اصبر شوية!")
            }
            return
        }
        var updated = current.copy(wheatPlots = nextPlots)
        updated = awardXp(updated, (planted * 4).coerceIn(8, 30))
        _uiState.value = updated
        spawnPopup("زرعت $planted قمح!", 0.245f, 0.82f)
        showBanner("زرعت $planted أحواض قمح كبيرة — احصدها وبيعها في سوق المحاصيل!")
        persistNow()
    }

    fun harvestWheat() {
        val current = _uiState.value
        val activeCount = current.wheatSquareCount
        var harvested = 0
        val nextPlots = current.wheatPlots.map { plot ->
            if (plot.index < activeCount && plot.state == WheatPlotState.READY) {
                harvested++
                plot.copy(state = WheatPlotState.EMPTY, progress = 0f)
            } else plot
        }
        if (harvested <= 0) {
            if (current.emptyWheatCount > 0) plantAllWheat()
            else showBanner("القمح لسا بينمو — قرّب يقوم!")
            return
        }
        var updated = current.copy(
            wheatPlots = nextPlots,
            storedWheat = current.storedWheat + harvested
        )
        updated = awardXp(updated, (harvested * 5).coerceIn(10, 45))
        _uiState.value = updated
        spawnPopup("+$harvested قمح للسوق", 0.245f, 0.80f)
        showBanner("حصدت $harvested قمح! روح سوق المحاصيل وبيعه (1K للحوض)!")
        persistNow()
    }

    fun harvestAndSellWheat() {
        harvestWheat()
    }

    fun onWheatPlotTapped(index: Int) {
        val current = _uiState.value
        if (index >= current.wheatSquareCount) {
            upgradeWheatField()
            return
        }
        val plot = current.wheatPlots.getOrNull(index) ?: return
        when (plot.state) {
            WheatPlotState.EMPTY -> plantAllWheat()
            WheatPlotState.READY -> harvestWheat()
            WheatPlotState.GROWING -> {
                val pct = (plot.progress * 100).toInt().coerceIn(0, 99)
                showBanner("القمح بينمو... $pct%")
            }
        }
    }

    fun upgradeWheatField() {
        val current = _uiState.value
        if (!current.wheatCanUpgrade) {
            showBanner("حقل القمح وصل أقصى توسعة (${GameUiState.MAX_WHEAT_PLOTS} أحواض كبيرة)!")
            return
        }
        val cost = current.wheatUpgradeCost
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لتطوير حقل القمح")
            return
        }
        val nextLevel = current.wheatFieldLevel + 1
        var updated = current.copy(
            coins = current.coins - cost,
            wheatFieldLevel = nextLevel
        )
        updated = awardXp(updated, 45)
        _uiState.value = updated
        spawnPopup("قمح Lv.$nextLevel (+حوض كبير)", 0.245f, 0.78f)
        showBanner("طوّرت حقل القمح! بقى ${updated.wheatSquareCount} أحواض كبيرة!")
        persistNow()
    }

    fun plantAllCorn() {
        val current = _uiState.value
        val activeCount = current.cornSquareCount
        var planted = 0
        val nextPlots = current.cornPlots.map { plot ->
            if (plot.index < activeCount && plot.state == WheatPlotState.EMPTY) {
                planted++
                plot.copy(state = WheatPlotState.GROWING, progress = 0.04f)
            } else plot
        }
        if (planted <= 0) {
            if (current.readyCornCount > 0) {
                harvestCorn()
            } else {
                showBanner("الذرة بتنمو هسي — اصبر شوية!")
            }
            return
        }
        var updated = current.copy(cornPlots = nextPlots)
        updated = awardXp(updated, (planted * 5).coerceIn(10, 35))
        _uiState.value = updated
        spawnPopup("زرعت $planted ذرة!", 0.755f, 0.82f)
        showBanner("زرعت $planted أحواض ذرة — بيعها في سوق المحاصيل بـ 1.5K للحوض!")
        persistNow()
    }

    fun harvestCorn() {
        val current = _uiState.value
        val activeCount = current.cornSquareCount
        var harvested = 0
        val nextPlots = current.cornPlots.map { plot ->
            if (plot.index < activeCount && plot.state == WheatPlotState.READY) {
                harvested++
                plot.copy(state = WheatPlotState.EMPTY, progress = 0f)
            } else plot
        }
        if (harvested <= 0) {
            if (current.emptyCornCount > 0) plantAllCorn()
            else showBanner("الذرة لسا بتنمو — قرّبت تقوم!")
            return
        }
        var updated = current.copy(
            cornPlots = nextPlots,
            storedCorn = current.storedCorn + harvested
        )
        updated = awardXp(updated, (harvested * 6).coerceIn(12, 50))
        _uiState.value = updated
        spawnPopup("+$harvested ذرة للسوق", 0.755f, 0.80f)
        showBanner("حصدت $harvested ذرة! روح سوق المحاصيل وبيعها (1.5K للحوض)!")
        persistNow()
    }

    fun onCornPlotTapped(index: Int) {
        val current = _uiState.value
        if (index >= current.cornSquareCount) {
            upgradeCornField()
            return
        }
        val plot = current.cornPlots.getOrNull(index) ?: return
        when (plot.state) {
            WheatPlotState.EMPTY -> plantAllCorn()
            WheatPlotState.READY -> harvestCorn()
            WheatPlotState.GROWING -> {
                val pct = (plot.progress * 100).toInt().coerceIn(0, 99)
                showBanner("الذرة بتنمو... $pct%")
            }
        }
    }

    fun upgradeCornField() {
        val current = _uiState.value
        if (!current.cornCanUpgrade) {
            showBanner("حقل الذرة وصل أقصى توسعة (${GameUiState.MAX_CORN_PLOTS} أحواض كبيرة)!")
            return
        }
        val cost = current.cornUpgradeCost
        if (current.coins < cost) {
            showBanner("محتاج ${GameFormat.coins(cost)} لتطوير حقل الذرة")
            return
        }
        val nextLevel = current.cornFieldLevel + 1
        var updated = current.copy(
            coins = current.coins - cost,
            cornFieldLevel = nextLevel
        )
        updated = awardXp(updated, 55)
        _uiState.value = updated
        spawnPopup("ذرة Lv.$nextLevel (+حوض كبير)", 0.755f, 0.78f)
        showBanner("طوّرت حقل الذرة! بقى ${updated.cornSquareCount} أحواض كبيرة!")
        persistNow()
    }

    fun sellWheatAtCropMarket() {
        val current = _uiState.value
        val count = current.storedWheat
        if (count <= 0) {
            showBanner("ما عندك قمح جاهز للبيع — احصد القمح أول!")
            return
        }
        val gain = count * GameUiState.WHEAT_PRICE_PER_SQUARE
        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            storedWheat = 0,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, (count * 6).coerceIn(10, 60))
        _uiState.value = updated
        spawnCashBurst(0.50f, 0.728f, count = count.coerceIn(3, 8))
        spawnPopup("+${GameFormat.coins(gain)} قمح", 0.50f, 0.695f)
        showBanner("بعت $count قمح في سوق المحاصيل بـ ${GameFormat.coins(gain)}!")
        persistNow()
    }

    fun sellCornAtCropMarket() {
        val current = _uiState.value
        val count = current.storedCorn
        if (count <= 0) {
            showBanner("ما عندك ذرة جاهزة للبيع — احصد الذرة أول!")
            return
        }
        val gain = count * GameUiState.CORN_PRICE_PER_SQUARE
        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            storedCorn = 0,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, (count * 8).coerceIn(12, 70))
        _uiState.value = updated
        spawnCashBurst(0.50f, 0.728f, count = count.coerceIn(3, 9))
        spawnPopup("+${GameFormat.coins(gain)} ذرة", 0.50f, 0.695f)
        showBanner("بعت $count ذرة في سوق المحاصيل بـ ${GameFormat.coins(gain)}!")
        persistNow()
    }

    fun sellAllCropsAtMarket() {
        val current = _uiState.value
        val wCount = current.storedWheat
        val cCount = current.storedCorn
        if (wCount <= 0 && cCount <= 0) {
            showBanner("ما عندك محاصيل للبيع هسي!")
            return
        }
        val gain = wCount * GameUiState.WHEAT_PRICE_PER_SQUARE + cCount * GameUiState.CORN_PRICE_PER_SQUARE
        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            storedWheat = 0,
            storedCorn = 0,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, ((wCount + cCount) * 7).coerceIn(15, 90))
        _uiState.value = updated
        spawnCashBurst(0.50f, 0.728f, count = (wCount + cCount).coerceIn(4, 10))
        spawnPopup("+${GameFormat.coins(gain)} محاصيل", 0.50f, 0.695f)
        showBanner("بعت كل المحاصيل ($wCount قمح + $cCount ذرة) بـ ${GameFormat.coins(gain)}!")
        persistNow()
    }

    fun claimQuest(quest: QuestId) {
        val current = _uiState.value
        if (quest in current.claimedQuests) return
        val progress = current.questProgress[quest] ?: 0
        if (progress < quest.target) return

        val newCoins = current.coins + quest.rewardCoins
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + quest.rewardCoins,
            gems = current.gems + quest.rewardGems,
            claimedQuests = current.claimedQuests + quest,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, quest.rewardXp)
        _uiState.value = updated
        spawnCashBurst(0.50f, 0.36f, count = 5)
        spawnPopup("+${GameFormat.coins(quest.rewardCoins)} +${quest.rewardGems}💎", 0.50f, 0.32f)
        showBanner("استلمت مكافأة: ${quest.titleAr}!")
        persistNow()
    }

    private fun bumpQuest(state: GameUiState, quest: QuestId, delta: Int): GameUiState {
        val oldVal = state.questProgress[quest] ?: 0
        if (oldVal >= quest.target) return state
        val nextVal = (oldVal + delta).coerceAtMost(quest.target)
        return state.copy(questProgress = state.questProgress + (quest to nextVal))
    }

    private fun awardXp(state: GameUiState, amount: Int): GameUiState {
        var xp = state.xp + amount
        var lvl = state.playerLevel
        var leveledUp = false
        while (xp >= 100 + (lvl - 1) * 75) {
            xp -= (100 + (lvl - 1) * 75)
            lvl++
            leveledUp = true
        }
        if (leveledUp) {
            spawnPopup("المستوى $lvl!", 0.50f, 0.24f)
            val newStage = com.example.data.FarmStage.compute(lvl, state.animals.size)
            val oldStage = state.farmStage
            if (newStage.level > oldStage.level) {
                showBanner("مبروك! وصلت ${newStage.titleAr}!")
            } else {
                showBanner("ترقيت للمستوى $lvl! +${lvl * 1_000L} مكافأة")
            }
            return state.copy(
                xp = xp,
                playerLevel = lvl,
                coins = state.coins + lvl * 1_000L,
                gems = state.gems + 5L
            )
        }
        return state.copy(xp = xp, playerLevel = lvl)
    }

    private fun spawnCashBurst(startX: Float, startY: Float, count: Int = 4) {
        val added = List(count) { i ->
            FlyingCashParticle(
                id = cashParticleSeq++,
                startX = (startX + (i - count / 2f) * 0.03f).coerceIn(0.08f, 0.92f),
                startY = (startY + (Random.nextFloat() - 0.5f) * 0.04f).coerceIn(0.10f, 0.90f),
                progress = 0f
            )
        }
        _uiState.update { it.copy(flyingCash = (it.flyingCash + added).takeLast(14)) }
    }

    // ---- Existing Audio / Controls / Economy Functions (Preserved) ----

    fun toggleSound() {
        val enabled = soundManager.toggleEnabled()
        _uiState.update { it.copy(isSoundEnabled = enabled) }
        if (enabled) soundManager.playBird(volume = 0.35f)
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun toggleCameraZoom() {
        _uiState.update { it.copy(cameraZoomed = !it.cameraZoomed) }
    }

    fun onPauseAudio() = soundManager.pause()
    fun onResumeAudio() = soundManager.resume()

    fun collectCoin(animalId: Long) {
        val current = _uiState.value
        val target = current.animals.firstOrNull { it.id == animalId } ?: return
        if (target.isSick) {
            soundManager.playAnimal(target.type, volume = 0.45f)
            showBanner("${target.type.titleAr} عيان! اطلب الدكتور البيطري بـ 1K")
            return
        }
        soundManager.playAnimal(target.type, volume = 0.58f)
        // Friendly pat boosts happiness slightly!
        _uiState.update { st ->
            st.copy(
                animals = st.animals.map {
                    if (it.id == animalId) it.copy(
                        happiness = (it.happiness + 8f).coerceAtMost(100f),
                        isSleeping = false
                    ) else it
                }
            )
        }
        spawnPopup(
            "${target.type.productType.titleAr}",
            target.normX,
            (target.normY - 0.08f).coerceAtLeast(0.10f)
        )
    }

    fun collectAllCoins() {
        val current = _uiState.value
        val next = performCollectAll(current, silentIfZero = false, byWorker = false)
        _uiState.value = next
        if (current.pendingTotalCash > 0L) spawnCashBurst(0.78f, 0.28f, count = 5)
        persistNow()
    }

    private fun performCollectAll(
        state: GameUiState,
        silentIfZero: Boolean,
        byWorker: Boolean
    ): GameUiState {
        val totalGain = state.pendingFarmCash + state.pendingMeatCash
        val totalUsd = state.pendingFarmUsd

        if (totalGain <= 0L && totalUsd <= 0L) {
            if (!silentIfZero) showBanner("ما في قروش في المربعات هسي — اصبر شوية!")
            return state
        }

        val newCoins = state.coins + totalGain
        val newPeak = maxOf(state.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)

        spawnPopup(
            text = if (byWorker) "العامل +${GameFormat.coins(totalGain)}" else "+${GameFormat.coins(totalGain)}",
            normX = 0.78f,
            normY = 0.25f,
            isUsd = totalUsd > 0L
        )

        val boosted = state.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = state.totalCoinsEarned + totalGain,
            usdExport = state.usdExport + totalUsd,
            pendingFarmCash = 0L,
            pendingFarmUsd = 0L,
            pendingMeatCash = 0L,
            newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
        )
        return if (byWorker) boosted else awardXp(boosted, 10)
    }

    fun collectFarmCashPad() {
        val current = _uiState.value
        val gain = current.pendingFarmCash
        val usd = current.pendingFarmUsd
        if (gain <= 0L && usd <= 0L) return

        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            usdExport = current.usdExport + usd,
            pendingFarmCash = 0L,
            pendingFarmUsd = 0L,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, 8)
        _uiState.value = updated
        spawnCashBurst(0.79f, 0.285f, count = 4)
        val label = if (usd > 0L) "+${GameFormat.coins(gain)} +$usd$" else "+${GameFormat.coins(gain)}"
        spawnPopup(label, 0.79f, 0.24f, isUsd = usd > 0L)
        persistNow()
    }

    fun pickupMeatFromPad() {
        val current = _uiState.value
        if (current.totalMeatCount <= 0) return

        val picked = current.totalMeatCount
        _uiState.update {
            it.copy(
                carriedSheepMeat = it.carriedSheepMeat + it.sheepMeat,
                carriedGoatMeat = it.carriedGoatMeat + it.goatMeat,
                carriedCowMeat = it.carriedCowMeat + it.cowMeat,
                carriedCamelMeat = it.carriedCamelMeat + it.camelMeat,
                sheepMeat = 0,
                goatMeat = 0,
                cowMeat = 0,
                camelMeat = 0
            )
        }
        spawnPopup("+$picked لحم في إيدك", 0.44f, 0.54f)
        showBanner("شلت $picked قطع لحم — امشي مربع بيع اللحم!")
        persistNow()
    }

    fun sellCarriedMeatAtMarket() {
        val current = _uiState.value
        val totalCarried = current.carriedMeatTotal
        if (totalCarried <= 0) {
            if (current.totalMeatCount > 0) {
                showBanner("امشي مربع استلام اللحم الصغير الأول عشان تشيل اللحم")
            }
            return
        }

        val revenue =
            current.carriedSheepMeat * AnimalType.SHEEP.meatSellValue +
                current.carriedGoatMeat * AnimalType.GOAT.meatSellValue +
                current.carriedCowMeat * AnimalType.COW.meatSellValue +
                current.carriedCamelMeat * AnimalType.CAMEL.meatSellValue

        var updated = current.copy(
            carriedSheepMeat = 0,
            carriedGoatMeat = 0,
            carriedCowMeat = 0,
            carriedCamelMeat = 0,
            pendingMeatCash = current.pendingMeatCash + revenue
        )
        updated = awardXp(updated, 15)
        _uiState.value = updated
        spawnPopup("+${GameFormat.coins(revenue)} أوراق", 0.62f, 0.52f)
        showBanner("بعت $totalCarried قطع لحم! استلم ${GameFormat.coins(revenue)} من المربع الصغير")
        persistNow()
    }

    fun collectMeatCashPad() {
        val current = _uiState.value
        val gain = current.pendingMeatCash
        if (gain <= 0L) return

        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        var updated = current.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            pendingMeatCash = 0L,
            newlyUnlockedCity = unlocked ?: current.newlyUnlockedCity
        )
        updated = awardXp(updated, 8)
        _uiState.value = updated
        spawnCashBurst(0.565f, 0.54f, count = 4)
        spawnPopup("+${GameFormat.coins(gain)}", 0.565f, 0.48f)
        persistNow()
    }

    fun buyAnimal(type: AnimalType) {
        val current = _uiState.value
        val targetCity = current.activeCity
        if (current.currentPenCount >= current.penCapacity) {
            showBanner("المزرعة اتملت! وسّع مربع جديد عشان تشيل حيوانات أكتر")
            return
        }
        if (current.coins < type.cost) {
            if (!current.isOnline && tryOfferGemPurchase(type.titleAr, type.cost, GemAction.BuyAnimal(type))) {
                return
            }
            if (type == AnimalType.SHEEP && current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_SHEEP) }
            } else if (!tryOfferGemPurchase(type.titleAr, type.cost, GemAction.BuyAnimal(type))) {
                showBanner("محتاج ${GameFormat.coins(type.cost)} لـ${type.titleAr}")
            }
            return
        }
        completeBuyAnimal(type = type, targetCity = targetCity, gemsSpent = 0L, coinCost = type.cost, isBreed = false)
    }

    private fun completeBuyAnimal(
        type: AnimalType,
        targetCity: CityId,
        gemsSpent: Long,
        coinCost: Long,
        isBreed: Boolean
    ) {
        val current = _uiState.value
        val (nx, ny) = pickNiceSpot(current.animals.filter { it.cityId == targetCity })
        val newAnimal = PenAnimal(
            id = 0L,
            type = type,
            cityId = targetCity,
            normX = nx,
            normY = ny,
            facingRight = Random.nextBoolean(),
            coinProgressSec = 0f,
            hasReadyCoin = false,
            isSick = false,
            hunger = 95f,
            water = 95f,
            happiness = 95f,
            productionLevel = 1
        )

        viewModelScope.launch {
            val insertedId = repository.insertAnimal(newAnimal)
            val added = newAnimal.copy(id = insertedId)
            val bonusGems = if (isBreed) 3L else GameUiState.GEMS_PER_ANIMAL_BUY
            _uiState.update { state ->
                var next = state.copy(
                    coins = (state.coins - coinCost).coerceAtLeast(0L),
                    gems = (state.gems - gemsSpent).coerceAtLeast(0L) + bonusGems,
                    animals = state.animals + added
                )
                if (type == AnimalType.COW) next = bumpQuest(next, QuestId.BUY_COWS, 1)
                awardXp(next, if (isBreed) 40 else 30)
            }
            spawnPopup(
                if (isBreed) "مولود ${type.titleAr} +${bonusGems}💎" else "+${type.titleAr} +${bonusGems}💎",
                nx,
                (ny - 0.08f).coerceAtLeast(0.10f)
            )
            soundManager.playAnimal(type, volume = 0.72f)
            persistNow()
        }
    }

    fun buyFeed() {
        val current = _uiState.value
        if (current.coins < current.feedCost) {
            if (!tryOfferGemPurchase("علف ×2 سرعة", current.feedCost, GemAction.BuyFeed)) {
                showBanner("قروشك ما كفاية! العلف بـ ${GameFormat.coins(current.feedCost)}")
            }
            return
        }
        val extraMin = 10 + current.buildingLevel(BuildingId.FEED_STORAGE) * 3
        val updated = current.copy(
            coins = current.coins - current.feedCost,
            feedRemainingSec = current.feedRemainingSec + extraMin * 60
        )
        _uiState.value = awardXp(updated, 15)
        showBanner("العلف شغال ×2 سرعة لمدة $extraMin دقايق!")
        persistNow()
    }

    fun hireWorker() {
        val current = _uiState.value
        val cost = current.workerHireCost
        if (current.coins < cost) {
            if (!current.isOnline && tryOfferGemPurchase("توظيف عامل", cost, GemAction.HireWorker)) {
                return
            }
            if (current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_WORKER) }
            } else if (!tryOfferGemPurchase("توظيف عامل", cost, GemAction.HireWorker)) {
                showBanner("محتاج ${GameFormat.coins(cost)} عشان توظف عامل")
            }
            return
        }
        val updated = current.copy(
            coins = current.coins - cost,
            workerCount = current.workerCount + 1
        )
        _uiState.value = awardXp(updated, 45)
        showBanner("وظّفت عامل جديد بـ ${GameFormat.coins(cost)}!")
        persistNow()
    }

    fun upgradePen() {
        val current = _uiState.value
        val cost = current.penUpgradeCost
        if (current.coins < cost) {
            if (!current.isOnline && tryOfferGemPurchase("إضافة مربع للمزرعة", cost, GemAction.UpgradePen)) {
                return
            }
            if (current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_PEN_UPGRADE) }
            } else if (!tryOfferGemPurchase("إضافة مربع للمزرعة", cost, GemAction.UpgradePen)) {
                showBanner("محتاج ${GameFormat.coins(cost)} لإضافة مربع جديد")
            }
            return
        }
        val nextLevel = current.penLevel + 1
        var updated = current.copy(
            coins = current.coins - cost,
            penLevel = nextLevel
        )
        updated = bumpQuest(updated, QuestId.UPGRADE_BARN, 1)
        _uiState.value = awardXp(updated, 60)
        showBanner("وسّعت المزرعة! بقت ${3 + nextLevel} مربعات (${updated.penCapacity} سعة)")
        persistNow()
    }

    fun callVet() {
        val current = _uiState.value
        val sickAnimal = current.animals.firstOrNull { it.cityId == current.activeCity && it.isSick }
            ?: current.animals.firstOrNull { it.isSick } ?: return

        if (current.coins < current.vetCost) {
            if (!tryOfferGemPurchase("الدكتور البيطري", current.vetCost, GemAction.CallVet)) {
                showBanner("محتاج ${GameFormat.coins(current.vetCost)} للدكتور")
            }
            return
        }
        _uiState.update { state ->
            awardXp(
                state.copy(
                    coins = state.coins - state.vetCost,
                    animals = state.animals.map {
                        if (it.id == sickAnimal.id) it.copy(isSick = false, coinProgressSec = 0f, happiness = 90f) else it
                    }
                ),
                20
            )
        }
        spawnPopup("طاب!", sickAnimal.normX, (sickAnimal.normY - 0.14f).coerceAtLeast(0.12f))
        persistNow()
    }

    private fun tryOfferGemPurchase(titleAr: String, totalCost: Long, action: GemAction): Boolean {
        val current = _uiState.value
        val deficit = (totalCost - current.coins).coerceAtLeast(0L)
        if (deficit <= 0L) return false
        val gemsNeeded = (deficit + GameUiState.GEM_VALUE_USD - 1L) / GameUiState.GEM_VALUE_USD
        if (current.gems >= gemsNeeded && gemsNeeded > 0L) {
            _uiState.update {
                it.copy(
                    pendingGemPurchase = PendingGemPurchase(
                        titleAr = titleAr,
                        totalCost = totalCost,
                        currentCoins = current.coins,
                        gemsNeeded = gemsNeeded,
                        action = action
                    )
                )
            }
            return true
        }
        return false
    }

    fun dismissGemPurchase() = _uiState.update { it.copy(pendingGemPurchase = null) }

    fun confirmGemPurchase() {
        val current = _uiState.value
        val pending = current.pendingGemPurchase ?: return
        _uiState.update { it.copy(pendingGemPurchase = null) }

        if (current.gems < pending.gemsNeeded) {
            showBanner("الجواهر ما كفاية — اشتري حيوانات عشان تجيك 10💎!")
            return
        }

        val coinsToSpend = current.coins.coerceAtMost(pending.totalCost)
        val gemsSpent = pending.gemsNeeded

        when (val action = pending.action) {
            is GemAction.BuyAnimal -> {
                if (current.currentPenCount >= current.penCapacity) {
                    showBanner("المزرعة اتملت! وسّع مربع جديد الأول")
                    return
                }
                completeBuyAnimal(action.type, current.activeCity, gemsSpent, coinsToSpend, isBreed = false)
            }
            GemAction.BuyFeed -> {
                _uiState.update {
                    it.copy(
                        coins = (it.coins - coinsToSpend).coerceAtLeast(0L),
                        gems = (it.gems - gemsSpent).coerceAtLeast(0L),
                        feedRemainingSec = it.feedRemainingSec + 10 * 60
                    )
                }
                showBanner("تم شراء العلف باستخدام ${gemsSpent}💎")
                persistNow()
            }
            GemAction.HireWorker -> {
                _uiState.update {
                    it.copy(
                        coins = (it.coins - coinsToSpend).coerceAtLeast(0L),
                        gems = (it.gems - gemsSpent).coerceAtLeast(0L),
                        workerCount = it.workerCount + 1
                    )
                }
                showBanner("تم توظيف عامل باستخدام ${gemsSpent}💎")
                persistNow()
            }
            GemAction.UpgradePen -> {
                val nextLevel = current.penLevel + 1
                _uiState.update {
                    it.copy(
                        coins = (it.coins - coinsToSpend).coerceAtLeast(0L),
                        gems = (it.gems - gemsSpent).coerceAtLeast(0L),
                        penLevel = nextLevel
                    )
                }
                showBanner("تم توسيع المزرعة باستخدام ${gemsSpent}💎")
                persistNow()
            }
            GemAction.CallVet -> {
                val sickAnimal = current.animals.firstOrNull { it.cityId == current.activeCity && it.isSick }
                    ?: current.animals.firstOrNull { it.isSick } ?: return
                _uiState.update { state ->
                    state.copy(
                        coins = (state.coins - coinsToSpend).coerceAtLeast(0L),
                        gems = (state.gems - gemsSpent).coerceAtLeast(0L),
                        animals = state.animals.map {
                            if (it.id == sickAnimal.id) it.copy(isSick = false, coinProgressSec = 0f) else it
                        }
                    )
                }
                showBanner("طاب ${sickAnimal.type.titleAr} باستخدام ${gemsSpent}💎")
                persistNow()
            }
            GemAction.ExportShipment -> {
                val usdEarned = 150L + current.totalAnimalCount * 20L
                _uiState.update {
                    it.copy(
                        coins = (it.coins - coinsToSpend).coerceAtLeast(0L),
                        gems = (it.gems - gemsSpent).coerceAtLeast(0L),
                        usdExport = it.usdExport + usdEarned,
                        exportShipments = it.exportShipments + 1,
                        showExportDialog = false
                    )
                }
                showBanner("أبحرت الشحنة باستخدام ${gemsSpent}💎 وكسبت +${usdEarned}$")
                persistNow()
            }
        }
    }

    fun convertGemsToCoins(gemCount: Long) {
        val current = _uiState.value
        if (gemCount <= 0L || current.gems < gemCount) {
            showBanner("ما عندك جواهر كفاية")
            return
        }
        val gain = gemCount * GameUiState.GEM_VALUE_USD
        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)
        _uiState.update {
            it.copy(
                gems = it.gems - gemCount,
                coins = newCoins,
                peakCoins = newPeak,
                totalCoinsEarned = it.totalCoinsEarned + gain,
                newlyUnlockedCity = unlocked ?: it.newlyUnlockedCity
            )
        }
        spawnPopup("+${GameFormat.coins(gain)}", 0.50f, 0.34f)
        showBanner("حوّلت ${gemCount}💎 إلى ${GameFormat.coins(gain)} قروش")
        persistNow()
    }

    fun convertGemsToUsd(gemCount: Long) {
        val current = _uiState.value
        if (gemCount <= 0L || current.gems < gemCount) {
            showBanner("ما عندك جواهر كفاية")
            return
        }
        val usdGain = gemCount * GameUiState.GEM_VALUE_USD
        _uiState.update {
            it.copy(
                gems = it.gems - gemCount,
                usdExport = it.usdExport + usdGain
            )
        }
        spawnPopup("+${GameFormat.coins(usdGain)}$", 0.50f, 0.34f, isUsd = true)
        showBanner("حوّلت ${gemCount}💎 إلى ${GameFormat.coins(usdGain)}$ دولار")
        persistNow()
    }

    fun sellAnimalByType(type: AnimalType) {
        val current = _uiState.value
        val target = current.animals.firstOrNull { it.cityId == current.activeCity && it.type == type }
            ?: current.animals.firstOrNull { it.type == type }
        if (target == null) {
            showBanner("ما عندك ${type.titleAr} للبيع")
            return
        }
        val price = type.sellValue
        viewModelScope.launch {
            repository.deleteAnimalById(target.id)
            _uiState.update { state ->
                val newCoins = state.coins + price
                val newPeak = maxOf(state.peakCoins, newCoins)
                val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)
                awardXp(
                    state.copy(
                        coins = newCoins,
                        peakCoins = newPeak,
                        totalCoinsEarned = state.totalCoinsEarned + price,
                        animals = state.animals.filterNot { it.id == target.id },
                        newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
                    ),
                    14
                )
            }
            spawnPopup("+${GameFormat.coins(price)}", target.normX, (target.normY - 0.12f).coerceAtLeast(0.12f))
            showBanner("بعت ${type.titleAr} بـ ${GameFormat.coins(price)} قروش")
            persistNow()
        }
    }

    fun harvestMeatFromAnimal(type: AnimalType) {
        val current = _uiState.value
        val target = current.animals.firstOrNull { it.cityId == current.activeCity && it.type == type }
            ?: current.animals.firstOrNull { it.type == type }
        if (target == null) {
            showBanner("ما عندك ${type.titleAr}")
            return
        }
        val cuts = GameUiState.MEAT_CUTS_PER_ANIMAL
        viewModelScope.launch {
            repository.deleteAnimalById(target.id)
            _uiState.update { state ->
                state.copy(
                    animals = state.animals.filterNot { it.id == target.id },
                    sheepMeat = if (type == AnimalType.SHEEP) state.sheepMeat + cuts else state.sheepMeat,
                    goatMeat = if (type == AnimalType.GOAT) state.goatMeat + cuts else state.goatMeat,
                    cowMeat = if (type == AnimalType.COW) state.cowMeat + cuts else state.cowMeat,
                    camelMeat = if (type == AnimalType.CAMEL) state.camelMeat + cuts else state.camelMeat
                )
            }
            spawnPopup("+$cuts ${type.meatNameAr}", 0.44f, 0.50f)
            showBanner("أخدت $cuts قطع ${type.meatNameAr} جاهزة للبيع للناس")
            persistNow()
        }
    }

    fun sellMeat(type: AnimalType, sellAll: Boolean = false) {
        val current = _uiState.value
        val available = current.meatCountFor(type)
        if (available <= 0) {
            showBanner("ما عندك ${type.meatNameAr} في المحل")
            return
        }
        val qty = if (sellAll) available else 1
        val revenue = qty * type.meatSellValue
        _uiState.update { state ->
            val newCoins = state.coins + revenue
            val newPeak = maxOf(state.peakCoins, newCoins)
            val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)
            awardXp(
                state.copy(
                    coins = newCoins,
                    peakCoins = newPeak,
                    totalCoinsEarned = state.totalCoinsEarned + revenue,
                    sheepMeat = if (type == AnimalType.SHEEP) state.sheepMeat - qty else state.sheepMeat,
                    goatMeat = if (type == AnimalType.GOAT) state.goatMeat - qty else state.goatMeat,
                    cowMeat = if (type == AnimalType.COW) state.cowMeat - qty else state.cowMeat,
                    camelMeat = if (type == AnimalType.CAMEL) state.camelMeat - qty else state.camelMeat,
                    newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
                ),
                12
            )
        }
        spawnPopup("+${GameFormat.coins(revenue)}", 0.50f, 0.34f)
        showBanner("بعت $qty قطعة ${type.meatNameAr} بـ ${GameFormat.coins(revenue)} قروش")
        persistNow()
    }

    fun startLeadingAnimal() {
        val current = _uiState.value
        val inCity = current.animals.filter { it.cityId == current.activeCity }
        if (inCity.isEmpty()) {
            showBanner("ما عندك حيوان في الزريبة هسي!")
            return
        }
        val chosen = inCity.firstOrNull { it.type == AnimalType.SHEEP } ?: inCity.first()
        _uiState.update { it.copy(leadingAnimalId = chosen.id) }
        soundManager.playAnimal(chosen.type, volume = 0.65f)
        showBanner("سُقت ${chosen.type.titleAr}! وصّلها سوق البيع أو تقطيع اللحم")
    }

    fun cancelLeadingAnimal() {
        if (_uiState.value.leadingAnimalId == null) return
        _uiState.update { it.copy(leadingAnimalId = null) }
        showBanner("رجّعت الحيوان للزريبة")
    }

    fun deliverLeadingAnimalToMarket() {
        val current = _uiState.value
        val target = current.leadingAnimal ?: return
        val price = target.type.sellValue
        viewModelScope.launch {
            repository.deleteAnimalById(target.id)
            _uiState.update { state ->
                val newCoins = state.coins + price
                val newPeak = maxOf(state.peakCoins, newCoins)
                val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)
                awardXp(
                    state.copy(
                        coins = newCoins,
                        peakCoins = newPeak,
                        totalCoinsEarned = state.totalCoinsEarned + price,
                        leadingAnimalId = null,
                        animals = state.animals.filterNot { it.id == target.id },
                        newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
                    ),
                    22
                )
            }
            spawnCashBurst(0.50f, 0.68f, count = 4)
            spawnPopup("+${GameFormat.coins(price)}", 0.50f, 0.68f)
            showBanner("بعت ${target.type.titleAr} في سوق البيع بـ ${GameFormat.coins(price)} قروش!")
            persistNow()
        }
    }

    fun deliverLeadingAnimalToButcher() {
        val current = _uiState.value
        val target = current.leadingAnimal ?: return
        if (!target.type.isArticulatedRig) {
            deliverLeadingAnimalToMarket()
            return
        }
        val cuts = GameUiState.MEAT_CUTS_PER_ANIMAL
        viewModelScope.launch {
            repository.deleteAnimalById(target.id)
            _uiState.update { state ->
                state.copy(
                    leadingAnimalId = null,
                    animals = state.animals.filterNot { it.id == target.id },
                    sheepMeat = if (target.type == AnimalType.SHEEP) state.sheepMeat + cuts else state.sheepMeat,
                    goatMeat = if (target.type == AnimalType.GOAT) state.goatMeat + cuts else state.goatMeat,
                    cowMeat = if (target.type == AnimalType.COW) state.cowMeat + cuts else state.cowMeat,
                    camelMeat = if (target.type == AnimalType.CAMEL) state.camelMeat + cuts else state.camelMeat
                )
            }
            spawnPopup("+$cuts ${target.type.meatNameAr}", 0.44f, 0.54f)
            showBanner("قطّعت ${target.type.titleAr}! نزلت $cuts قطع لحم في مربع الاستلام")
            persistNow()
        }
    }

    // ---- Ads & City Switch ----

    fun startAdBreak(type: AdRewardType) {
        val current = _uiState.value
        if (!current.isOnline) {
            _uiState.update { it.copy(pendingAdOffer = null) }
            return
        }
        if (current.adBreak != null) return
        if (type == AdRewardType.FREE_SHEEP && current.currentPenCount >= current.penCapacity) {
            showBanner("المزرعة اتملت! وسّع مربع الأول")
            _uiState.update { it.copy(pendingAdOffer = null) }
            return
        }
        adTickAccumulator = 0f
        val isBundle = type == AdRewardType.COINS_BUNDLE_3_ADS
        _uiState.update {
            it.copy(
                pendingAdOffer = null,
                adBreak = AdBreakState(
                    rewardType = type,
                    secondsRemaining = 30,
                    totalSeconds = 30,
                    stepIndex = if (isBundle) (current.coinAdProgress + 1).coerceIn(1, 3) else 0,
                    stepTotal = if (isBundle) 3 else 0
                )
            )
        }
    }

    fun confirmAdOffer() {
        val offer = _uiState.value.pendingAdOffer ?: return
        startAdBreak(offer)
    }

    fun dismissAdOffer() = _uiState.update { it.copy(pendingAdOffer = null) }
    fun cancelAdBreak() = _uiState.update { it.copy(adBreak = null) }

    private fun grantAdReward(state: GameUiState, type: AdRewardType): GameUiState {
        return when (type) {
            AdRewardType.DOUBLE_COINS -> {
                showBanner("مبروك! القروش بقت مضاعفة ×2 لمدة 5 دقايق!")
                state.copy(adBreak = null, doubleCoinsRemainingSec = state.doubleCoinsRemainingSec + 5 * 60)
            }
            AdRewardType.FREE_FEED -> {
                showBanner("كسبت علف مجاني لمدة 10 دقايق!")
                state.copy(adBreak = null, feedRemainingSec = state.feedRemainingSec + 10 * 60)
            }
            AdRewardType.FREE_SHEEP -> {
                grantFreeSheepAsync(state.activeCity)
                state.copy(adBreak = null)
            }
            AdRewardType.FREE_WORKER -> {
                val nextCount = state.workerCount + 1
                showBanner("وظّفت عامل مجاني رقم $nextCount!")
                val updated = state.copy(adBreak = null, workerCount = nextCount)
                viewModelScope.launch { repository.saveSnapshot(updated) }
                updated
            }
            AdRewardType.FREE_PEN_UPGRADE -> {
                val nextLevel = state.penLevel + 1
                val updated = state.copy(adBreak = null, penLevel = nextLevel)
                showBanner("وسّعنا المزرعة للمستوى $nextLevel!")
                viewModelScope.launch { repository.saveSnapshot(updated) }
                updated
            }
            AdRewardType.COINS_BUNDLE_3_ADS -> {
                val nextProgress = state.coinAdProgress + 1
                if (nextProgress >= 3) {
                    val reward = 20_000L
                    val newCoins = state.coins + reward
                    val newPeak = maxOf(state.peakCoins, newCoins)
                    val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)
                    spawnPopup("+${GameFormat.coins(reward)}!", 0.50f, 0.34f)
                    val updated = state.copy(
                        adBreak = null,
                        coinAdProgress = 0,
                        coins = newCoins,
                        peakCoins = newPeak,
                        totalCoinsEarned = state.totalCoinsEarned + reward,
                        newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
                    )
                    viewModelScope.launch { repository.saveSnapshot(updated) }
                    updated
                } else {
                    showBanner("باقي ليك ${3 - nextProgress} إعلان عشان تاخد 20K قروش")
                    val updated = state.copy(adBreak = null, coinAdProgress = nextProgress)
                    viewModelScope.launch { repository.saveSnapshot(updated) }
                    updated
                }
            }
            AdRewardType.COINS_10K -> {
                val reward = 10_000L
                val newCoins = state.coins + reward
                val newPeak = maxOf(state.peakCoins, newCoins)
                val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)
                spawnPopup("+${GameFormat.coins(reward)}!", 0.50f, 0.34f)
                showBanner("مبروك! ربحت 10,000 قروش من الإعلان!")
                val updated = state.copy(
                    adBreak = null,
                    coins = newCoins,
                    peakCoins = newPeak,
                    totalCoinsEarned = state.totalCoinsEarned + reward,
                    newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
                )
                viewModelScope.launch { repository.saveSnapshot(updated) }
                updated
            }
        }
    }

    private fun grantFreeSheepAsync(city: CityId) {
        val current = _uiState.value
        if (current.currentPenCount >= current.penCapacity) return
        val (nx, ny) = pickNiceSpot(current.animals.filter { it.cityId == city })
        val freeSheep = PenAnimal(
            id = 0L,
            type = AnimalType.SHEEP,
            cityId = city,
            normX = nx,
            normY = ny,
            facingRight = Random.nextBoolean(),
            coinProgressSec = 0f,
            hasReadyCoin = false,
            isSick = false
        )
        viewModelScope.launch {
            val insertedId = repository.insertAnimal(freeSheep)
            _uiState.update { it.copy(animals = it.animals + freeSheep.copy(id = insertedId)) }
            spawnPopup("+غنماية مجانية!", nx, (ny - 0.12f).coerceAtLeast(0.12f))
            persistNow()
        }
    }

    fun switchCity(city: CityId) {
        val current = _uiState.value
        if (!current.isCityUnlocked(city)) {
            showBanner("${city.nameAr} بتفتح لما قروشك توصل ${GameFormat.coins(city.unlockCoins)}")
            return
        }
        val hasAnimalsThere = current.animals.any { it.cityId == city }
        if (!hasAnimalsThere) {
            val giftType = city.specialtyAnimal ?: AnimalType.SHEEP
            val starter = PenAnimal(
                id = 0L,
                type = giftType,
                cityId = city,
                normX = 0.50f,
                normY = 0.18f,
                facingRight = true,
                coinProgressSec = 2.0f,
                hasReadyCoin = false,
                isSick = false
            )
            viewModelScope.launch {
                val id = repository.insertAnimal(starter)
                _uiState.update {
                    it.copy(
                        activeCity = city,
                        leadingAnimalId = null,
                        animals = it.animals + starter.copy(id = id),
                        showCitiesSheet = false
                    )
                }
                showBanner("أهلاً بيك في ${city.nameAr}! هدية ليك ${giftType.titleAr}")
                persistNow()
            }
        } else {
            _uiState.update { it.copy(activeCity = city, showCitiesSheet = false) }
            persistNow()
        }
    }

    fun exportShipment() {
        val current = _uiState.value
        if (current.activeCity != CityId.PORT_SUDAN && !current.isCityUnlocked(CityId.PORT_SUDAN)) {
            showBanner("التصدير بيفتح في بورتسودان لما توصل 1M")
            return
        }
        val cost = 25_000L
        if (current.coins < cost) {
            if (!tryOfferGemPurchase("شحنة تصدير بورتسودان", cost, GemAction.ExportShipment)) {
                showBanner("الشحنة البحرية بتحتاج ${GameFormat.coins(cost)} قروش")
            }
            return
        }
        val usdEarned = 150L + current.totalAnimalCount * 20L
        _uiState.update {
            awardXp(
                it.copy(
                    coins = it.coins - cost,
                    usdExport = it.usdExport + usdEarned,
                    exportShipments = it.exportShipments + 1,
                    showExportDialog = false
                ),
                85
            )
        }
        showBanner("الباخرة أبحرت! صدّرت مواشي وكسبت +$usdEarned$")
        persistNow()
    }

    // ---- Modal / Sheet Toggles ----

    fun setShowCitiesSheet(show: Boolean) = _uiState.update { it.copy(showCitiesSheet = show) }
    fun setShowExportDialog(show: Boolean) = _uiState.update { it.copy(showExportDialog = show) }
    fun setShowLivestockMarket(show: Boolean) = _uiState.update { it.copy(showLivestockMarket = show) }
    fun setShowButcherShop(show: Boolean) = _uiState.update { it.copy(showButcherShop = show) }
    fun setShowGemWallet(show: Boolean) = _uiState.update { it.copy(showGemWallet = show) }
    fun setShowShopSheet(show: Boolean, tab: ShopTab = _uiState.value.activeShopTab) =
        _uiState.update { it.copy(showShopSheet = show, activeShopTab = tab) }
    fun setShopTab(tab: ShopTab) = _uiState.update { it.copy(activeShopTab = tab) }
    fun setShowQuestsDialog(show: Boolean) = _uiState.update { it.copy(showQuestsDialog = show) }
    fun setShowSettingsDialog(show: Boolean) = _uiState.update { it.copy(showSettingsDialog = show, isPaused = show) }
    fun dismissOfflineReport() = _uiState.update { it.copy(offlineReport = null) }

    fun dismissNewCityCelebration() {
        val unlocked = _uiState.value.newlyUnlockedCity
        _uiState.update { it.copy(newlyUnlockedCity = null) }
        if (unlocked != null) _uiState.update { it.copy(showCitiesSheet = true) }
    }

    fun persistNow() {
        val snapshot = _uiState.value
        if (!snapshot.isLoaded) return
        viewModelScope.launch { repository.saveSnapshot(snapshot) }
    }

    private fun checkNewCityUnlock(oldPeak: Long, newPeak: Long): CityId? =
        CityId.entries.firstOrNull { city ->
            city.unlockCoins > 0L && oldPeak < city.unlockCoins && newPeak >= city.unlockCoins
        }

    private fun pickNiceSpot(existing: List<PenAnimal>): Pair<Float, Float> {
        repeat(24) {
            val x = 0.34f + Random.nextFloat() * 0.36f
            val y = 0.12f + Random.nextFloat() * 0.15f
            val tooClose = existing.any { abs(it.normX - x) < 0.08f && abs(it.normY - y) < 0.05f }
            if (!tooClose) return x to y
        }
        return (0.36f + Random.nextFloat() * 0.32f) to (0.14f + Random.nextFloat() * 0.12f)
    }

    private fun spawnPopup(
        text: String,
        normX: Float,
        normY: Float,
        isUsd: Boolean = false,
        isAlert: Boolean = false
    ) {
        val id = popupIdSeq++
        val popup = FloatingPopup(id, text, normX, normY, isUsd, isAlert)
        _uiState.update { it.copy(floatingPopups = it.floatingPopups + popup) }
        viewModelScope.launch {
            delay(900L)
            _uiState.update { it.copy(floatingPopups = it.floatingPopups.filterNot { p -> p.id == id }) }
        }
    }

    private fun showBanner(message: String) {
        bannerClearJob?.cancel()
        _uiState.update { it.copy(bannerMessage = message) }
        bannerClearJob = viewModelScope.launch {
            delay(1_900L)
            _uiState.update { if (it.bannerMessage == message) it.copy(bannerMessage = null) else it }
        }
    }

    override fun onCleared() {
        soundManager.release()
        super.onCleared()
    }
}
