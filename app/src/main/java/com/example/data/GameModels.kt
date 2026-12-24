package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class FarmProductType(
    val key: String,
    val titleAr: String,
    val unitAr: String,
    val baseSellPrice: Long
) {
    MILK(
        key = "milk",
        titleAr = "حليب طازج",
        unitAr = "عبوة",
        baseSellPrice = 240L
    ),
    EGG(
        key = "egg",
        titleAr = "بيض مزرعة",
        unitAr = "بيضة",
        baseSellPrice = 110L
    ),
    WOOL(
        key = "wool",
        titleAr = "صوف ناعم",
        unitAr = "حزمة",
        baseSellPrice = 320L
    ),
    FUR(
        key = "fur",
        titleAr = "فراء فاخر",
        unitAr = "قطعة",
        baseSellPrice = 420L
    )
}

enum class AnimalType(
    val key: String,
    val titleAr: String,
    val buyLabelAr: String,
    val cost: Long,
    val coinValue: Long,
    val exportUsdValue: Int,
    @DrawableRes val imageRes: Int,
    val scaleFactor: Float,
    val productType: FarmProductType,
    val productYield: Int = 1,
    val unlockStageLevel: Int = 1
) {
    CHICKEN(
        key = "chicken",
        titleAr = "دجاجة",
        buyLabelAr = "اشتري دجاجة",
        cost = 1_500L,
        coinValue = 60L,
        exportUsdValue = 1,
        imageRes = R.drawable.img_chicken,
        scaleFactor = 0.78f,
        productType = FarmProductType.EGG,
        productYield = 1,
        unlockStageLevel = 1
    ),
    DUCK(
        key = "duck",
        titleAr = "بطة",
        buyLabelAr = "اشتري بطة",
        cost = 2_800L,
        coinValue = 85L,
        exportUsdValue = 1,
        imageRes = R.drawable.img_duck,
        scaleFactor = 0.80f,
        productType = FarmProductType.EGG,
        productYield = 2,
        unlockStageLevel = 2
    ),
    RABBIT(
        key = "rabbit",
        titleAr = "أرنب",
        buyLabelAr = "اشتري أرنب",
        cost = 4_200L,
        coinValue = 120L,
        exportUsdValue = 2,
        imageRes = R.drawable.img_rabbit,
        scaleFactor = 0.82f,
        productType = FarmProductType.FUR,
        productYield = 1,
        unlockStageLevel = 3
    ),
    SHEEP(
        key = "sheep",
        titleAr = "غنماية",
        buyLabelAr = "اشتري غنماية",
        cost = 5_000L,
        coinValue = 100L,
        exportUsdValue = 2,
        imageRes = R.drawable.img_sheep,
        scaleFactor = 1.02f,
        productType = FarmProductType.WOOL,
        productYield = 1,
        unlockStageLevel = 1
    ),
    GOAT(
        key = "goat",
        titleAr = "ماعز",
        buyLabelAr = "اشتري ماعز",
        cost = 12_000L,
        coinValue = 200L,
        exportUsdValue = 4,
        imageRes = R.drawable.img_goat,
        scaleFactor = 1.00f,
        productType = FarmProductType.MILK,
        productYield = 1,
        unlockStageLevel = 2
    ),
    COW(
        key = "cow",
        titleAr = "بقرة",
        buyLabelAr = "اشتري بقرة",
        cost = 35_000L,
        coinValue = 500L,
        exportUsdValue = 12,
        imageRes = R.drawable.img_cow,
        scaleFactor = 1.24f,
        productType = FarmProductType.MILK,
        productYield = 2,
        unlockStageLevel = 1
    ),
    CAMEL(
        key = "camel",
        titleAr = "جمل",
        buyLabelAr = "اشتري جمل",
        cost = 80_000L,
        coinValue = 1_000L,
        exportUsdValue = 30,
        imageRes = R.drawable.img_camel,
        scaleFactor = 1.32f,
        productType = FarmProductType.WOOL,
        productYield = 3,
        unlockStageLevel = 4
    );

    val unlockCity: CityId
        get() = when (this) {
            CHICKEN, DUCK, RABBIT, SHEEP -> CityId.OMDURMAN
            GOAT -> CityId.KHARTOUM
            COW -> CityId.KOSTI
            CAMEL -> CityId.EL_OBEID
        }

    val meatNameAr: String
        get() = when (this) {
            CHICKEN -> "لحم دجاج"
            DUCK -> "لحم بط"
            RABBIT -> "لحم أرنب"
            SHEEP -> "لحم ضأن"
            GOAT -> "لحم ماعز"
            COW -> "لحم بقر"
            CAMEL -> "لحم إبل"
        }

    val isArticulatedRig: Boolean
        get() = this == SHEEP || this == GOAT || this == COW || this == CAMEL

    // Meat sells for exactly double (2x) the profit earned from the source animal
    val meatSellValue: Long
        get() = coinValue * 2L

    // Live resale value at the Livestock Market (70% of purchase cost)
    val sellValue: Long
        get() = (cost * 7L) / 10L

    companion object {
        fun fromKey(key: String): AnimalType =
            entries.firstOrNull { it.key == key } ?: SHEEP
    }
}

