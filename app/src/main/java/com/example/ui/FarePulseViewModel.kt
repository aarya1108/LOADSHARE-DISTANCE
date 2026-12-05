package com.example.ui

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Application
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TelemetryRepository
import com.example.domain.DeliveryPlatform
import com.example.domain.DriverTuningConfig
import com.example.domain.EvaluatedOrderTelemetry
import com.example.domain.FastDistanceEngine
import com.example.domain.OrderScreenParser
import com.example.domain.SimulatedOrderPreset
import com.example.service.OverlayHudController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DashboardTab {
    LIVE_MONITOR,
    ORDER_SANDBOX,
    SCRAPE_LOG,
    TUNING
}

class FarePulseViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val distanceEngine = FastDistanceEngine(appContext)
    private val overlayHudController = OverlayHudController(appContext)

    private val _selectedTab = MutableStateFlow(DashboardTab.LIVE_MONITOR)
    val selectedTab: StateFlow<DashboardTab> = _selectedTab.asStateFlow()

    private val _hasOverlayPermission = MutableStateFlow(Settings.canDrawOverlays(appContext))
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _isAccessibilityEnabled = MutableStateFlow(checkAccessibilityServiceEnabled(appContext))
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    private val _isCalculating = MutableStateFlow(false)
    val isCalculating: StateFlow<Boolean> = _isCalculating.asStateFlow()

    private val _activeSimulatedPopup = MutableStateFlow<SimulatedOrderPreset?>(null)
    val activeSimulatedPopup: StateFlow<SimulatedOrderPreset?> = _activeSimulatedPopup.asStateFlow()

    private val _customRawDomInput = MutableStateFlow(
        """
        NEW DELIVERY REQUEST • LoadShare (Swiggy Instamart)
        Guaranteed Payout: ₹99
        PICKUP:
        Instamart Hub, Indiranagar 100ft Rd
        DELIVER TO:
        Embassy Golf Links, Domlur
        Est. Time: 12 mins
        """.trimIndent()
    )
    val customRawDomInput: StateFlow<String> = _customRawDomInput.asStateFlow()

    private val _lastScrapedNodes = MutableStateFlow<List<String>>(
        listOf(
            "LOADSHARE • SWIGGY INSTAMART EXPRESS",
            "₹99 Guaranteed Payout",
            "12 mins total",
            "PICKUP: Instamart Hub, Indiranagar 100ft Rd",
            "DROP-OFF: Embassy Golf Links, Domlur"
        )
    )
    val lastScrapedNodes: StateFlow<List<String>> = _lastScrapedNodes.asStateFlow()

    val activeOverlayOrder: StateFlow<EvaluatedOrderTelemetry?> = TelemetryRepository.activeOverlayOrder
    val isOverlayVisible: StateFlow<Boolean> = TelemetryRepository.isOverlayVisible
    val orderHistory: StateFlow<List<EvaluatedOrderTelemetry>> = TelemetryRepository.orderHistory
    val totalEventsProcessed: StateFlow<Int> = TelemetryRepository.totalAccessibilityEventsReceived
    val skippedDuplicateFrames: StateFlow<Int> = TelemetryRepository.skippedDuplicateFrames

    val tuningConfig: StateFlow<DriverTuningConfig> = TelemetryRepository.observeSavedConfig(appContext)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TelemetryRepository.tuningConfig.value
        )

    val presets: List<SimulatedOrderPreset> = TelemetryRepository.realisticOrderPresets

    fun selectTab(tab: DashboardTab) {
        _selectedTab.value = tab
    }

    fun refreshPermissionsState() {
        _hasOverlayPermission.value = Settings.canDrawOverlays(appContext)
        _isAccessibilityEnabled.value = checkAccessibilityServiceEnabled(appContext) ||
            TelemetryRepository.accessibilityServiceConnected.value
    }

    fun updateCustomRawDomInput(newText: String) {
        _customRawDomInput.value = newText
    }

    /**
     * Simulates a real delivery partner order dispatch popup card on screen and immediately
     * runs the Accessibility DOM scraper + sub-3-second OSRM/Haversine distance engine
     * and launches the visual Fare/km Overlay HUD.
     */
    fun triggerSimulatedDispatchPreset(preset: SimulatedOrderPreset) {
        _activeSimulatedPopup.value = preset
        val simulatedNodes = listOf(
            "DISPATCH OFFER POPUP • ${preset.platform.displayName}",
            "${preset.currencySymbol}${String.format(java.util.Locale.US, "%.0f", preset.payout)}",
            "${preset.expectedMinutes} mins",
            "PICKUP: ${preset.pickupAddress}",
            "DROP-OFF: ${preset.dropoffAddress}"
        )
        _lastScrapedNodes.value = simulatedNodes
        TelemetryRepository.recordAccessibilityEventProcessed()

        viewModelScope.launch {
            _isCalculating.value = true
            val config = tuningConfig.value
            val parsed = OrderScreenParser.parseAccessibilityNodes(
                rawTexts = simulatedNodes,
                platform = preset.platform,
                defaultCurrency = preset.currencySymbol
            )
            if (parsed != null) {
                val routeResult = distanceEngine.calculateRouteDistance(
                    pickupAddress = parsed.pickupAddress,
                    dropoffAddress = parsed.dropoffAddress,
                    scrapedDistanceKm = null,
                    explicitPickupCoord = preset.pickupCoord,
                    explicitDropoffCoord = preset.dropoffCoord,
                    config = config
                )
                val evaluated = distanceEngine.evaluateOrderTelemetry(
                    parsed = parsed,
                    routeResult = routeResult,
                    config = config
                )
                TelemetryRepository.publishEvaluatedOrder(evaluated)
                overlayHudController.showOrUpdateOverlay(
                    order = evaluated,
                    autoDismissSeconds = config.autoDismissOverlaySeconds
                )
            }
            _isCalculating.value = false
        }
    }

    fun dismissSimulatedPopup() {
        _activeSimulatedPopup.value = null
    }

    /**
     * Parses custom raw text entered by the user in the Order Sandbox and calculates
     * real-time pickup-to-dropoff distance & fare/km in < 3 seconds.
     */
    fun parseAndCalculateCustomDomText(selectedPlatform: DeliveryPlatform = DeliveryPlatform.INSTAMART) {
        val rawLines = _customRawDomInput.value.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (rawLines.isEmpty()) return

        _lastScrapedNodes.value = rawLines
        TelemetryRepository.recordAccessibilityEventProcessed()

        viewModelScope.launch {
            _isCalculating.value = true
            val config = tuningConfig.value
            val parsed = OrderScreenParser.parseAccessibilityNodes(
                rawTexts = rawLines,
                platform = selectedPlatform,
                defaultCurrency = config.currencySymbol
            )
            if (parsed != null) {
                val routeResult = distanceEngine.calculateRouteDistance(
                    pickupAddress = parsed.pickupAddress,
                    dropoffAddress = parsed.dropoffAddress,
                    scrapedDistanceKm = parsed.scrapedDistanceKm,
                    config = config
                )
                val evaluated = distanceEngine.evaluateOrderTelemetry(
                    parsed = parsed,
                    routeResult = routeResult,
                    config = config
                )
                TelemetryRepository.publishEvaluatedOrder(evaluated)
                overlayHudController.showOrUpdateOverlay(
                    order = evaluated,
                    autoDismissSeconds = config.autoDismissOverlaySeconds
                )
            }
            _isCalculating.value = false
        }
    }

    fun toggleFloatingHudOverlay(show: Boolean) {
        if (show) {
            activeOverlayOrder.value?.let { currentOrder ->
                TelemetryRepository.setOverlayVisible(true)
                overlayHudController.showOrUpdateOverlay(
                    order = currentOrder,
                    autoDismissSeconds = tuningConfig.value.autoDismissOverlaySeconds
                )
            }
        } else {
            overlayHudController.dismissOverlay()
        }
    }

    fun saveTuningConfiguration(updated: DriverTuningConfig) {
        viewModelScope.launch {
            TelemetryRepository.persistConfig(appContext, updated)
            // Re-evaluate active overlay order with new thresholds
            activeOverlayOrder.value?.let { current ->
                val verdict = when {
                    current.farePerKm >= updated.targetGoodFarePerKm -> com.example.domain.FareVerdict.HIGH_YIELD
                    current.farePerKm >= updated.targetMinFarePerKm -> com.example.domain.FareVerdict.BORDERLINE
                    else -> com.example.domain.FareVerdict.LOW_YIELD
                }
                val netPerKm = FastDistanceEngine.roundTwoDecimals(current.farePerKm - updated.vehicleFuelCostPerKm)
                val refreshed = current.copy(
                    netProfitPerKm = netPerKm,
                    verdict = verdict,
                    currencySymbol = updated.currencySymbol
                )
                TelemetryRepository.publishEvaluatedOrder(refreshed)
            }
        }
    }

    fun clearHistory() {
        TelemetryRepository.clearHistory()
    }

    companion object {
        fun checkAccessibilityServiceEnabled(context: Context): Boolean {
            return try {
                val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
                    ?: return false
                val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                enabledServices.any {
                    it.id.contains("DeliveryOrderAccessibilityService", ignoreCase = true) ||
                        it.id.contains(context.packageName, ignoreCase = true)
                }
            } catch (_: Exception) {
                false
            }
        }
    }
}
