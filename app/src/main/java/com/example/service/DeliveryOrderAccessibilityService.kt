package com.example.service

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.TelemetryRepository
import com.example.domain.DeliveryPlatform
import com.example.domain.FastDistanceEngine
import com.example.domain.OrderScreenParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Battery-Friendly Event-Driven [AccessibilityService] for real-time delivery order scraping.
 *
 * Battery & Latency Optimizations:
 * 1. Event-driven only (`TYPE_WINDOW_STATE_CHANGED` & `TYPE_WINDOW_CONTENT_CHANGED`), zero background polling loops.
 * 2. Fast Package Whitelist Filter: Ignores non-delivery apps in < 0.05ms before touching the DOM tree.
 * 3. Debounce Gate (default 350ms): Drops rapid UI layout animations.
 * 4. Content Signature Hashing: Skips redundant distance calculations if the same order offer card is still on screen.
 * 5. Shallow Bounded Traversal (max 85 nodes): Prevents deep recycler tree walks.
 */
class DeliveryOrderAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var distanceEngine: FastDistanceEngine
    private lateinit var overlayHudController: OverlayHudController

    private var lastProcessedTimestampMs: Long = 0L
    private var lastProcessedOrderSignature: Int = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        distanceEngine = FastDistanceEngine(applicationContext)
        overlayHudController = OverlayHudController(this)
        TelemetryRepository.setAccessibilityServiceConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        val config = TelemetryRepository.tuningConfig.value

        // 1. Package Whitelist Filter (0mAh on irrelevant apps)
        val detectedPlatform = DeliveryPlatform.fromPackageName(packageName)
        if (detectedPlatform == null && !config.monitorAllDeliveryApps) {
            return
        }

        // Prevent scraping our own dashboard unless the in-app dispatch popup dialog is open
        val now = SystemClock.elapsedRealtime()
        if (now - lastProcessedTimestampMs < config.debounceWindowMs) {
            return
        }

        val rootNode = rootInActiveWindow ?: return
        val scrapedTexts = ArrayList<String>(48)
        collectVisibleTextNodesBounded(rootNode, scrapedTexts, maxNodes = 85)

        if (scrapedTexts.isEmpty()) return

        // If inside FarePulse itself, only trigger live scrape if the Simulated Dispatch Card marker is visible
        if (detectedPlatform == DeliveryPlatform.SIMULATOR) {
            val hasDispatchPopupMarker = scrapedTexts.any {
                it.contains("DISPATCH OFFER POPUP", ignoreCase = true) ||
                    it.contains("NEW DELIVERY REQUEST", ignoreCase = true)
            }
            if (!hasDispatchPopupMarker) return
        }

        lastProcessedTimestampMs = now
        TelemetryRepository.recordAccessibilityEventProcessed()

        val platformToAssign = detectedPlatform ?: DeliveryPlatform.UBER_EATS
        val parsedOrder = OrderScreenParser.parseAccessibilityNodes(
            rawTexts = scrapedTexts,
            platform = platformToAssign,
            defaultCurrency = config.currencySymbol
        ) ?: return

        // 2. Content Signature Deduplication: zero network/CPU wake if order card hasn't changed
        if (parsedOrder.contentSignature == lastProcessedOrderSignature) {
            TelemetryRepository.recordDuplicateFrameSkipped()
            return
        }
        lastProcessedOrderSignature = parsedOrder.contentSignature

        // 3. Asynchronous < 3-second (typically < 350ms) Route & Fare-Per-Km Calculation
        serviceScope.launch {
            val routeResult = distanceEngine.calculateRouteDistance(
                pickupAddress = parsedOrder.pickupAddress,
                dropoffAddress = parsedOrder.dropoffAddress,
                scrapedDistanceKm = parsedOrder.scrapedDistanceKm,
                config = config
            )
            val evaluated = distanceEngine.evaluateOrderTelemetry(
                parsed = parsedOrder,
                routeResult = routeResult,
                config = config
            )
            TelemetryRepository.publishEvaluatedOrder(evaluated)
            overlayHudController.showOrUpdateOverlay(
                order = evaluated,
                autoDismissSeconds = config.autoDismissOverlaySeconds,
                useAccessibilityWindowType = true
            )
        }
    }

    private fun collectVisibleTextNodesBounded(
        node: AccessibilityNodeInfo?,
        output: MutableList<String>,
        maxNodes: Int
    ) {
        if (node == null || output.size >= maxNodes) return

        val text = node.text?.toString()?.trim()
        if (!text.isNullOrEmpty() && text.length in 2..120) {
            output.add(text)
        } else {
            val desc = node.contentDescription?.toString()?.trim()
            if (!desc.isNullOrEmpty() && desc.length in 2..120) {
                output.add(desc)
            }
        }

        val childCount = node.childCount
        for (i in 0 until childCount) {
            if (output.size >= maxNodes) break
            val child = node.getChild(i) ?: continue
            collectVisibleTextNodesBounded(child, output, maxNodes)
        }
    }

    override fun onInterrupt() {
        TelemetryRepository.setAccessibilityServiceConnected(false)
    }

    override fun onDestroy() {
        TelemetryRepository.setAccessibilityServiceConnected(false)
        if (::overlayHudController.isInitialized) {
            overlayHudController.dismissOverlay()
        }
        serviceScope.cancel()
        super.onDestroy()
    }
}
