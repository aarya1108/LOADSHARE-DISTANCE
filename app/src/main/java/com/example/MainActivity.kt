package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.TelemetryRepository
import com.example.ui.DashboardTab
import com.example.ui.FarePulseViewModel
import com.example.ui.components.DraggableHudOverlayBanner
import com.example.ui.screens.EngineTuningTabScreen
import com.example.ui.screens.LiveMonitorTabScreen
import com.example.ui.screens.OrderSandboxTabScreen
import com.example.ui.screens.ScrapeLogTabScreen
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: FarePulseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FarePulseRootScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FarePulseRootScreen(viewModel: FarePulseViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionsState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeOverlayOrder by viewModel.activeOverlayOrder.collectAsStateWithLifecycle()
    val isOverlayVisible by viewModel.isOverlayVisible.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
    val totalEventsProcessed by viewModel.totalEventsProcessed.collectAsStateWithLifecycle()
    val skippedDuplicateFrames by viewModel.skippedDuplicateFrames.collectAsStateWithLifecycle()
    val activeSimulatedPopup by viewModel.activeSimulatedPopup.collectAsStateWithLifecycle()
    val customRawDomInput by viewModel.customRawDomInput.collectAsStateWithLifecycle()
    val lastScrapedNodes by viewModel.lastScrapedNodes.collectAsStateWithLifecycle()
    val isCalculating by viewModel.isCalculating.collectAsStateWithLifecycle()
    val orderHistory by viewModel.orderHistory.collectAsStateWithLifecycle()
    val tuningConfig by viewModel.tuningConfig.collectAsStateWithLifecycle()

    if (selectedTab != DashboardTab.LIVE_MONITOR) {
        BackHandler {
            viewModel.selectTab(DashboardTab.LIVE_MONITOR)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = ObsidianDeep,
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianSurface,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == DashboardTab.LIVE_MONITOR,
                    onClick = { viewModel.selectTab(DashboardTab.LIVE_MONITOR) },
                    icon = { Icon(Icons.Default.Radar, contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_monitor),
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.CharcoalPill,
                        selectedTextColor = com.example.ui.theme.CharcoalPill,
                        indicatorColor = EmeraldPulse,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_monitor")
                )
                NavigationBarItem(
                    selected = selectedTab == DashboardTab.ORDER_SANDBOX,
                    onClick = { viewModel.selectTab(DashboardTab.ORDER_SANDBOX) },
                    icon = { Icon(Icons.Default.Code, contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_simulator),
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.CharcoalPill,
                        selectedTextColor = com.example.ui.theme.CharcoalPill,
                        indicatorColor = EmeraldPulse,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_sandbox")
                )
                NavigationBarItem(
                    selected = selectedTab == DashboardTab.SCRAPE_LOG,
                    onClick = { viewModel.selectTab(DashboardTab.SCRAPE_LOG) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_history),
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.CharcoalPill,
                        selectedTextColor = com.example.ui.theme.CharcoalPill,
                        indicatorColor = EmeraldPulse,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_history")
                )
                NavigationBarItem(
                    selected = selectedTab == DashboardTab.TUNING,
                    onClick = { viewModel.selectTab(DashboardTab.TUNING) },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_settings),
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.CharcoalPill,
                        selectedTextColor = com.example.ui.theme.CharcoalPill,
                        indicatorColor = EmeraldPulse,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_tuning")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Persistent Draggable Visual Fare/Km Overlay HUD Preview
                DraggableHudOverlayBanner(
                    order = activeOverlayOrder,
                    visible = isOverlayVisible,
                    onDismiss = { viewModel.toggleFloatingHudOverlay(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        DashboardTab.LIVE_MONITOR -> LiveMonitorTabScreen(
                            activeOrder = activeOverlayOrder,
                            isOverlayVisible = isOverlayVisible,
                            isAccessibilityEnabled = isAccessibilityEnabled,
                            hasOverlayPermission = hasOverlayPermission,
                            totalEventsProcessed = totalEventsProcessed,
                            skippedDuplicateFrames = skippedDuplicateFrames,
                            presets = viewModel.presets,
                            activeSimulatedPopup = activeSimulatedPopup,
                            onOpenAccessibilitySettings = {
                                try {
                                    context.startActivity(
                                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                } catch (_: Exception) {
                                }
                            },
                            onOpenOverlaySettings = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        ).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                } catch (_: Exception) {
                                }
                            },
                            onTriggerPresetPopup = { preset ->
                                viewModel.triggerSimulatedDispatchPreset(preset)
                            },
                            onDismissSimulatedPopup = {
                                viewModel.dismissSimulatedPopup()
                            },
                            onToggleOverlayHud = { show ->
                                viewModel.toggleFloatingHudOverlay(show)
                            }
                        )

                        DashboardTab.ORDER_SANDBOX -> OrderSandboxTabScreen(
                            customRawDomInput = customRawDomInput,
                            onCustomRawDomChange = viewModel::updateCustomRawDomInput,
                            lastScrapedNodes = lastScrapedNodes,
                            activeOrder = activeOverlayOrder,
                            isCalculating = isCalculating,
                            onRunCustomScrape = { platform ->
                                viewModel.parseAndCalculateCustomDomText(platform)
                            }
                        )

                        DashboardTab.SCRAPE_LOG -> ScrapeLogTabScreen(
                            history = orderHistory,
                            onSelectOrderForHud = { selected ->
                                TelemetryRepository.publishEvaluatedOrder(selected)
                                viewModel.toggleFloatingHudOverlay(true)
                            },
                            onClearHistory = viewModel::clearHistory
                        )

                        DashboardTab.TUNING -> EngineTuningTabScreen(
                            config = tuningConfig,
                            onSaveConfig = viewModel::saveTuningConfiguration
                        )
                    }
                }
            }
        }
    }
}