enum class FarmStage(
    val level: Int,
    val titleAr: String,
    val subtitleAr: String,
    val requiredLevel: Int,
    val requiredAnimals: Int
) {
    SMALL_FARM(
        level = 1,
        titleAr = "المزرعة الصغيرة",
        subtitleAr = "ابدأ بالأبقار والدجاج والأغنام",
        requiredLevel = 1,
        requiredAnimals = 0
    ),
    SHEEP_GOAT_FARM(
        level = 2,
        titleAr = "مزرعة الأغنام والماعز",
        subtitleAr = "افتح الماعز والبط وزِد الإنتاج",
        requiredLevel = 2,
        requiredAnimals = 4
    ),
    ADVANCED_FARM(
        level = 3,
        titleAr = "المزرعة المتطورة",
        subtitleAr = "أرانب ومخازن أكبر وسرعة أعلى",
        requiredLevel = 4,
        requiredAnimals = 7
    ),
    COMMERCIAL_FARM(
        level = 4,
        titleAr = "المزرعة التجارية",
        subtitleAr = "مصنع ألبان ومركز بيع وعمال",
        requiredLevel = 6,
        requiredAnimals = 10
    ),
    EMPIRE_FARM(
        level = 5,
        titleAr = "الإمبراطورية الزراعية",
        subtitleAr = "إمبراطورية ضخمة وتصدير عالمي",
        requiredLevel = 9,
        requiredAnimals = 14
    );

    companion object {
        fun compute(playerLevel: Int, totalAnimals: Int): FarmStage {
            return entries.lastOrNull {
                playerLevel >= it.requiredLevel && totalAnimals >= it.requiredAnimals
            } ?: SMALL_FARM
        }
    }
}

