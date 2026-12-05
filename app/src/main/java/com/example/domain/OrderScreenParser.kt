package com.example.domain

import kotlin.math.roundToInt

/**
 * Pure Kotlin ultra-low-latency heuristic parser that extracts delivery order offer telemetry
 * (payout, currency, pickup point, drop-off point, distance, and duration) from
 * AccessibilityNodeInfo text trees across Uber Eats, DoorDash, Zomato, Swiggy, Instacart, and Glovo.
 *
 * Pre-compiled regexes guarantee sub-5ms execution without excessive heap allocation.
 */
object OrderScreenParser {

    // Matches currency payouts like "$14.50", "₹145", "€9.80", "£11.20", "RS. 120", "INR 165"
    private val PAYOUT_REGEX = Regex(
        """(?:([$€£₹]|Rs\.?|INR|USD|EUR)\s*([0-9]{1,4}(?:\.[0-9]{1,2})?))|(?:([0-9]{1,4}\.[0-9]{2})\s*([$€£₹]))""",
        RegexOption.IGNORE_CASE
    )

    // Matches distance strings like "4.2 km", "3.1 mi", "2.8 kilometers", "5.4 miles"
    private val DISTANCE_REGEX = Regex(
        """\b([0-9]{1,2}(?:\.[0-9]{1,2})?)\s*(km|kilometers?|mi|miles?)\b""",
        RegexOption.IGNORE_CASE
    )

    // Matches estimated time like "18 min", "24 mins", "15 minutes"
    private val DURATION_REGEX = Regex(
        """\b([0-9]{1,3})\s*(?:min|mins|minutes)\b""",
        RegexOption.IGNORE_CASE
    )

    private val PICKUP_MARKERS = listOf(
        "pickup:", "pick up:", "pickup from", "pick up at", "restaurant:",
        "store:", "merchant:", "collect from", "from:"
    )

    private val DROPOFF_MARKERS = listOf(
        "drop-off:", "dropoff:", "drop off:", "deliver to:", "delivery:",
        "customer:", "destination:", "to:"
    )

    private val ADDRESS_HINT_WORDS = listOf(
        "st", "street", "ave", "avenue", "rd", "road", "blvd", "boulevard",
        "dr", "drive", "ln", "lane", "way", "plaza", "pkwy", "sector", "block",
        "nagar", "marg", "main", "cross", "market", "tower", "heights", "mall",
        "square", "junction", "circle", "park", "bistro", "kitchen", "cafe",
        "grill", "pizza", "burger", "taco", "sushi", "bakery"
    )

    private val IGNORE_UI_NOISE = setOf(
        "accept", "decline", "reject", "tap to accept", "match", "exclusive",
        "includes expected tip", "guaranteed", "new order", "delivery request",
        "farepulse", "simulate live order popup", "scrape & calculate now"
    )

