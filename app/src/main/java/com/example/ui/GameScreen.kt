package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdRewardType
import com.example.ui.components.AdBreakDialog
import com.example.ui.components.AdOfferDialog
import com.example.ui.components.AnimalFarmShopSheet
import com.example.ui.components.ButcherShopDialog
import com.example.ui.components.CitiesBottomSheet
import com.example.ui.components.CropMarketDialog
import com.example.ui.components.GemPurchaseDialog
import com.example.ui.components.GemWalletDialog
import com.example.ui.components.LivestockMarketDialog
import com.example.ui.components.NewCityUnlockedDialog
import com.example.ui.components.OfflineEarningsDialog
import com.example.ui.components.PortSudanExportDialog
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.QuestsDialog
import com.example.ui.components.SettingsPauseDialog
import com.example.ui.components.TopHudBar
import com.example.ui.components.ZerebaPenScene
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.PalmGreenDark

@Composable
fun GameScreen(
    viewModel: GameViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    viewModel.persistNow()
                    viewModel.onPauseAudio()
                }
                Lifecycle.Event.ON_RESUME -> viewModel.onResumeAudio()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (!state.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PalmGreenDark),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = CoinGoldBright)
                Text("بنجهز المزرعة...", color = Color.White)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PalmGreenDark)
    ) {
        TopHudBar(
            state = state,
            onGemsClick = { viewModel.setShowGemWallet(true) },
            onQuestsClick = { viewModel.setShowQuestsDialog(true) },
            onSettingsClick = { viewModel.setShowSettingsDialog(true) },
            onExportClick = { viewModel.setShowExportDialog(true) },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.statusBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                    )
                )
        )

        ZerebaPenScene(
            state = state,
            onCollectCoin = viewModel::collectCoin,
            onCollectAll = viewModel::collectAllCoins,
            onCollectFarmCash = viewModel::collectFarmCashPad,
            onCollectProducts = viewModel::collectProductsFromPad,
            onSellCarriedProducts = viewModel::sellCarriedProductsAtMarket,
            onFeedAndWater = viewModel::feedAndWaterAnimals,
            onPickupMeat = viewModel::pickupMeatFromPad,
            onSellCarriedMeat = viewModel::sellCarriedMeatAtMarket,
            onCollectMeatCash = viewModel::collectMeatCashPad,
            onStartLeading = viewModel::startLeadingAnimal,
            onCancelLeading = viewModel::cancelLeadingAnimal,
            onDeliverLeadToMarket = viewModel::deliverLeadingAnimalToMarket,
            onDeliverLeadToButcher = viewModel::deliverLeadingAnimalToButcher,
            onPlantWheat = viewModel::plantAllWheat,
            onSellWheat = viewModel::harvestWheat,
            onUpgradeWheat = viewModel::upgradeWheatField,
            onWheatPlotTap = viewModel::onWheatPlotTapped,
            onPlantCorn = viewModel::plantAllCorn,
            onHarvestCorn = viewModel::harvestCorn,
            onUpgradeCorn = viewModel::upgradeCornField,
            onCornPlotTap = viewModel::onCornPlotTapped,
            onOpenCropMarket = { viewModel.setShowCropMarket(true) },
            onSellAllCrops = viewModel::sellAllCropsAtMarket,
            onWatchAd10k = { viewModel.startAdBreak(AdRewardType.COINS_10K) },
            onOpenShop = { viewModel.setShowShopSheet(true) },
            onOpenMarket = { viewModel.setShowLivestockMarket(true) },
            onOpenButcher = { viewModel.setShowButcherShop(true) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }

    if (state.showShopSheet) {
        AnimalFarmShopSheet(
            state = state,
            onSelectTab = viewModel::setShopTab,
            onBuyAnimal = viewModel::buyAnimal,
            onBreedAnimal = viewModel::breedAnimal,
            onUpgradeBuilding = viewModel::upgradeBuilding,
            onUpgradeSpeed = viewModel::upgradeSpeed,
            onUpgradeQuality = viewModel::upgradeQuality,
            onUpgradeEquipment = viewModel::upgradeEquipment,
            onUpgradeWheat = viewModel::upgradeWheatField,
            onUpgradeCorn = viewModel::upgradeCornField,
            onUpgradePen = viewModel::upgradePen,
            onHireWorker = viewModel::hireWorker,
            onBuyFeed = viewModel::buyFeed,
            onCallVet = viewModel::callVet,
            onOpenMarket = {
                viewModel.setShowShopSheet(false)
                viewModel.setShowLivestockMarket(true)
            },
            onOpenButcher = {
                viewModel.setShowShopSheet(false)
                viewModel.setShowButcherShop(true)
            },
            onWatchAd = { type ->
                viewModel.setShowShopSheet(false)
                viewModel.startAdBreak(type)
            },
            onDismiss = { viewModel.setShowShopSheet(false) }
        )
    }

    if (state.showQuestsDialog) {
        QuestsDialog(
            state = state,
            onClaimQuest = viewModel::claimQuest,
            onDismiss = { viewModel.setShowQuestsDialog(false) }
        )
    }

    if (state.showSettingsDialog) {
        SettingsPauseDialog(
            state = state,
            onResume = { viewModel.setShowSettingsDialog(false) },
            onToggleSound = viewModel::toggleSound,
            onToggleCameraZoom = viewModel::toggleCameraZoom,
            onOpenCities = { viewModel.setShowCitiesSheet(true) },
            onOpenGems = { viewModel.setShowGemWallet(true) },
            onOpenExport = { viewModel.setShowExportDialog(true) },
            onOpenPrivacy = { showPrivacyPolicy = true }
        )
    }

    if (state.showCitiesSheet) {
        CitiesBottomSheet(
            state = state,
            onSelectCity = viewModel::switchCity,
            onDismiss = { viewModel.setShowCitiesSheet(false) }
        )
    }

    state.adBreak?.let { activeAd ->
        AdBreakDialog(adBreak = activeAd, onCancel = viewModel::cancelAdBreak)
    }

    state.pendingAdOffer?.let { offer ->
        AdOfferDialog(
            rewardType = offer,
            onWatchAd = viewModel::confirmAdOffer,
            onDismiss = viewModel::dismissAdOffer
        )
    }

    state.offlineReport?.let { report ->
        OfflineEarningsDialog(report = report, onClaim = viewModel::dismissOfflineReport)
    }

    state.newlyUnlockedCity?.let { unlockedCity ->
        NewCityUnlockedDialog(city = unlockedCity, onGoNow = viewModel::dismissNewCityCelebration)
    }

    if (state.showExportDialog) {
        PortSudanExportDialog(
            state = state,
            onSendShipment = viewModel::exportShipment,
            onDismiss = { viewModel.setShowExportDialog(false) }
        )
    }

    if (state.showLivestockMarket) {
        LivestockMarketDialog(
            state = state,
            onSellAnimal = viewModel::sellAnimalByType,
            onDismiss = { viewModel.setShowLivestockMarket(false) }
        )
    }

    if (state.showButcherShop) {
        ButcherShopDialog(
            state = state,
            onHarvestMeat = viewModel::harvestMeatFromAnimal,
            onSellMeat = viewModel::sellMeat,
            onDismiss = { viewModel.setShowButcherShop(false) }
        )
    }

    if (state.showCropMarket) {
        CropMarketDialog(
            state = state,
            onSellWheat = viewModel::sellWheatAtCropMarket,
            onSellCorn = viewModel::sellCornAtCropMarket,
            onSellAllCrops = viewModel::sellAllCropsAtMarket,
            onHarvestWheat = viewModel::harvestWheat,
            onHarvestCorn = viewModel::harvestCorn,
            onUpgradeWheat = viewModel::upgradeWheatField,
            onUpgradeCorn = viewModel::upgradeCornField,
            onDismiss = { viewModel.setShowCropMarket(false) }
        )
    }

    state.pendingGemPurchase?.let { pending ->
        GemPurchaseDialog(
            pending = pending,
            availableGems = state.gems,
            onConfirm = viewModel::confirmGemPurchase,
            onDismiss = viewModel::dismissGemPurchase
        )
    }

    if (state.showGemWallet) {
        GemWalletDialog(
            state = state,
            onConvertToCoins = viewModel::convertGemsToCoins,
            onConvertToUsd = viewModel::convertGemsToUsd,
            onDismiss = { viewModel.setShowGemWallet(false) }
        )
    }

    if (showPrivacyPolicy) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyPolicy = false })
    }
}