enum class BuildingId(
    val key: String,
    val titleAr: String,
    val descAr: String,
    val baseCost: Long,
    val costStep: Long,
    val maxLevel: Int = 5,
    val unlockStageLevel: Int = 1
) {
    COW_BARN(
        key = "cow_barn",
        titleAr = "حظيرة الأبقار",
        descAr = "يزيد إنتاج الحليب +20% كل مستوى",
        baseCost = 10_000L,
        costStep = 9_000L,
        maxLevel = 5,
        unlockStageLevel = 1
    ),
    SHEEP_BARN(
        key = "sheep_barn",
        titleAr = "حظيرة الأغنام",
        descAr = "يزيد إنتاج الصوف +20% كل مستوى",
        baseCost = 8_000L,
        costStep = 7_500L,
        maxLevel = 5,
        unlockStageLevel = 1
    ),
    GOAT_BARN(
        key = "goat_barn",
        titleAr = "حظيرة الماعز",
        descAr = "يزيد سعادة وإنتاج الماعز",
        baseCost = 9_000L,
        costStep = 8_000L,
        maxLevel = 5,
        unlockStageLevel = 2
    ),
    CHICKEN_COOP(
        key = "chicken_coop",
        titleAr = "بيت الدجاج",
        descAr = "يسرّع إنتاج البيض للدجاج والبط",
        baseCost = 6_000L,
        costStep = 5_500L,
        maxLevel = 5,
        unlockStageLevel = 1
    ),
    FEED_STORAGE(
        key = "feed_storage",
        titleAr = "مخزن الأعلاف",
        descAr = "يطيل مفعول العلف ويقلل الجوع",
        baseCost = 7_500L,
        costStep = 6_500L,
        maxLevel = 5,
        unlockStageLevel = 1
    ),
    PRODUCT_STORAGE(
        key = "product_storage",
        titleAr = "مخزن المنتجات",
        descAr = "يرفع سعة تخزين المنتجات +25 قطعة",
        baseCost = 8_500L,
        costStep = 7_500L,
        maxLevel = 5,
        unlockStageLevel = 1
    ),
    MILK_STATION(
        key = "milk_station",
        titleAr = "محطة تجميع الحليب",
        descAr = "يرفع سعر الحليب +25% كل مستوى",
        baseCost = 15_000L,
        costStep = 12_000L,
        maxLevel = 5,
        unlockStageLevel = 2
    ),
    SALES_CENTER(
        key = "sales_center",
        titleAr = "مركز بيع المنتجات",
        descAr = "يرفع سعر بيع كل المنتجات +15%",
        baseCost = 18_000L,
        costStep = 15_000L,
        maxLevel = 5,
        unlockStageLevel = 2
    ),
    DAIRY_FACTORY(
        key = "dairy_factory",
        titleAr = "مصنع منتجات الألبان",
        descAr = "يحوّل الحليب لجبن وزبدة ×2 قيمة!",
        baseCost = 35_000L,
        costStep = 28_000L,
        maxLevel = 5,
        unlockStageLevel = 4
    );

    fun upgradeCost(currentLevel: Int): Long = baseCost + currentLevel * costStep

    companion object {
        fun fromKey(key: String): BuildingId? = entries.firstOrNull { it.key == key }
    }
}

enum class QuestId(
    val key: String,
    val titleAr: String,
    val target: Int,
    val rewardCoins: Long,
    val rewardXp: Int,
    val rewardGems: Long = 2L
) {
    COLLECT_MILK("q_milk", "اجمع 10 عبوات حليب", 10, 4_500L, 60, 3L),
    BUY_COWS("q_cows", "اشترِ 3 أبقار", 3, 18_000L, 120, 10L),
    COLLECT_EGGS("q_eggs", "اجمع 15 بيضة", 15, 3_500L, 55, 3L),
    FEED_ANIMALS("q_feed", "أطعم الحيوانات 5 مرات", 5, 3_000L, 50, 2L),
    WATER_ANIMALS("q_water", "اسقِ الحيوانات 5 مرات", 5, 3_000L, 50, 2L),
    UPGRADE_BARN("q_upgrade", "طوّر حظيرة أو مبنى واحد", 1, 7_500L, 85, 5L),
    COLLECT_WOOL("q_wool", "اجمع 8 حزم صوف", 8, 5_000L, 70, 4L),
    SELL_PRODUCTS("q_sell", "بيع 10 منتجات في السوق", 10, 6_000L, 80, 5L);

    companion object {
        fun fromKey(key: String): QuestId? = entries.firstOrNull { it.key == key }
    }
}

enum class ShopTab(val titleAr: String) {
    ANIMALS("الحيوانات"),
    BUILDINGS("المباني"),
    UPGRADES("الترقيات")
}

