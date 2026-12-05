package com.example

import com.example.domain.DeliveryPlatform
import com.example.domain.DriverTuningConfig
import com.example.domain.FareVerdict
import com.example.domain.FastDistanceEngine
import com.example.domain.GeoCoordinate
import com.example.domain.OrderScreenParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `parser detects LoadShare sub-partner brand and extracts INR payout and locations`() {
        val nodes = listOf(
            "LoadShare Delivery Request • Flipkart Minutes",
            "₹115 Guaranteed",
            "16 mins total",
            "PICKUP: Flipkart Minutes Pod, HSR Sector 2",
            "DROP-OFF: Salarpuria Sattva, Bellandur"
        )
        val parsed = OrderScreenParser.parseAccessibilityNodes(
            rawTexts = nodes,
            platform = DeliveryPlatform.LOADSHARE
        )
        assertNotNull(parsed)
        assertEquals(DeliveryPlatform.FLIPKART_MINUTES, parsed!!.platform)
        assertEquals(115.0, parsed.rawPayoutAmount, 0.01)
        assertEquals("₹", parsed.currencySymbol)
        assertEquals("Flipkart Minutes Pod, HSR Sector 2", parsed.pickupAddress)
        assertEquals("Salarpuria Sattva, Bellandur", parsed.dropoffAddress)
    }

    @Test
    fun `parser converts miles to kilometers and detects Swiggy Instamart`() {
        val nodes = listOf(
            "LoadShare • Swiggy Instamart Express",
            "Rs. 99.00 Guaranteed",
            "2.0 miles total",
            "Pickup from: Instamart Hub, Indiranagar 100ft Rd",
            "Deliver to: Embassy Golf Links, Domlur"
        )
        val parsed = OrderScreenParser.parseAccessibilityNodes(
            rawTexts = nodes,
            platform = DeliveryPlatform.LOADSHARE
        )
        assertNotNull(parsed)
        assertEquals(DeliveryPlatform.INSTAMART, parsed!!.platform)
        assertEquals(99.0, parsed.rawPayoutAmount, 0.01)
        assertEquals("₹", parsed.currencySymbol)
        assertEquals(3.22, parsed.scrapedDistanceKm ?: 0.0, 0.05)
    }

    @Test
    fun `distance engine computes route distance and rupee fare per km in under 3 seconds`() = runBlocking {
        val engine = FastDistanceEngine(appContext = null)
        val config = DriverTuningConfig(
            targetGoodFarePerKm = 18.0,
            targetMinFarePerKm = 12.0,
            preferLiveOsrmRouting = false,
            currencySymbol = "₹"
        )
        val pickup = GeoCoordinate(12.9719, 77.6412, "Indiranagar 100ft Rd")
        val dropoff = GeoCoordinate(12.9515, 77.6431, "Embassy Golf Links")

        val routeResult = engine.calculateRouteDistance(
            pickupAddress = "Instamart Hub, Indiranagar 100ft Rd",
            dropoffAddress = "Embassy Golf Links, Domlur",
            explicitPickupCoord = pickup,
            explicitDropoffCoord = dropoff,
            config = config
        )

        assertTrue("Latency must be strictly under 3000ms", routeResult.latencyMs < 3000L)
        assertTrue("Road distance must be positive", routeResult.roadDistanceKm > 1.0)

        val parsed = OrderScreenParser.parseAccessibilityNodes(
            rawTexts = listOf(
                "LoadShare • Zepto",
                "₹99",
                "PICKUP: Zepto Hub, Powai Hiranandani",
                "DROP-OFF: Raheja Vihar, Chandivali"
            ),
            platform = DeliveryPlatform.LOADSHARE
        )!!

        assertEquals(DeliveryPlatform.ZEPTO, parsed.platform)
        val evaluated = engine.evaluateOrderTelemetry(parsed, routeResult, config)
        assertTrue(evaluated.farePerKm > 18.0)
        assertEquals(FareVerdict.HIGH_YIELD, evaluated.verdict)
    }
}
