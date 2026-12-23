package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class AnimalType(
    val key: String,
    val titleAr: String,
    val buyLabelAr: String,
    val cost: Long,
    val coinValue: Long,
    val exportUsdValue: Int,
    @DrawableRes val imageRes: Int,
    val scaleFactor: Float
) {
    SHEEP(
        key = "sheep",
        titleAr = "غنماية",
        buyLabelAr = "اشتري غنماية",
        cost = 5_000L,
        coinValue = 100L,
        exportUsdValue = 2,
        imageRes = R.drawable.img_sheep,
        scaleFactor = 1.05f
    ),
    GOAT(
        key = "goat",
        titleAr = "ماعز",
        buyLabelAr = "اشتري ماعز",
        cost = 12_000L,
        coinValue = 200L,
        exportUsdValue = 4,
        imageRes = R.drawable.img_goat,
        scaleFactor = 1.02f
    ),
    COW(
        key = "cow",
        titleAr = "بقرة",
        buyLabelAr = "اشتري بقرة",
        cost = 35_000L,
        coinValue = 500L,
        exportUsdValue = 12,
        imageRes = R.drawable.img_cow,
        scaleFactor = 1.26f
    ),
    CAMEL(
        key = "camel",
        titleAr = "جمل",
        buyLabelAr = "اشتري جمل",
        cost = 80_000L,
        coinValue = 1_000L,
        exportUsdValue = 30,
        imageRes = R.drawable.img_camel,
        scaleFactor = 1.34f
    );

    val unlockCity: CityId
        get() = when (this) {
            SHEEP -> CityId.OMDURMAN
            GOAT -> CityId.KHARTOUM
            COW -> CityId.KOSTI
            CAMEL -> CityId.EL_OBEID
        }

    companion object {
        fun fromKey(key: String): AnimalType =
            entries.firstOrNull { it.key == key } ?: SHEEP
    }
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
        taglineAr = "سوق الغنم الأصلي — غنم بس",
        unlockCoins = 0L
    ),
    KHARTOUM(
        key = "khartoum",
        nameAr = "الخرطوم",
        taglineAr = "المقرن والسوق — فيها ماعز",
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
        rewardDescAr = "المواشي بتجيب قروش ضعف السرعة لمدة 10 دقايق!"
    ),
    FREE_SHEEP(
        titleAr = "غنماية مجانية",
        rewardDescAr = "هتجيك غنماية جديدة تنزل طوالي في الزريبة!"
    ),
    FREE_WORKER(
        titleAr = "عامل مجاني",
        rewardDescAr = "بيوظف ليك عامل تلقائي يجمع القروش حتى وانت قافل!"
    ),
    FREE_PEN_UPGRADE(
        titleAr = "توسيع الزريبة مجاناً",
        rewardDescAr = "بيطور الزريبة مستوى جديد (+4 أماكن زيادة) مجاناً!"
    ),
    COINS_BUNDLE_3_ADS(
        titleAr = "20,000 قروش (3 إعلانات)",
        rewardDescAr = "كمّل 3 إعلانات وخد 20,000 قروش فورية!"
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
    val isSick: Boolean
)

data class FloatingPopup(
    val id: Long,
    val text: String,
    val normX: Float,
    val normY: Float,
    val isUsd: Boolean = false,
    val isAlert: Boolean = false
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

data class GameUiState(
    val isLoaded: Boolean = false,
    val isOnline: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val coins: Long = 5_500L,
    val peakCoins: Long = 5_500L,
    val usdExport: Long = 0L,
    val totalCoinsEarned: Long = 5_500L,
    val exportShipments: Int = 0,
    val activeCity: CityId = CityId.OMDURMAN,
    val penLevel: Int = 1,
    val workerCount: Int = 0,
    val feedRemainingSec: Int = 0,
    val doubleCoinsRemainingSec: Int = 0,
    val coinAdProgress: Int = 0,
    val animals: List<PenAnimal> = emptyList(),
    val floatingPopups: List<FloatingPopup> = emptyList(),
    val bannerMessage: String? = null,
    val adBreak: AdBreakState? = null,
    val pendingAdOffer: AdRewardType? = null,
    val offlineReport: OfflineReport? = null,
    val showCitiesSheet: Boolean = false,
    val showExportDialog: Boolean = false,
    val newlyUnlockedCity: CityId? = null
) {
    val penCapacity: Int
        get() = 4 + (penLevel - 1) * 4

    val currentPenCount: Int
        get() = animals.count { it.cityId == activeCity }

    val totalAnimalCount: Int
        get() = animals.size

    val sickCountInCity: Int
        get() = animals.count { it.cityId == activeCity && it.isSick }

    val totalSickCount: Int
        get() = animals.count { it.isSick }

    val readyCoinsCount: Int
        get() = animals.count { it.cityId == activeCity && it.hasReadyCoin && !it.isSick }

    val isFeedActive: Boolean
        get() = feedRemainingSec > 0

    val isDoubleCoinsActive: Boolean
        get() = doubleCoinsRemainingSec > 0

    val coinIntervalSec: Float
        get() = if (isFeedActive) 2.5f else 5.0f

    val penUpgradeCost: Long
        get() = 20_000L + (penLevel - 1) * 15_000L

    val workerHireCost: Long
        get() = 10_000L + workerCount * 10_000L

    val feedCost: Long
        get() = 2_000L

    val vetCost: Long
        get() = 1_000L

    fun isCityUnlocked(city: CityId): Boolean =
        peakCoins >= city.unlockCoins || city == CityId.OMDURMAN

    fun coinMultiplier(): Long = if (isDoubleCoinsActive) 2L else 1L

    fun valueForAnimal(type: AnimalType): Long = type.coinValue * coinMultiplier()
}

object GameFormat {
    fun coins(value: Long): String {
        val text = value.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in text.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) sb.append(',')
            sb.append(text[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun timer(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return "%02d:%02d".format(m, s)
    }
}