enum class CityId(
    val key: String,
    val nameAr: String,
    val taglineAr: String,
    val unlockCoins: Long,
    val isExportPort: Boolean = false
) {
    OMDURMAN(
        key = "omdurman",
        nameAr = "أمدرمان",
        taglineAr = "سوق الغنم الأصلي — غنم ودجاج",
        unlockCoins = 0L
    ),
    KHARTOUM(
        key = "khartoum",
        nameAr = "الخرطوم",
        taglineAr = "المقرن والسوق — فيها ماعز وبط",
        unlockCoins = 50_000L
    ),
    KOSTI(
        key = "kosti",
        nameAr = "كوستي",
        taglineAr = "مرعى النيل الأبيض — فيها بقر",
        unlockCoins = 200_000L
    ),
    EL_OBEID(
        key = "el_obeid",
        nameAr = "الأبيض",
        taglineAr = "بوابة كردفان — فيها ابل",
        unlockCoins = 500_000L
    ),
    PORT_SUDAN(
        key = "port_sudan",
        nameAr = "بورتسودان",
        taglineAr = "الميناء — تصدير بالدولار ($)",
        unlockCoins = 1_000_000L,
        isExportPort = true
    );

    val specialtyAnimal: AnimalType?
        get() = when (this) {
            OMDURMAN -> AnimalType.SHEEP
            KHARTOUM -> AnimalType.GOAT
            KOSTI -> AnimalType.COW
            EL_OBEID -> AnimalType.CAMEL
            PORT_SUDAN -> null
        }

    companion object {
        fun fromKey(key: String): CityId =
            entries.firstOrNull { it.key == key } ?: OMDURMAN
    }
}

enum class AdRewardType(
    val titleAr: String,
    val rewardDescAr: String
) {
    DOUBLE_COINS(
        titleAr = "ضاعف القروش ×2",
        rewardDescAr = "القروش بتتضاعف لمدة 5 دقايق كاملة!"
    ),
    FREE_FEED(
        titleAr = "علف مجاني",
        rewardDescAr = "المواشي بتجيب منتجات وقروش ضعف السرعة لمدة 10 دقايق!"
    ),
    FREE_SHEEP(
        titleAr = "غنماية مجانية",
        rewardDescAr = "هتجيك غنماية جديدة تنزل طوالي في المزرعة!"
    ),
    FREE_WORKER(
        titleAr = "عامل مجاني",
        rewardDescAr = "بيوظف ليك عامل تلقائي يجمع المنتجات والقروش حتى وانت قافل!"
    ),
    FREE_PEN_UPGRADE(
        titleAr = "توسيع المزرعة مجاناً",
        rewardDescAr = "بيطور المزرعة مستوى جديد (+4 أماكن زيادة) مجاناً!"
    ),
    COINS_BUNDLE_3_ADS(
        titleAr = "20,000 قروش (3 إعلانات)",
        rewardDescAr = "كمّل 3 إعلانات وخد 20,000 قروش فورية!"
    ),
    COINS_10K(
        titleAr = "اربح 10,000 قروش",
        rewardDescAr = "شاهد إعلان 30 ثانية واربح 10,000 قروش فورية!"
    )
}

data class PenAnimal(
    val id: Long,
    val type: AnimalType,
    val cityId: CityId,
    val normX: Float,
    val normY: Float,
    val facingRight: Boolean,
    val coinProgressSec: Float,
    val hasReadyCoin: Boolean,
    val isSick: Boolean,
    val hunger: Float = 88f,
    val water: Float = 90f,
    val happiness: Float = 86f,
    val productionLevel: Int = 1,
    val isSleeping: Boolean = false
)

data class FloatingPopup(
    val id: Long,
    val text: String,
    val normX: Float,
    val normY: Float,
    val isUsd: Boolean = false,
    val isAlert: Boolean = false
)

data class FlyingCashParticle(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val progress: Float = 0f
)

enum class WheatPlotState(val code: Char) {
    EMPTY('E'),
    GROWING('G'),
    READY('R');

    companion object {
        fun fromCode(ch: Char): WheatPlotState =
            entries.firstOrNull { it.code == ch } ?: EMPTY
    }
}

