package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

enum class DeliveryPlatform(
    val displayName: String,
    val shortBadge: String,
    val packageNames: List<String>,
    val keywords: List<String>,
    @DrawableRes val logoResId: Int,
    val accentHex: Long
) {
    INSTAMART(
        displayName = "Swiggy Instamart",
        shortBadge = "Instamart",
        packageNames = listOf("in.swiggy.deliveryapp", "com.swiggy.instamart"),
        keywords = listOf("instamart", "swiggy instamart", "pod instamart"),
        logoResId = R.drawable.ic_logo_instamart,
        accentHex = 0xFFFF5200
    ),
    FLIPKART_MINUTES(
        displayName = "Flipkart Minutes",
        shortBadge = "FK Minutes",
        packageNames = listOf("com.flipkart.minutes", "com.flipkart.fieldagent", "com.ekart.courier"),
        keywords = listOf("flipkart minutes", "flipkart", "fk minutes", "ekart"),
        logoResId = R.drawable.ic_logo_flipkart_minutes,
        accentHex = 0xFF2874F0
    ),
    AMAZON(
        displayName = "Amazon Flex / Fresh",
        shortBadge = "Amazon",
        packageNames = listOf("com.amazon.rabbit", "com.amazon.flex"),
        keywords = listOf("amazon", "amazon fresh", "amazon flex", "prime now"),
        logoResId = R.drawable.ic_logo_amazon,
        accentHex = 0xFF232F3E
    ),
    SWIGGY(
        displayName = "Swiggy",
        shortBadge = "Swiggy",
        packageNames = listOf("in.swiggy.deliveryapp"),
        keywords = listOf("swiggy", "swiggy food", "swiggy genie"),
        logoResId = R.drawable.ic_logo_swiggy,
        accentHex = 0xFFFC8019
    ),
    ZOMATO(
        displayName = "Zomato",
        shortBadge = "Zomato",
        packageNames = listOf("com.zomato.delivery", "com.application.zomato.ordering"),
        keywords = listOf("zomato", "zomato delivery"),
        logoResId = R.drawable.ic_logo_zomato,
        accentHex = 0xFFE23744
    ),
    BLINKIT(
        displayName = "Blinkit",
        shortBadge = "Blinkit",
        packageNames = listOf("com.grofers.delivery", "com.blinkit.onboarding"),
        keywords = listOf("blinkit", "blinkit darkstore", "grofers"),
        logoResId = R.drawable.ic_logo_blinkit,
        accentHex = 0xFFF8CB46
    ),
    BIGBASKET(
        displayName = "BigBasket / bbnow",
        shortBadge = "BigBasket",
        packageNames = listOf("com.bigbasket.delivery", "com.bigbasket.bbnow"),
        keywords = listOf("bigbasket", "bbnow", "bb daily", "big basket"),
        logoResId = R.drawable.ic_logo_bigbasket,
        accentHex = 0xFF84C225
    ),
    ZEPTO(
        displayName = "Zepto",
        shortBadge = "Zepto",
        packageNames = listOf("com.zepto.rider", "com.zeptoconsumerapp.rider"),
        keywords = listOf("zepto", "zepto darkstore", "zepto cafe"),
        logoResId = R.drawable.ic_logo_zepto,
        accentHex = 0xFF3C006B
    ),
    LOADSHARE(
        displayName = "LoadShare Partner",
        shortBadge = "LoadShare",
        packageNames = listOf("net.loadshare.BikerApp", "com.loadshare.rider", "com.loadshare.partner"),
        keywords = listOf("loadshare", "load share"),
        logoResId = R.drawable.ic_logo_loadshare,
        accentHex = 0xFF1E56A0
    ),
    UBER_EATS(
        displayName = "Uber Eats",
        shortBadge = "Uber",
        packageNames = listOf("com.ubercab.driver", "com.ubercab.eats"),
        keywords = listOf("uber eats", "uber"),
        logoResId = R.drawable.ic_logo_loadshare,
        accentHex = 0xFF06C167
    ),
    DOORDASH(
        displayName = "DoorDash",
        shortBadge = "DoorDash",
        packageNames = listOf("com.doordash.driverapp"),
        keywords = listOf("doordash", "dasher"),
        logoResId = R.drawable.ic_logo_loadshare,
        accentHex = 0xFFFF3008
    ),
    INSTACART(
        displayName = "Instacart",
        shortBadge = "Instacart",
        packageNames = listOf("com.instacart.shopper"),
        keywords = listOf("instacart"),
        logoResId = R.drawable.ic_logo_loadshare,
        accentHex = 0xFF0AAD0A
    ),
    SIMULATOR(
        displayName = "LoadShare Sandbox",
        shortBadge = "LoadShare",
        packageNames = listOf("com.aistudio.farepulse.rxqvmp", "com.example"),
        keywords = listOf("sandbox"),
        logoResId = R.drawable.ic_logo_loadshare,
        accentHex = 0xFF9AC847
    );

    companion object {
        fun fromPackageName(pkg: String?): DeliveryPlatform? {
            if (pkg.isNullOrBlank()) return null
            val lower = pkg.lowercase()
            return entries.firstOrNull { platform ->
                platform.packageNames.any { lower.contains(it.lowercase()) }
            }
        }

        /**
         * When running inside LoadShare (which aggregates Instamart, Flipkart Minutes, Amazon,
         * Swiggy, Zomato, Blinkit, BigBasket, Zepto), inspects the scraped text nodes to detect
         * which specific partner brand is shown on the order popup card.
         */
        fun detectPartnerFromScrapedText(
            rawTexts: List<String>,
            fallbackPlatform: DeliveryPlatform
        ): DeliveryPlatform {
            val combined = rawTexts.joinToString(" ").lowercase()
            val priorityOrder = listOf(
                INSTAMART,
                FLIPKART_MINUTES,
                AMAZON,
                BLINKIT,
                ZEPTO,
                BIGBASKET,
                ZOMATO,
                SWIGGY,
                LOADSHARE,
                UBER_EATS,
                DOORDASH
            )
            return priorityOrder.firstOrNull { platform ->
                platform.keywords.any { kw -> combined.contains(kw) }
            } ?: fallbackPlatform
        }
    }
}

