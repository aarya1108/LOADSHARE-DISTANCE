package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.DeliveryPlatform
import com.example.domain.DriverTuningConfig
import com.example.domain.EvaluatedOrderTelemetry
import com.example.domain.FareVerdict
import com.example.domain.GeoCoordinate
import com.example.domain.SimulatedOrderPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "farepulse_loadshare_prefs_v2")

/**
 * Shared singleton repository bridging the background [DeliveryOrderAccessibilityService],
 * the top-10% system overlay HUD, and the Jetpack Compose LoadShare Telemetry UI.
 */
object TelemetryRepository {

    private val _activeOverlayOrder = MutableStateFlow<EvaluatedOrderTelemetry?>(null)
    val activeOverlayOrder: StateFlow<EvaluatedOrderTelemetry?> = _activeOverlayOrder.asStateFlow()

    private val _isOverlayVisible = MutableStateFlow(true)
    val isOverlayVisible: StateFlow<Boolean> = _isOverlayVisible.asStateFlow()

    private val _accessibilityServiceConnected = MutableStateFlow(false)
    val accessibilityServiceConnected: StateFlow<Boolean> = _accessibilityServiceConnected.asStateFlow()

    private val _totalAccessibilityEventsReceived = MutableStateFlow(0)
    val totalAccessibilityEventsReceived: StateFlow<Int> = _totalAccessibilityEventsReceived.asStateFlow()

    private val _skippedDuplicateFrames = MutableStateFlow(0)
    val skippedDuplicateFrames: StateFlow<Int> = _skippedDuplicateFrames.asStateFlow()

    private val _tuningConfig = MutableStateFlow(DriverTuningConfig())
    val tuningConfig: StateFlow<DriverTuningConfig> = _tuningConfig.asStateFlow()