data class WheatPlot(
    val index: Int,
    val state: WheatPlotState = WheatPlotState.EMPTY,
    val progress: Float = 0f
)

data class OfflineReport(
    val awayMinutes: Int,
    val coinsEarned: Long,
    val workerCount: Int
)

data class AdBreakState(
    val rewardType: AdRewardType,
    val secondsRemaining: Int,
    val totalSeconds: Int = 30,
    val stepIndex: Int = 0,
    val stepTotal: Int = 0
)

sealed class GemAction {
    data class BuyAnimal(val type: AnimalType) : GemAction()
    data object BuyFeed : GemAction()
    data object HireWorker : GemAction()
    data object UpgradePen : GemAction()
    data object CallVet : GemAction()
    data object ExportShipment : GemAction()
}

data class PendingGemPurchase(
    val titleAr: String,
    val totalCost: Long,
    val currentCoins: Long,
    val gemsNeeded: Long,
    val action: GemAction
)

data class GameUiState(
    val isLoaded: Boolean = false,
    val isOnline: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val isPaused: Boolean = false,
    val cameraZoomed: Boolean = false,
    val coins: Long = 8_500L,
    val peakCoins: Long = 8_500L,
    val usdExport: Long = 0L,
    val gems: Long = 10L,
    val totalCoinsEarned: Long = 8_500L,
    val exportShipments: Int = 0,
    val xp: Int = 0,
    val playerLevel: Int = 1,
    val activeCity: CityId = CityId.OMDURMAN,
    val penLevel: Int = 1,
    val workerCount: Int = 0,
    val feedRemainingSec: Int = 0,
    val doubleCoinsRemainingSec: Int = 0,
    val coinAdProgress: Int = 0,
    val speedLevel: Int = 1,
    val qualityLevel: Int = 1,
    val equipmentLevel: Int = 1,
    // Legacy meat system preserved cleanly
    val sheepMeat: Int = 0,
    val goatMeat: Int = 0,
    val cowMeat: Int = 0,
    val camelMeat: Int = 0,
    val carriedSheepMeat: Int = 0,
    val carriedGoatMeat: Int = 0,
    val carriedCowMeat: Int = 0,
    val carriedCamelMeat: Int = 0,
    // Stored Animal Farm Tycoon products waiting at the collection pad
    val storedMilk: Int = 0,
    val storedEggs: Int = 0,
    val storedWool: Int = 0,
    val storedFur: Int = 0,
    // Carried Animal Farm Tycoon products carried by the player
    val carriedMilk: Int = 0,
    val carriedEggs: Int = 0,
    val carriedWool: Int = 0,
    val carriedFur: Int = 0,
    // Persistent paper cash stacks
    val pendingFarmCash: Long = 0L,
    val pendingFarmUsd: Long = 0L,
    val pendingMeatCash: Long = 0L,
    // Big Upgradeable Wheat Field & Corn Field + Dedicated Crop Market storage
    val wheatFieldLevel: Int = 1,
    val wheatPlots: List<WheatPlot> = defaultWheatPlots(4),
    val cornFieldLevel: Int = 1,
    val cornPlots: List<WheatPlot> = defaultCropPlots(MAX_CORN_PLOTS),
    val storedWheat: Int = 0,
    val storedCorn: Int = 0,
    // Buildings, Quests, & Leading
    val buildingLevels: Map<BuildingId, Int> = emptyMap(),
    val questProgress: Map<QuestId, Int> = emptyMap(),
    val claimedQuests: Set<QuestId> = emptySet(),
    val leadingAnimalId: Long? = null,
    val animals: List<PenAnimal> = emptyList(),
    val floatingPopups: List<FloatingPopup> = emptyList(),
    val flyingCash: List<FlyingCashParticle> = emptyList(),
    val bannerMessage: String? = null,
    val adBreak: AdBreakState? = null,
    val pendingAdOffer: AdRewardType? = null,
    val pendingGemPurchase: PendingGemPurchase? = null,
    val offlineReport: OfflineReport? = null,
    // Modals & sheets
    val showCitiesSheet: Boolean = false,
    val showExportDialog: Boolean = false,
    val showLivestockMarket: Boolean = false,
    val showButcherShop: Boolean = false,
    val showGemWallet: Boolean = false,
    val showShopSheet: Boolean = false,
    val activeShopTab: ShopTab = ShopTab.ANIMALS,
    val showQuestsDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showCropMarket: Boolean = false,
    val newlyUnlockedCity: CityId? = null
) {
    val farmStage: FarmStage
        get() = FarmStage.compute(playerLevel, animals.size)

    val xpForNextLevel: Int
        get() = 100 + (playerLevel - 1) * 75

    val xpProgress: Float
        get() = (xp.toFloat() / xpForNextLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    // Farm starts with 4 grass squares (2x2) and adds +1 new square every upgrade
    val farmSquares: Int
        get() = 3 + penLevel

    val penCapacity: Int
        get() = 6 + (penLevel - 1) * 4

    val storageCapacity: Int
        get() = 40 + buildingLevel(BuildingId.PRODUCT_STORAGE) * 25

    val currentPenCount: Int
        get() = animals.count { it.cityId == activeCity }

    val totalAnimalCount: Int
        get() = animals.size

    val sickCountInCity: Int
        get() = animals.count { it.cityId == activeCity && it.isSick }

    val totalSickCount: Int
        get() = animals.count { it.isSick }

    val hungryOrThirstyCount: Int
        get() = animals.count { it.cityId == activeCity && (it.hunger < 45f || it.water < 45f) }

    val readyCoinsCount: Int
        get() = animals.count { it.cityId == activeCity && it.hasReadyCoin && !it.isSick }

    val totalMeatCount: Int
        get() = sheepMeat + goatMeat + cowMeat + camelMeat

    val carriedMeatTotal: Int
        get() = carriedSheepMeat + carriedGoatMeat + carriedCowMeat + carriedCamelMeat

    val totalAllMeatCount: Int
        get() = totalMeatCount + carriedMeatTotal

    val totalStoredProducts: Int
        get() = storedMilk + storedEggs + storedWool + storedFur

    val carriedProductsTotal: Int
        get() = carriedMilk + carriedEggs + carriedWool + carriedFur

    val totalCarriedAll: Int
        get() = carriedMeatTotal + carriedProductsTotal

    val pendingTotalCash: Long
        get() = pendingFarmCash + pendingMeatCash

    val leadingAnimal: PenAnimal?
        get() = leadingAnimalId?.let { id -> animals.firstOrNull { it.id == id } }

    val isFeedActive: Boolean
        get() = feedRemainingSec > 0

    val isDoubleCoinsActive: Boolean
        get() = doubleCoinsRemainingSec > 0

    val coinIntervalSec: Float
        get() {
            val base = if (isFeedActive) 2.6f else 5.2f
            val speedFactor = 1f + (speedLevel - 1) * 0.14f + (equipmentLevel - 1) * 0.08f
            return (base / speedFactor).coerceAtLeast(1.4f)
        }

    val penUpgradeCost: Long
        get() = 20_000L + (penLevel - 1) * 15_000L

    val workerHireCost: Long
        get() = 5_000L

    val feedCost: Long
        get() = 2_000L

    val vetCost: Long
        get() = 1_000L

    val speedUpgradeCost: Long
        get() = 8_000L + (speedLevel - 1) * 7_500L

    val qualityUpgradeCost: Long
        get() = 10_000L + (qualityLevel - 1) * 9_000L

    val equipmentUpgradeCost: Long
        get() = 12_000L + (equipmentLevel - 1) * 10_000L

    // Big Wheat field starts with 4 large plots (2x2) and expands up to 6 huge plots (3x2)!
    val wheatSquareCount: Int
        get() = (3 + wheatFieldLevel).coerceIn(4, MAX_WHEAT_PLOTS)

    val wheatCanUpgrade: Boolean
        get() = wheatSquareCount < MAX_WHEAT_PLOTS

    val wheatUpgradeCost: Long
        get() = 3_500L + (wheatFieldLevel - 1) * 3_000L

    val wheatGrowDurationSec: Float
        get() = (10.5f - (wheatFieldLevel - 1) * 0.7f).coerceAtLeast(4.5f)

    val readyWheatCount: Int
        get() = wheatPlots.take(wheatSquareCount).count { it.state == WheatPlotState.READY }

    val emptyWheatCount: Int
        get() = wheatPlots.take(wheatSquareCount).count { it.state == WheatPlotState.EMPTY }

    val growingWheatCount: Int
        get() = wheatPlots.take(wheatSquareCount).count { it.state == WheatPlotState.GROWING }

    // Big Corn field starts with 4 large plots (2x2) and expands up to 6 huge plots (3x2)!
    val cornSquareCount: Int
        get() = (3 + cornFieldLevel).coerceIn(4, MAX_CORN_PLOTS)

    val cornCanUpgrade: Boolean
        get() = cornSquareCount < MAX_CORN_PLOTS

    val cornUpgradeCost: Long
        get() = 5_000L + (cornFieldLevel - 1) * 4_000L

    val cornGrowDurationSec: Float
        get() = (12.0f - (cornFieldLevel - 1) * 0.8f).coerceAtLeast(5.0f)

    val readyCornCount: Int
        get() = cornPlots.take(cornSquareCount).count { it.state == WheatPlotState.READY }

    val emptyCornCount: Int
        get() = cornPlots.take(cornSquareCount).count { it.state == WheatPlotState.EMPTY }

    val growingCornCount: Int
        get() = cornPlots.take(cornSquareCount).count { it.state == WheatPlotState.GROWING }

    val totalStoredCrops: Int
        get() = storedWheat + storedCorn

    val totalStoredCropsValue: Long
        get() = storedWheat * WHEAT_PRICE_PER_SQUARE + storedCorn * CORN_PRICE_PER_SQUARE

    val claimableQuestsCount: Int
        get() = QuestId.entries.count { q ->
            q !in claimedQuests && (questProgress[q] ?: 0) >= q.target
        }

    val totalBuildingLevels: Int
        get() = buildingLevels.values.sum()

    fun buildingLevel(id: BuildingId): Int = buildingLevels[id] ?: 0

    fun productPrice(type: FarmProductType): Long {
        val qualityMult = 1.0 + (qualityLevel - 1) * 0.20
        val salesMult = 1.0 + buildingLevel(BuildingId.SALES_CENTER) * 0.15
        val dairyMult = when (type) {
            FarmProductType.MILK -> {
                val station = 1.0 + buildingLevel(BuildingId.MILK_STATION) * 0.25
                val factory = if (buildingLevel(BuildingId.DAIRY_FACTORY) > 0) {
                    1.75 + (buildingLevel(BuildingId.DAIRY_FACTORY) - 1) * 0.25
                } else 1.0
                station * factory
            }
            FarmProductType.WOOL -> 1.0 + buildingLevel(BuildingId.SHEEP_BARN) * 0.12
            FarmProductType.EGG -> 1.0 + buildingLevel(BuildingId.CHICKEN_COOP) * 0.12
            FarmProductType.FUR -> 1.0 + (equipmentLevel - 1) * 0.12
        }
        return (type.baseSellPrice * qualityMult * salesMult * dairyMult * coinMultiplier()).toLong()
    }

    fun carriedProductsValue(): Long =
        carriedMilk * productPrice(FarmProductType.MILK) +
            carriedEggs * productPrice(FarmProductType.EGG) +
            carriedWool * productPrice(FarmProductType.WOOL) +
            carriedFur * productPrice(FarmProductType.FUR)

    fun meatCountFor(type: AnimalType): Int = when (type) {
        AnimalType.SHEEP -> sheepMeat
        AnimalType.GOAT -> goatMeat
        AnimalType.COW -> cowMeat
        AnimalType.CAMEL -> camelMeat
        AnimalType.CHICKEN, AnimalType.DUCK, AnimalType.RABBIT -> 0
    }

    fun isCityUnlocked(city: CityId): Boolean =
        peakCoins >= city.unlockCoins || city == CityId.OMDURMAN

    fun coinMultiplier(): Long = if (isDoubleCoinsActive) 2L else 1L

    fun valueForAnimal(type: AnimalType): Long {
        val qualityMult = 1.0 + (qualityLevel - 1) * 0.15
        return (type.coinValue * qualityMult * coinMultiplier()).toLong()
    }

    companion object {
        const val GEMS_PER_ANIMAL_BUY = 10L
        const val GEM_VALUE_USD = 1_000L
        const val MEAT_CUTS_PER_ANIMAL = 10
        const val WHEAT_PRICE_PER_SQUARE = 1_000L
        const val CORN_PRICE_PER_SQUARE = 1_500L
        const val MAX_WHEAT_PLOTS = 6
        const val MAX_CORN_PLOTS = 6

        fun defaultCropPlots(maxCount: Int): List<WheatPlot> =
            List(maxCount) { idx ->
                WheatPlot(index = idx, state = WheatPlotState.EMPTY, progress = 0f)
            }

        fun defaultWheatPlots(count: Int): List<WheatPlot> =
            defaultCropPlots(MAX_WHEAT_PLOTS)

        fun encodeCropPlots(plots: List<WheatPlot>): String =
            plots.joinToString(",") { "${it.state.code}${(it.progress * 100).toInt().coerceIn(0, 100)}" }

        fun encodeWheatPlots(plots: List<WheatPlot>): String =
            encodeCropPlots(plots)

        fun decodeCropPlots(raw: String, maxCount: Int): List<WheatPlot> {
            if (raw.isBlank()) return defaultCropPlots(maxCount)
            val parts = raw.split(",")
            return List(maxCount) { idx ->
                val p = parts.getOrNull(idx)
                if (p.isNullOrEmpty()) {
                    WheatPlot(idx, WheatPlotState.EMPTY, 0f)
                } else {
                    val state = WheatPlotState.fromCode(p[0])
                    val prog = (p.drop(1).toIntOrNull() ?: 0) / 100f
                    WheatPlot(idx, state, prog.coerceIn(0f, 1f))
                }
            }
        }

        fun decodeWheatPlots(raw: String): List<WheatPlot> =
            decodeCropPlots(raw, MAX_WHEAT_PLOTS)

        fun encodeMap(map: Map<String, Int>): String =
            map.entries.joinToString(",") { "${it.key}:${it.value}" }

        fun decodeMap(raw: String): Map<String, Int> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { part ->
                val idx = part.indexOf(':')
                if (idx <= 0) null
                else {
                    val k = part.substring(0, idx)
                    val v = part.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
                    k to v
                }
            }.toMap()
        }
    }
}

object GameFormat {
    /**
     * Compact K / M / B formatter without thousand-separator commas or dots.
     */
    fun coins(value: Long): String {
        val absVal = kotlin.math.abs(value)
        val sign = if (value < 0L) "-" else ""
        return when {
            absVal >= 1_000_000_000L -> sign + formatUnit(absVal, 1_000_000_000L, "B")
            absVal >= 1_000_000L -> sign + formatUnit(absVal, 1_000_000L, "M")
            absVal >= 1_000L -> sign + formatUnit(absVal, 1_000L, "K")
            else -> "$sign$absVal"
        }
    }

    private fun formatUnit(absVal: Long, unit: Long, suffix: String): String {
        val whole = absVal / unit
        val rem = ((absVal % unit) * 10L) / unit
        return if (rem == 0L || whole >= 100L) {
            "$whole$suffix"
        } else {
            "$whole.${rem}$suffix"
        }
    }

    fun timer(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return "%02d:%02d".format(m, s)
    }
}