enum class FareVerdict(val label: String) {
    HIGH_YIELD("HIGH YIELD • TAKE"),
    BORDERLINE("MODERATE • OK"),
    LOW_YIELD("LOW YIELD • SKIP")
}

data class GeoCoordinate(
    val latitude: Double,
    val longitude: Double,
    val label: String = ""
)

data class ParsedScreenOrder(
    val platform: DeliveryPlatform,
    val rawPayoutAmount: Double,
    val currencySymbol: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val scrapedDistanceKm: Double?,
    val estimatedMinutes: Int?,
    val rawNodeDump: List<String>,
    val contentSignature: Int
)

data class RouteDistanceResult(
    val pickupCoord: GeoCoordinate,
    val dropoffCoord: GeoCoordinate,
    val roadDistanceKm: Double,
    val straightLineKm: Double,
    val estimatedDriveMinutes: Int,
    val calculationSource: String,
    val latencyMs: Long
)

data class EvaluatedOrderTelemetry(
    val id: String,
    val timestampMillis: Long,
    val platform: DeliveryPlatform,
    val currencySymbol: String,
    val totalFare: Double,
    val pickupAddress: String,
    val dropoffAddress: String,
    val distanceKm: Double,
    val farePerKm: Double,
    val netProfitPerKm: Double,
    val estimatedMinutes: Int,
    val hourlyRunRate: Double,
    val verdict: FareVerdict,
    val calculationSource: String,
    val responseLatencyMs: Long
)

data class DriverTuningConfig(
    val targetGoodFarePerKm: Double = 18.0,
    val targetMinFarePerKm: Double = 12.0,
    val vehicleFuelCostPerKm: Double = 3.0,
    val urbanRoadDetourFactor: Double = 1.28,
    val debounceWindowMs: Long = 350L,
    val autoDismissOverlaySeconds: Int = 15,
    val monitorAllDeliveryApps: Boolean = true,
    val preferLiveOsrmRouting: Boolean = true,
    val currencySymbol: String = "₹"
)

data class SimulatedOrderPreset(
    val id: String,
    val title: String,
    val platform: DeliveryPlatform,
    val currencySymbol: String,
    val payout: Double,
    val pickupName: String,
    val pickupAddress: String,
    val pickupCoord: GeoCoordinate,
    val dropoffName: String,
    val dropoffAddress: String,
    val dropoffCoord: GeoCoordinate,
    val appDisplayedDistanceText: String,
    val expectedMinutes: Int
)