    val realisticOrderPresets: List<SimulatedOrderPreset> = listOf(
        SimulatedOrderPreset(
            id = "preset_instamart",
            title = "LoadShare • Swiggy Instamart Express",
            platform = DeliveryPlatform.INSTAMART,
            currencySymbol = "₹",
            payout = 99.0,
            pickupName = "Instamart Hub, Indiranagar 100ft Rd",
            pickupAddress = "Instamart Hub, Indiranagar 100ft Rd",
            pickupCoord = GeoCoordinate(12.9719, 77.6412, "Indiranagar 100ft Rd"),
            dropoffName = "Embassy Golf Links, Domlur",
            dropoffAddress = "Embassy Golf Links, Domlur",
            dropoffCoord = GeoCoordinate(12.9515, 77.6431, "Embassy Golf Links, Domlur"),
            appDisplayedDistanceText = "2.8 km",
            expectedMinutes = 12
        ),
        SimulatedOrderPreset(
            id = "preset_flipkart_minutes",
            title = "LoadShare • Flipkart Minutes 10-Min Drop",
            platform = DeliveryPlatform.FLIPKART_MINUTES,
            currencySymbol = "₹",
            payout = 115.0,
            pickupName = "Flipkart Minutes Pod, HSR Sector 2",
            pickupAddress = "Flipkart Minutes Pod, HSR Sector 2",
            pickupCoord = GeoCoordinate(12.9081, 77.6476, "HSR Sector 2"),
            dropoffName = "Salarpuria Sattva, Bellandur",
            dropoffAddress = "Salarpuria Sattva, Bellandur",
            dropoffCoord = GeoCoordinate(12.9255, 77.6764, "Bellandur Gate"),
            appDisplayedDistanceText = "4.2 km",
            expectedMinutes = 16
        ),
        SimulatedOrderPreset(
            id = "preset_blinkit",
            title = "LoadShare • Blinkit Darkstore Dispatch",
            platform = DeliveryPlatform.BLINKIT,
            currencySymbol = "₹",
            payout = 78.0,
            pickupName = "Blinkit Darkstore, Jayanagar 4th Block",
            pickupAddress = "Blinkit Darkstore, Jayanagar 4th Block",
            pickupCoord = GeoCoordinate(12.9299, 77.5824, "Jayanagar 4th Block"),
            dropoffName = "JP Nagar 6th Phase, Ring Road",
            dropoffAddress = "JP Nagar 6th Phase, Ring Road",
            dropoffCoord = GeoCoordinate(12.9065, 77.5856, "JP Nagar 6th Phase"),
            appDisplayedDistanceText = "3.1 km",
            expectedMinutes = 11
        ),
        SimulatedOrderPreset(
            id = "preset_zepto",
            title = "LoadShare • Zepto Rapid Grocery",
            platform = DeliveryPlatform.ZEPTO,
            currencySymbol = "₹",
            payout = 85.0,
            pickupName = "Zepto Hub, Powai Hiranandani",
            pickupAddress = "Zepto Hub, Powai Hiranandani",
            pickupCoord = GeoCoordinate(19.1176, 72.9060, "Powai Hiranandani"),
            dropoffName = "Raheja Vihar, Chandivali",
            dropoffAddress = "Raheja Vihar, Chandivali",
            dropoffCoord = GeoCoordinate(19.1105, 72.8935, "Chandivali Studio Rd"),
            appDisplayedDistanceText = "2.1 km",
            expectedMinutes = 10
        ),
        SimulatedOrderPreset(
            id = "preset_amazon",
            title = "LoadShare • Amazon Fresh Slot",
            platform = DeliveryPlatform.AMAZON,
            currencySymbol = "₹",
            payout = 165.0,
            pickupName = "Amazon Fresh Hub, Koramangala 5th Block",
            pickupAddress = "Meghana Foods, Koramangala 5th Block",
            pickupCoord = GeoCoordinate(12.9345, 77.6186, "Koramangala 5th Block"),
            dropoffName = "Prestige Tech Park, Marathahalli",
            dropoffAddress = "Prestige Tech Park, Marathahalli",
            dropoffCoord = GeoCoordinate(12.9438, 77.6946, "Marathahalli Tech Park"),
            appDisplayedDistanceText = "8.9 km",
            expectedMinutes = 28
        ),
        SimulatedOrderPreset(
            id = "preset_zomato",
            title = "LoadShare • Zomato Peak Dinner",
            platform = DeliveryPlatform.ZOMATO,
            currencySymbol = "₹",
            payout = 130.0,
            pickupName = "Meghana Foods, Koramangala 5th Block",
            pickupAddress = "Meghana Foods, Koramangala 5th Block",
            pickupCoord = GeoCoordinate(12.9345, 77.6186, "Koramangala 5th Block"),
            dropoffName = "BTM Layout 2nd Stage, 16th Main",
            dropoffAddress = "BTM Layout 2nd Stage, 16th Main",
            dropoffCoord = GeoCoordinate(12.9166, 77.6101, "BTM 2nd Stage"),
            appDisplayedDistanceText = "2.9 km",
            expectedMinutes = 14
        ),
        SimulatedOrderPreset(
            id = "preset_bigbasket",
            title = "LoadShare • BigBasket bbnow Express",
            platform = DeliveryPlatform.BIGBASKET,
            currencySymbol = "₹",
            payout = 92.0,
            pickupName = "BigBasket Depot, Baner Road",
            pickupAddress = "BigBasket Depot, Baner Road",
            pickupCoord = GeoCoordinate(18.5590, 73.7868, "Baner Road"),
            dropoffName = "Balewadi High Street, Pune",
            dropoffAddress = "Balewadi High Street, Pune",
            dropoffCoord = GeoCoordinate(18.5702, 73.7745, "Balewadi High St"),
            appDisplayedDistanceText = "2.4 km",
            expectedMinutes = 11
        ),
        SimulatedOrderPreset(
            id = "preset_swiggy",
            title = "LoadShare • Swiggy Hot Food Batch",
            platform = DeliveryPlatform.SWIGGY,
            currencySymbol = "₹",
            payout = 110.0,
            pickupName = "Empire Restaurant, Indiranagar",
            pickupAddress = "Instamart Hub, Indiranagar 100ft Rd",
            pickupCoord = GeoCoordinate(12.9719, 77.6412, "Indiranagar"),
            dropoffName = "Ulsoor Lake Road, Halasuru",
            dropoffAddress = "Ulsoor Lake Road, Halasuru",
            dropoffCoord = GeoCoordinate(12.9815, 77.6285, "Halasuru"),
            appDisplayedDistanceText = "2.5 km",
            expectedMinutes = 12
        )
    )

    private val _orderHistory = MutableStateFlow<List<EvaluatedOrderTelemetry>>(
        listOf(
            EvaluatedOrderTelemetry(
                id = "init_1",
                timestampMillis = System.currentTimeMillis() - 180_000L,
                platform = DeliveryPlatform.INSTAMART,
                currencySymbol = "₹",
                totalFare = 99.0,
                pickupAddress = "Instamart Hub, Indiranagar 100ft Rd",
                dropoffAddress = "Embassy Golf Links, Domlur",
                distanceKm = 2.85,
                farePerKm = 34.74,
                netProfitPerKm = 31.74,
                estimatedMinutes = 12,
                hourlyRunRate = 495.0,
                verdict = FareVerdict.HIGH_YIELD,
                calculationSource = "OSRM Live Road Graph",
                responseLatencyMs = 172L
            ),
            EvaluatedOrderTelemetry(
                id = "init_2",
                timestampMillis = System.currentTimeMillis() - 620_000L,
                platform = DeliveryPlatform.FLIPKART_MINUTES,
                currencySymbol = "₹",
                totalFare = 115.0,
                pickupAddress = "Flipkart Minutes Pod, HSR Sector 2",
                dropoffAddress = "Salarpuria Sattva, Bellandur",
                distanceKm = 4.35,
                farePerKm = 26.44,
                netProfitPerKm = 23.44,
                estimatedMinutes = 16,
                hourlyRunRate = 431.25,
                verdict = FareVerdict.HIGH_YIELD,
                calculationSource = "OSRM Live Road Graph",
                responseLatencyMs = 198L
            ),
            EvaluatedOrderTelemetry(
                id = "init_3",
                timestampMillis = System.currentTimeMillis() - 1_200_000L,
                platform = DeliveryPlatform.AMAZON,
                currencySymbol = "₹",
                totalFare = 105.0,
                pickupAddress = "Amazon Fresh Hub, Koramangala",
                dropoffAddress = "Prestige Tech Park, Marathahalli",
                distanceKm = 9.40,
                farePerKm = 11.17,
                netProfitPerKm = 8.17,
                estimatedMinutes = 29,
                hourlyRunRate = 217.24,
                verdict = FareVerdict.LOW_YIELD,
                calculationSource = "LruCache Hit • 0mAh",
                responseLatencyMs = 2L
            )
        )
    )
    val orderHistory: StateFlow<List<EvaluatedOrderTelemetry>> = _orderHistory.asStateFlow()

