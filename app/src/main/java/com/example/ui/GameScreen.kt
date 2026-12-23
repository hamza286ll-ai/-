package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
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
import com.example.ui.components.AdBreakDialog
import com.example.ui.components.AdOfferDialog
import com.example.ui.components.BottomControlDeck
import com.example.ui.components.CitiesBottomSheet
import com.example.ui.components.NewCityUnlockedDialog
import com.example.ui.components.OfflineEarningsDialog
import com.example.ui.components.PortSudanExportDialog
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.TopHudBar
import com.example.ui.components.ZerebaPenScene
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.EarthBrownDeep

@Composable
fun GameScreen(
    viewModel: GameViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    // Guarantee progress is saved when app goes to background or closes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.persistNow()
                    viewModel.onPauseAudio()
                }
                Lifecycle.Event.ON_STOP -> {
                    viewModel.persistNow()
                    viewModel.onPauseAudio()
                }
                Lifecycle.Event.ON_RESUME -> viewModel.onResumeAudio()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (!state.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EarthBrownDeep),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = CoinGoldBright)
                Text("بنجهز الزريبة...", color = Color.White)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EarthBrownDeep)
    ) {
        TopHudBar(
            state = state,
            onCityClick = { viewModel.setShowCitiesSheet(true) },
            onExportClick = { viewModel.setShowExportDialog(true) },
            onToggleSound = viewModel::toggleSound,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        )

        ZerebaPenScene(
            state = state,
            onCollectCoin = viewModel::collectCoin,
            onCollectAll = viewModel::collectAllCoins,
            onExportClick = { viewModel.setShowExportDialog(true) },
            onPrivacyClick = { showPrivacyPolicy = true },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        BottomControlDeck(
            state = state,
            onBuyAnimal = viewModel::buyAnimal,
            onBuyFeed = viewModel::buyFeed,
            onHireWorker = viewModel::hireWorker,
            onUpgradePen = viewModel::upgradePen,
            onCallVet = viewModel::callVet,
            onWatchAd = viewModel::startAdBreak,
            modifier = Modifier.fillMaxWidth()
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
        AdBreakDialog(
            adBreak = activeAd,
            onCancel = viewModel::cancelAdBreak
        )
    }

    state.pendingAdOffer?.let { offer ->
        AdOfferDialog(
            rewardType = offer,
            onWatchAd = viewModel::confirmAdOffer,
            onDismiss = viewModel::dismissAdOffer
        )
    }

    state.offlineReport?.let { report ->
        OfflineEarningsDialog(
            report = report,
            onClaim = viewModel::dismissOfflineReport
        )
    }

    state.newlyUnlockedCity?.let { unlockedCity ->
        NewCityUnlockedDialog(
            city = unlockedCity,
            onGoNow = viewModel::dismissNewCityCelebration
        )
    }

    if (state.showExportDialog) {
        PortSudanExportDialog(
            state = state,
            onSendShipment = viewModel::exportShipment,
            onDismiss = { viewModel.setShowExportDialog(false) }
        )
    }

    if (showPrivacyPolicy) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyPolicy = false }
        )
    }
}
