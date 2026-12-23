package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdBreakState
import com.example.data.AdRewardType
import com.example.data.AnimalType
import com.example.data.CityId
import com.example.data.FloatingPopup
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.OfflineReport
import com.example.data.PenAnimal
import com.example.data.SouqDatabase
import com.example.data.SouqRepository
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

    private var tickAccumulator = 0f
    private var autoSaveAccumulator = 0f
    private var workerCollectAccumulator = 0f
    private var sicknessAccumulator = 0f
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
                    isSick = entity.isSick
                )
            }

            val now = System.currentTimeMillis()
            val elapsedSec = ((now - saved.lastSavedMs) / 1000L).coerceIn(0L, 28_800L) // cap 8h

            var newFeedSec = (saved.feedRemainingSec - elapsedSec.toInt()).coerceAtLeast(0)
            var newDoubleSec = (saved.doubleCoinsRemainingSec - elapsedSec.toInt()).coerceAtLeast(0)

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
                activeCity = CityId.fromKey(saved.activeCityKey),
                penLevel = saved.penLevel,
                workerCount = saved.workerCount,
                feedRemainingSec = newFeedSec,
                doubleCoinsRemainingSec = newDoubleSec,
                coinAdProgress = saved.coinAdProgress.coerceIn(0, 2),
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
        if (!current.isLoaded) return

        // Handle boost countdown every 1 second
        tickAccumulator += dt
        var decSecond = false
        if (tickAccumulator >= 1f) {
            tickAccumulator -= 1f
            decSecond = true
        }

        // Advance coin timers for all healthy animals
        val interval = current.coinIntervalSec
        val updatedAnimals = current.animals.map { animal ->
            if (animal.isSick || animal.hasReadyCoin) {
                animal
            } else {
                val nextProgress = animal.coinProgressSec + dt
                if (nextProgress >= interval) {
                    animal.copy(coinProgressSec = interval, hasReadyCoin = true)
                } else {
                    animal.copy(coinProgressSec = nextProgress)
                }
            }
        }

        var updatedState = current.copy(
            animals = updatedAnimals,
            feedRemainingSec = if (decSecond && current.feedRemainingSec > 0) {
                current.feedRemainingSec - 1
            } else current.feedRemainingSec,
            doubleCoinsRemainingSec = if (decSecond && current.doubleCoinsRemainingSec > 0) {
                current.doubleCoinsRemainingSec - 1
            } else current.doubleCoinsRemainingSec
        )

        // Worker auto-collect while app is open
        if (updatedState.workerCount > 0) {
            val collectInterval = (6.0f / updatedState.workerCount.coerceAtLeast(1)).coerceAtLeast(2.0f)
            workerCollectAccumulator += dt
            if (workerCollectAccumulator >= collectInterval) {
                workerCollectAccumulator = 0f
                val readyInAny = updatedState.animals.any { it.hasReadyCoin && !it.isSick }
                if (readyInAny) {
                    updatedState = performCollectAll(updatedState, silentIfZero = true, byWorker = true)
                }
            }
        }

        // Periodic sickness chance (rare & gentle so alerts don't spam)
        if (updatedState.animals.count { !it.isSick } >= 3) {
            sicknessAccumulator += dt
            if (sicknessAccumulator >= 120f) {
                sicknessAccumulator = 0f
                val healthyInCity = updatedState.animals.filter { it.cityId == updatedState.activeCity && !it.isSick }
                val sickInCity = updatedState.animals.count { it.cityId == updatedState.activeCity && it.isSick }
                if (healthyInCity.isNotEmpty() && sickInCity < 1 && Random.nextFloat() < 0.40f) {
                    val target = healthyInCity.random()
                    val sickList = updatedState.animals.map {
                        if (it.id == target.id) it.copy(isSick = true, hasReadyCoin = false) else it
                    }
                    updatedState = updatedState.copy(animals = sickList)
                    spawnPopup(
                        text = "عيان!",
                        normX = target.normX,
                        normY = (target.normY - 0.14f).coerceAtLeast(0.12f),
                        isAlert = true
                    )
                    showBanner("في ${target.type.titleAr} عيان — الدكتور بـ 1,000")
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
                if (nextSec <= 0) {
                    updatedState = grantAdReward(updatedState, activeAd.rewardType)
                } else {
                    updatedState = updatedState.copy(
                        adBreak = activeAd.copy(secondsRemaining = nextSec)
                    )
                }
            }
        } else {
            adTickAccumulator = 0f
        }

        _uiState.value = updatedState

        // Gentle ambient bird chirps & occasional animal vocalization (no music!)
        if (updatedState.isSoundEnabled && updatedState.adBreak == null) {
            birdSoundAccumulator += dt
            if (birdSoundAccumulator >= nextBirdDelaySec) {
                birdSoundAccumulator = 0f
                nextBirdDelaySec = 7f + Random.nextFloat() * 9f
                soundManager.playBird(volume = 0.24f)
            }
            val cityAnimals = updatedState.animals.filter { it.cityId == updatedState.activeCity && !it.isSick }
            if (cityAnimals.isNotEmpty()) {
                animalAmbientAccumulator += dt
                if (animalAmbientAccumulator >= nextAnimalDelaySec) {
                    animalAmbientAccumulator = 0f
                    nextAnimalDelaySec = 13f + Random.nextFloat() * 11f
                    soundManager.playAnimal(cityAnimals.random().type, volume = 0.30f)
                }
            }
        }

        // Auto-save every 4 seconds
        autoSaveAccumulator += dt
        if (autoSaveAccumulator >= 4f) {
            autoSaveAccumulator = 0f
            persistNow()
        }
    }

    fun toggleSound() {
        val enabled = soundManager.toggleEnabled()
        _uiState.update { it.copy(isSoundEnabled = enabled) }
        if (enabled) {
            soundManager.playBird(volume = 0.35f)
        }
    }

    fun onPauseAudio() {
        soundManager.pause()
    }

    fun onResumeAudio() {
        soundManager.resume()
    }

    fun collectCoin(animalId: Long) {
        val current = _uiState.value
        val target = current.animals.firstOrNull { it.id == animalId } ?: return

        if (target.isSick) {
            soundManager.playAnimal(target.type, volume = 0.45f)
            showBanner("الـ${target.type.titleAr} ده عيان! دوس الدكتور البيطري لعلاجو بـ 1,000")
            return
        }

        if (!target.hasReadyCoin) {
            soundManager.playAnimal(target.type, volume = 0.55f)
            return
        }

        soundManager.playAnimal(target.type, volume = 0.65f)

        val gain = current.valueForAnimal(target.type)
        val usdGain = if (current.isCityUnlocked(CityId.PORT_SUDAN) || current.activeCity == CityId.PORT_SUDAN) {
            target.type.exportUsdValue.toLong()
        } else 0L

        val newCoins = current.coins + gain
        val newPeak = maxOf(current.peakCoins, newCoins)
        val newTotal = current.totalCoinsEarned + gain
        val newUsd = current.usdExport + usdGain

        val updatedAnimals = current.animals.map {
            if (it.id == animalId) it.copy(hasReadyCoin = false, coinProgressSec = 0f) else it
        }

        val unlocked = checkNewCityUnlock(current.peakCoins, newPeak)

        _uiState.update {
            it.copy(
                coins = newCoins,
                peakCoins = newPeak,
                totalCoinsEarned = newTotal,
                usdExport = newUsd,
                animals = updatedAnimals,
                newlyUnlockedCity = unlocked ?: it.newlyUnlockedCity
            )
        }

        val label = if (usdGain > 0L) "+${GameFormat.coins(gain)}  +$usdGain$" else "+${GameFormat.coins(gain)}"
        spawnPopup(label, target.normX, (target.normY - 0.14f).coerceAtLeast(0.10f), isUsd = usdGain > 0L)
        persistNow()
    }

    fun collectAllCoins() {
        val current = _uiState.value
        val next = performCollectAll(current, silentIfZero = false, byWorker = false)
        _uiState.value = next
        persistNow()
    }

    private fun performCollectAll(
        state: GameUiState,
        silentIfZero: Boolean,
        byWorker: Boolean
    ): GameUiState {
        var totalGain = 0L
        var totalUsd = 0L
        var collectedCount = 0

        val allowUsd = state.isCityUnlocked(CityId.PORT_SUDAN) || state.activeCity == CityId.PORT_SUDAN
        val updated = state.animals.map { animal ->
            val canCollect = animal.hasReadyCoin && !animal.isSick &&
                (byWorker || animal.cityId == state.activeCity)
            if (canCollect) {
                collectedCount++
                totalGain += state.valueForAnimal(animal.type)
                if (allowUsd) totalUsd += animal.type.exportUsdValue.toLong()
                animal.copy(hasReadyCoin = false, coinProgressSec = 0f)
            } else animal
        }

        if (collectedCount == 0) {
            if (!silentIfZero) showBanner("ما في قروش جاهزة هسي — اصبر شوية!")
            return state
        }

        val newCoins = state.coins + totalGain
        val newPeak = maxOf(state.peakCoins, newCoins)
        val unlocked = checkNewCityUnlock(state.peakCoins, newPeak)

        spawnPopup(
            text = if (byWorker) "العامل +${GameFormat.coins(totalGain)}" else "+${GameFormat.coins(totalGain)}",
            normX = 0.50f,
            normY = 0.34f,
            isUsd = totalUsd > 0L
        )

        return state.copy(
            coins = newCoins,
            peakCoins = newPeak,
            totalCoinsEarned = state.totalCoinsEarned + totalGain,
            usdExport = state.usdExport + totalUsd,
            animals = updated,
            newlyUnlockedCity = unlocked ?: state.newlyUnlockedCity
        )
    }

    fun buyAnimal(type: AnimalType) {
        val current = _uiState.value
        val targetCity = if (current.activeCity == CityId.PORT_SUDAN) CityId.PORT_SUDAN else current.activeCity

        if (current.currentPenCount >= current.penCapacity) {
            showBanner("الزريبة اتملت! طور الزريبة عشان تشيل مواشي أكتر")
            return
        }

        if (current.coins < type.cost) {
            if (type == AnimalType.SHEEP && current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_SHEEP) }
            } else {
                showBanner("محتاج ${GameFormat.coins(type.cost)} لـ${type.titleAr}")
            }
            return
        }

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
            isSick = false
        )

        viewModelScope.launch {
            val insertedId = repository.insertAnimal(newAnimal)
            val added = newAnimal.copy(id = insertedId)
            _uiState.update { state ->
                state.copy(
                    coins = state.coins - type.cost,
                    animals = state.animals + added
                )
            }
            spawnPopup("+${type.titleAr}", nx, (ny - 0.14f).coerceAtLeast(0.12f))
            soundManager.playAnimal(type, volume = 0.72f)
            persistNow()
        }
    }

    fun buyFeed() {
        val current = _uiState.value
        if (current.coins < current.feedCost) {
            showBanner("قروشك ما كفاية! العلف بـ ${GameFormat.coins(current.feedCost)}")
            return
        }
        val addedSeconds = 10 * 60 // 10 minutes
        _uiState.update {
            it.copy(
                coins = it.coins - it.feedCost,
                feedRemainingSec = it.feedRemainingSec + addedSeconds
            )
        }
        showBanner("العلف شغال ×2 سرعة لمدة 10 دقايق")
        persistNow()
    }

    fun hireWorker() {
        val current = _uiState.value
        val cost = current.workerHireCost
        if (current.coins < cost) {
            if (current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_WORKER) }
            } else {
                showBanner("محتاج ${GameFormat.coins(cost)} عشان توظف عامل")
            }
            return
        }
        _uiState.update {
            it.copy(
                coins = it.coins - cost,
                workerCount = it.workerCount + 1
            )
        }
        persistNow()
    }

    fun upgradePen() {
        val current = _uiState.value
        val cost = current.penUpgradeCost
        if (current.coins < cost) {
            if (current.isOnline) {
                _uiState.update { it.copy(pendingAdOffer = AdRewardType.FREE_PEN_UPGRADE) }
            } else {
                showBanner("محتاج ${GameFormat.coins(cost)} لتطوير الزريبة")
            }
            return
        }
        _uiState.update {
            it.copy(
                coins = it.coins - cost,
                penLevel = it.penLevel + 1
            )
        }
        persistNow()
    }

    fun callVet() {
        val current = _uiState.value
        val sickAnimal = current.animals.firstOrNull { it.cityId == current.activeCity && it.isSick }
            ?: current.animals.firstOrNull { it.isSick }

        if (sickAnimal == null) return

        if (current.coins < current.vetCost) {
            showBanner("محتاج ${GameFormat.coins(current.vetCost)} للدكتور")
            return
        }

        _uiState.update { state ->
            state.copy(
                coins = state.coins - state.vetCost,
                animals = state.animals.map {
                    if (it.id == sickAnimal.id) it.copy(isSick = false, coinProgressSec = 0f) else it
                }
            )
        }
        spawnPopup("طاب!", sickAnimal.normX, (sickAnimal.normY - 0.14f).coerceAtLeast(0.12f))
        persistNow()
    }

    fun startAdBreak(type: AdRewardType) {
        val current = _uiState.value
        if (!current.isOnline) {
            _uiState.update { it.copy(pendingAdOffer = null) }
            return
        }
        if (current.adBreak != null) return
        if (type == AdRewardType.FREE_SHEEP && current.currentPenCount >= current.penCapacity) {
            showBanner("الزريبة اتملت! طور الزريبة الأول")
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

    fun dismissAdOffer() {
        _uiState.update { it.copy(pendingAdOffer = null) }
    }

    fun cancelAdBreak() {
        _uiState.update { it.copy(adBreak = null) }
    }

    private fun grantAdReward(state: GameUiState, type: AdRewardType): GameUiState {
        return when (type) {
            AdRewardType.DOUBLE_COINS -> {
                showBanner("مبروك! القروش بقت مضاعفة ×2 لمدة 5 دقايق!")
                state.copy(
                    adBreak = null,
                    doubleCoinsRemainingSec = state.doubleCoinsRemainingSec + 5 * 60
                )
            }
            AdRewardType.FREE_FEED -> {
                showBanner("ألف مبروك! كسبت علف مجاني لمدة 10 دقايق!")
                state.copy(
                    adBreak = null,
                    feedRemainingSec = state.feedRemainingSec + 10 * 60
                )
            }
            AdRewardType.FREE_SHEEP -> {
                grantFreeSheepAsync(state.activeCity)
                state.copy(adBreak = null)
            }
            AdRewardType.FREE_WORKER -> {
                val nextCount = state.workerCount + 1
                showBanner("مبروك! وظفت عامل مجاني رقم $nextCount — بيجمع القروش حتى وانت قافل!")
                val updated = state.copy(
                    adBreak = null,
                    workerCount = nextCount
                )
                viewModelScope.launch { repository.saveSnapshot(updated) }
                updated
            }
            AdRewardType.FREE_PEN_UPGRADE -> {
                val nextLevel = state.penLevel + 1
                val updated = state.copy(
                    adBreak = null,
                    penLevel = nextLevel
                )
                showBanner("مبروك! وسعنا الزريبة للمستوى $nextLevel — السعة بقت ${updated.penCapacity}!")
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
                    spawnPopup("+20,000!", 0.50f, 0.34f)
                    showBanner("مبروك! كمّلت 3 إعلانات وكسبت 20,000 قروش!")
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
                    showBanner("ممتاز! باقي ليك ${3 - nextProgress} إعلان عشان تاخد 20,000 قروش")
                    val updated = state.copy(
                        adBreak = null,
                        coinAdProgress = nextProgress
                    )
                    viewModelScope.launch { repository.saveSnapshot(updated) }
                    updated
                }
            }
        }
    }

    private fun grantFreeSheepAsync(city: CityId) {
        val current = _uiState.value
        if (current.currentPenCount >= current.penCapacity) {
            showBanner("الزريبة اتملت! طور الزريبة عشان نضيف ليك الغنماية")
            return
        }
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
            val added = freeSheep.copy(id = insertedId)
            _uiState.update { it.copy(animals = it.animals + added) }
            spawnPopup("+غنماية مجانية!", nx, (ny - 0.14f).coerceAtLeast(0.12f))
            showBanner("ألف مبروك! غنماية مجانية نزلت الزريبة هسي!")
            persistNow()
        }
    }

    fun switchCity(city: CityId) {
        val current = _uiState.value
        if (!current.isCityUnlocked(city)) {
            showBanner("${city.nameAr} بتفتح لما قروشك توصل ${GameFormat.coins(city.unlockCoins)}")
            return
        }

        // If entering a newly unlocked city that has no animals yet, gift 1 starter animal of its type!
        val hasAnimalsThere = current.animals.any { it.cityId == city }
        if (!hasAnimalsThere) {
            val giftType = city.specialtyAnimal ?: AnimalType.SHEEP
            val starter = PenAnimal(
                id = 0L,
                type = giftType,
                cityId = city,
                normX = 0.50f,
                normY = 0.58f,
                facingRight = true,
                coinProgressSec = 2.0f,
                hasReadyCoin = true,
                isSick = false
            )
            viewModelScope.launch {
                val id = repository.insertAnimal(starter)
                _uiState.update {
                    it.copy(
                        activeCity = city,
                        animals = it.animals + starter.copy(id = id),
                        showCitiesSheet = false
                    )
                }
                showBanner("أهلاً بيك في ${city.nameAr}! هدية ليك ${giftType.titleAr} في الزريبة الجديدة")
                persistNow()
            }
        } else {
            _uiState.update {
                it.copy(activeCity = city, showCitiesSheet = false)
            }
            persistNow()
        }
    }

    fun exportShipment() {
        val current = _uiState.value
        if (current.activeCity != CityId.PORT_SUDAN && !current.isCityUnlocked(CityId.PORT_SUDAN)) {
            showBanner("التصدير بيفتح في بورتسودان لما توصل 1,000,000")
            return
        }
        val cost = 25_000L
        if (current.coins < cost) {
            showBanner("الشحنة البحرية بتحتاج ${GameFormat.coins(cost)} قروش")
            return
        }
        val usdEarned = 150L + current.totalAnimalCount * 20L
        _uiState.update {
            it.copy(
                coins = it.coins - cost,
                usdExport = it.usdExport + usdEarned,
                exportShipments = it.exportShipments + 1,
                showExportDialog = false
            )
        }
        showBanner("الباخرة أبحرت! صدّرت مواشي وكسبت +$usdEarned$")
        persistNow()
    }

    fun setShowCitiesSheet(show: Boolean) {
        _uiState.update { it.copy(showCitiesSheet = show) }
    }

    fun setShowExportDialog(show: Boolean) {
        _uiState.update { it.copy(showExportDialog = show) }
    }

    fun dismissOfflineReport() {
        _uiState.update { it.copy(offlineReport = null) }
    }

    fun dismissNewCityCelebration() {
        val unlocked = _uiState.value.newlyUnlockedCity
        _uiState.update { it.copy(newlyUnlockedCity = null) }
        if (unlocked != null) {
            _uiState.update { it.copy(showCitiesSheet = true) }
        }
    }

    fun persistNow() {
        val snapshot = _uiState.value
        if (!snapshot.isLoaded) return
        viewModelScope.launch {
            repository.saveSnapshot(snapshot)
        }
    }

    private fun checkNewCityUnlock(oldPeak: Long, newPeak: Long): CityId? {
        return CityId.entries.firstOrNull { city ->
            city.unlockCoins > 0L && oldPeak < city.unlockCoins && newPeak >= city.unlockCoins
        }
    }

    private fun pickNiceSpot(existing: List<PenAnimal>): Pair<Float, Float> {
        repeat(24) {
            val x = Random.nextFloat() * 0.68f + 0.16f
            val y = Random.nextFloat() * 0.44f + 0.36f
            val tooClose = existing.any {
                abs(it.normX - x) < 0.15f && abs(it.normY - y) < 0.11f
            }
            if (!tooClose) return x to y
        }
        return (Random.nextFloat() * 0.68f + 0.16f) to (Random.nextFloat() * 0.44f + 0.36f)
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
            delay(850L)
            _uiState.update { it.copy(floatingPopups = it.floatingPopups.filterNot { p -> p.id == id }) }
        }
    }

    private fun showBanner(message: String) {
        bannerClearJob?.cancel()
        _uiState.update { it.copy(bannerMessage = message) }
        bannerClearJob = viewModelScope.launch {
            delay(1_800L)
            _uiState.update {
                if (it.bannerMessage == message) it.copy(bannerMessage = null) else it
            }
        }
    }

    override fun onCleared() {
        soundManager.release()
        super.onCleared()
    }
}