    init {
        _activeOverlayOrder.value = _orderHistory.value.firstOrNull()
    }

    fun publishEvaluatedOrder(order: EvaluatedOrderTelemetry) {
        _activeOverlayOrder.value = order
        _isOverlayVisible.value = true
        val existing = _orderHistory.value.toMutableList()
        existing.removeAll {
            it.pickupAddress == order.pickupAddress &&
                it.dropoffAddress == order.dropoffAddress &&
                it.totalFare == order.totalFare
        }
        existing.add(0, order)
        _orderHistory.value = existing.take(40)
    }

    fun setOverlayVisible(visible: Boolean) {
        _isOverlayVisible.value = visible
    }

    fun setAccessibilityServiceConnected(connected: Boolean) {
        _accessibilityServiceConnected.value = connected
    }

    fun recordAccessibilityEventProcessed() {
        _totalAccessibilityEventsReceived.value += 1
    }

    fun recordDuplicateFrameSkipped() {
        _skippedDuplicateFrames.value += 1
    }

    fun clearHistory() {
        _orderHistory.value = emptyList()
    }

    fun updateTuningConfig(newConfig: DriverTuningConfig) {
        _tuningConfig.value = newConfig
    }

    private object Keys {
        val GOOD_THRESHOLD = doublePreferencesKey("good_fare_per_km_inr")
        val MIN_THRESHOLD = doublePreferencesKey("min_fare_per_km_inr")
        val FUEL_COST = doublePreferencesKey("fuel_cost_per_km_inr")
        val DETOUR_FACTOR = doublePreferencesKey("urban_detour_factor")
        val DEBOUNCE_MS = longPreferencesKey("debounce_window_ms")
        val AUTO_DISMISS_SEC = intPreferencesKey("auto_dismiss_sec")
        val PREFER_OSRM = booleanPreferencesKey("prefer_osrm_routing")
        val CURRENCY = stringPreferencesKey("currency_symbol_inr")
    }

    fun observeSavedConfig(context: Context): Flow<DriverTuningConfig> {
        return context.dataStore.data.map { prefs ->
            val config = DriverTuningConfig(
                targetGoodFarePerKm = prefs[Keys.GOOD_THRESHOLD] ?: 18.0,
                targetMinFarePerKm = prefs[Keys.MIN_THRESHOLD] ?: 12.0,
                vehicleFuelCostPerKm = prefs[Keys.FUEL_COST] ?: 3.0,
                urbanRoadDetourFactor = prefs[Keys.DETOUR_FACTOR] ?: 1.28,
                debounceWindowMs = prefs[Keys.DEBOUNCE_MS] ?: 350L,
                autoDismissOverlaySeconds = prefs[Keys.AUTO_DISMISS_SEC] ?: 15,
                preferLiveOsrmRouting = prefs[Keys.PREFER_OSRM] ?: true,
                currencySymbol = prefs[Keys.CURRENCY] ?: "₹"
            )
            _tuningConfig.value = config
            config
        }
    }

    suspend fun persistConfig(context: Context, config: DriverTuningConfig) {
        _tuningConfig.value = config
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOD_THRESHOLD] = config.targetGoodFarePerKm
            prefs[Keys.MIN_THRESHOLD] = config.targetMinFarePerKm
            prefs[Keys.FUEL_COST] = config.vehicleFuelCostPerKm
            prefs[Keys.DETOUR_FACTOR] = config.urbanRoadDetourFactor
            prefs[Keys.DEBOUNCE_MS] = config.debounceWindowMs
            prefs[Keys.AUTO_DISMISS_SEC] = config.autoDismissOverlaySeconds
            prefs[Keys.PREFER_OSRM] = config.preferLiveOsrmRouting
            prefs[Keys.CURRENCY] = config.currencySymbol
        }
    }
}