    /**
     * Parses a flat list of visible text labels scraped from an Accessibility window tree.
     * Returns null if the screen does not contain recognizable order dispatch signals.
     */
    fun parseAccessibilityNodes(
        rawTexts: List<String>,
        platform: DeliveryPlatform = DeliveryPlatform.LOADSHARE,
        defaultCurrency: String = "₹"
    ): ParsedScreenOrder? {
        val cleaned = rawTexts
            .flatMap { it.lines() }
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()

        if (cleaned.isEmpty()) return null

        var bestPayout = 0.0
        var detectedCurrency = defaultCurrency
        var scrapedDistanceKm: Double? = null
        var estimatedMinutes: Int? = null
        var pickupAddress: String? = null
        var dropoffAddress: String? = null

        val candidateLocations = mutableListOf<String>()

        for (index in cleaned.indices) {
            val line = cleaned[index]
            val lower = line.lowercase()

            // 1. Extract largest plausible payout offer on screen (ignore "/km" rate badges)
            if (!lower.contains("/km") && !lower.contains("/mi") && !lower.contains("per km")) {
                PAYOUT_REGEX.findAll(line).forEach { match ->
                    val sym1 = match.groups[1]?.value
                    val val1 = match.groups[2]?.value?.toDoubleOrNull()
                    val val2 = match.groups[3]?.value?.toDoubleOrNull()
                    val sym2 = match.groups[4]?.value

                    val amount = val1 ?: val2 ?: 0.0
                    val symbol = normalizeCurrency(sym1 ?: sym2 ?: defaultCurrency)
                    if (amount in 1.5..2500.0 && amount > bestPayout) {
                        bestPayout = amount
                        detectedCurrency = symbol
                    }
                }
            }

            // 2. Extract distance if present on dispatch card
            if (scrapedDistanceKm == null && !lower.contains("/km")) {
                DISTANCE_REGEX.find(line)?.let { match ->
                    val rawVal = match.groupValues[1].toDoubleOrNull()
                    val unit = match.groupValues[2].lowercase()
                    if (rawVal != null && rawVal in 0.2..120.0) {
                        scrapedDistanceKm = if (unit.startsWith("mi")) {
                            ((rawVal * 1.60934) * 100.0).roundToInt() / 100.0
                        } else {
                            rawVal
                        }
                    }
                }
            }

            // 3. Extract duration
            if (estimatedMinutes == null) {
                DURATION_REGEX.find(line)?.let { match ->
                    val mins = match.groupValues[1].toIntOrNull()
                    if (mins != null && mins in 2..180) {
                        estimatedMinutes = mins
                    }
                }
            }

            // 4. Explicit pickup / dropoff prefixes
            val matchedPickupPrefix = PICKUP_MARKERS.firstOrNull { lower.startsWith(it) }
            if (matchedPickupPrefix != null) {
                val remainder = line.substring(matchedPickupPrefix.length).trim()
                if (remainder.length >= 3) {
                    pickupAddress = remainder
                } else if (index + 1 < cleaned.size) {
                    pickupAddress = cleaned[index + 1]
                }
                continue
            }

            val matchedDropoffPrefix = DROPOFF_MARKERS.firstOrNull { lower.startsWith(it) }
            if (matchedDropoffPrefix != null) {
                val remainder = line.substring(matchedDropoffPrefix.length).trim()
                if (remainder.length >= 3) {
                    dropoffAddress = remainder
                } else if (index + 1 < cleaned.size) {
                    dropoffAddress = cleaned[index + 1]
                }
                continue
            }

            // 5. Check if line is a standalone marker like "PICKUP" or "DROP-OFF"
            if (lower in listOf("pickup", "pick up", "restaurant", "collect from")) {
                if (index + 1 < cleaned.size && pickupAddress == null) {
                    pickupAddress = cleaned[index + 1]
                }
                continue
            }
            if (lower in listOf("drop-off", "dropoff", "drop off", "deliver to", "destination", "customer")) {
                if (index + 1 < cleaned.size && dropoffAddress == null) {
                    dropoffAddress = cleaned[index + 1]
                }
                continue
            }

            // 6. Collect plausible address / merchant lines
            if (isPlausibleLocationLine(line, lower)) {
                candidateLocations.add(line)
            }
        }

        // Fill in pickup or dropoff from candidate locations if explicit markers weren't used
        if (pickupAddress.isNullOrBlank() && candidateLocations.isNotEmpty()) {
            pickupAddress = candidateLocations.first()
        }
        if (dropoffAddress.isNullOrBlank() && candidateLocations.size >= 2) {
            dropoffAddress = candidateLocations.firstOrNull { it != pickupAddress }
        }

        // Require a valid payout and at least either two locations or a scraped distance
        if (bestPayout <= 0.0) return null
        if (pickupAddress.isNullOrBlank() && dropoffAddress.isNullOrBlank() && scrapedDistanceKm == null) {
            return null
        }

        val finalPickup = pickupAddress ?: "Merchant Hub (Sector Central)"
        val finalDropoff = dropoffAddress ?: "Customer Drop-off Zone"

        val resolvedPlatform = DeliveryPlatform.detectPartnerFromScrapedText(cleaned, platform)
        val signature = "${resolvedPlatform.name}|$bestPayout|$finalPickup|$finalDropoff|${scrapedDistanceKm ?: 0.0}".hashCode()

        return ParsedScreenOrder(
            platform = resolvedPlatform,
            rawPayoutAmount = bestPayout,
            currencySymbol = detectedCurrency,
            pickupAddress = finalPickup,
            dropoffAddress = finalDropoff,
            scrapedDistanceKm = scrapedDistanceKm,
            estimatedMinutes = estimatedMinutes,
            rawNodeDump = cleaned.take(14),
            contentSignature = signature
        )
    }

    private fun isPlausibleLocationLine(line: String, lower: String): Boolean {
        if (line.length !in 5..85) return false
        if (IGNORE_UI_NOISE.any { lower == it || lower.contains(it) }) return false
        if (PAYOUT_REGEX.containsMatchIn(line) && line.length < 14) return false

        val hasNumberAndRoad = line.any { it.isDigit() } && line.any { it.isLetter() } && line.contains(" ")
        val hasAddressHint = ADDRESS_HINT_WORDS.any { word ->
            Regex("""\b$word\b""", RegexOption.IGNORE_CASE).containsMatchIn(lower)
        }
        val hasCommaFormat = line.contains(",") && line.count { it.isLetter() } >= 5
        return hasAddressHint || hasCommaFormat || hasNumberAndRoad
    }

    private fun normalizeCurrency(raw: String): String {
        return when (raw.uppercase().trim()) {
            "RS", "RS.", "INR", "₹" -> "₹"
            "USD", "$" -> "$"
            "EUR", "€" -> "€"
            "GBP", "£" -> "£"
            else -> raw
        }
    }
}
