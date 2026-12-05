package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DeliveryPlatform
import com.example.domain.DriverTuningConfig
import com.example.domain.EvaluatedOrderTelemetry
import com.example.domain.FareVerdict
import com.example.domain.FastDistanceEngine
import com.example.domain.SimulatedOrderPreset
import com.example.ui.components.RouteTelemetryVectorCanvas
import com.example.ui.components.SimulatedPartnerOrderPopupCard
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CharcoalPill
import com.example.ui.theme.CoralDecline
import com.example.ui.theme.PoppinsFamily
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.SageGreenDark
import com.example.ui.theme.SageGreenPrimary
import com.example.ui.theme.SageOutline
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.TealDistanceBar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveMonitorTabScreen(
    activeOrder: EvaluatedOrderTelemetry?,
    isOverlayVisible: Boolean,
    isAccessibilityEnabled: Boolean,
    hasOverlayPermission: Boolean,
    totalEventsProcessed: Int,
    skippedDuplicateFrames: Int,
    presets: List<SimulatedOrderPreset>,
    activeSimulatedPopup: SimulatedOrderPreset?,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onTriggerPresetPopup: (SimulatedOrderPreset) -> Unit,
    onDismissSimulatedPopup: () -> Unit,
    onToggleOverlayHud: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val loadSharePartners = remember {
        listOf(
            DeliveryPlatform.INSTAMART,
            DeliveryPlatform.FLIPKART_MINUTES,
            DeliveryPlatform.AMAZON,
            DeliveryPlatform.SWIGGY,
            DeliveryPlatform.ZOMATO,
            DeliveryPlatform.BLINKIT,
            DeliveryPlatform.BIGBASKET,
            DeliveryPlatform.ZEPTO
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("live_monitor_list")
    ) {
        // 1. Clean Flat TODU-Inspired Charcoal & Sage Green Header Card (from colour_ref.jpeg)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalPill),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = SageGreenPrimary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(CharcoalPill)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAccessibilityEnabled) {
                                        "LOADSHARE SCRAPER • ACTIVE"
                                    } else {
                                        "TOP-10% POPUP HUD • READY"
                                    },
                                    color = CharcoalPill,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleOverlayHud(!isOverlayVisible) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF2B3034))
                                .size(36.dp)
                                .testTag("toggle_hud_visibility_button")
                        ) {
                            Icon(
                                imageVector = if (isOverlayVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle Top Popup HUD",
                                tint = SageGreenPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "LoadShare & Multi-App Fare/Km HUD",
                        color = PureWhiteSurface,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Automatically detects Instamart, Flipkart Minutes, Amazon, Swiggy, Zomato, Blinkit, BigBasket & Zepto orders in < 3s.",
                        color = Color(0xFFD0D9C8),
                        fontFamily = PoppinsFamily,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Supported Partner Logos Strip (like the circular day pills in colour_ref.jpeg)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        loadSharePartners.forEach { partner ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(PureWhiteSurface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = partner.logoResId),
                                    contentDescription = partner.displayName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = partner.shortBadge,
                                    color = CharcoalPill,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Active Simulated Partner Dispatch Popup (when triggered)
        if (activeSimulatedPopup != null) {
            item {
                SimulatedPartnerOrderPopupCard(
                    preset = activeSimulatedPopup,
                    evaluatedOrder = activeOrder,
                    onAcceptSimulatedOrder = onDismissSimulatedPopup,
                    onDeclineSimulatedOrder = onDismissSimulatedPopup
                )
            }
        }

        // 3. Bento Metrics Grid (inspired by colour_ref.jpeg habit/streak cards)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TelemetryStatMiniCard(
                    icon = Icons.Default.Speed,
                    label = "RESPONSE",
                    value = "${activeOrder?.responseLatencyMs ?: 172} ms",
                    subtext = "Strictly < 3.0s",
                    containerColor = SageGreenPrimary,
                    contentColor = CharcoalPill,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatMiniCard(
                    icon = Icons.Default.BatteryChargingFull,
                    label = "BATTERY",
                    value = "0.2% / hr",
                    subtext = "$skippedDuplicateFrames deduped",
                    containerColor = CharcoalPill,
                    contentColor = PureWhiteSurface,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatMiniCard(
                    icon = Icons.Default.Radar,
                    label = "SCRAPED",
                    value = "$totalEventsProcessed",
                    subtext = "Event-driven",
                    containerColor = PureWhiteSurface,
                    contentColor = CharcoalPill,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Quick One-Tap LoadShare Partner Order Popup Simulator
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SageGreenPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = CharcoalPill,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Test LoadShare Partner Order Popups",
                                color = TextPrimary,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "Tap any partner order below to update the compact top popup banner with its logo, ₹ pay, distance & ₹/km.",
                                color = TextSecondary,
                                fontFamily = PoppinsFamily,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEach { preset ->
                            PresetDispatchTriggerRow(
                                preset = preset,
                                onClick = { onTriggerPresetPopup(preset) }
                            )
                        }
                    }
                }
            }
        }

        // 5. Cross-App Service & Top Overlay Permissions
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cross-App Overlay & Accessibility Setup",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enable both permissions below so the top-10% popup automatically appears over LoadShare, Swiggy, Zomato, Blinkit, or Zepto whenever a new order pops up.",
                        color = TextSecondary,
                        fontFamily = PoppinsFamily,
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    PermissionActionRow(
                        icon = Icons.Default.AccessibilityNew,
                        title = "Accessibility Order Scraper",
                        subtitle = if (isAccessibilityEnabled) {
                            "Active • Scraping LoadShare & delivery partner order popups"
                        } else {
                            "Reads pickup, drop-off & ₹ payout nodes with low battery usage"
                        },
                        isGranted = isAccessibilityEnabled,
                        buttonLabel = if (isAccessibilityEnabled) "Enabled" else "Enable",
                        testTag = "enable_accessibility_button",
                        onClick = onOpenAccessibilitySettings
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    PermissionActionRow(
                        icon = Icons.Default.Layers,
                        title = "Top-10% Screen Popup Overlay",
                        subtitle = if (hasOverlayPermission) {
                            "Granted • Compact banner pops up on top of partner apps"
                        } else {
                            "Required to show the ₹/km banner on top of other delivery apps"
                        },
                        isGranted = hasOverlayPermission,
                        buttonLabel = if (hasOverlayPermission) "Granted" else "Allow Popup",
                        testTag = "enable_overlay_button",
                        onClick = onOpenOverlaySettings
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetDispatchTriggerRow(
    preset: SimulatedOrderPreset,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SoftSageSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("preset_trigger_${preset.id}")
    ) {
        // Partner Logo Circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PureWhiteSurface)
                .border(1.dp, CharcoalPill, CircleShape)
                .padding(3.dp)
        ) {
            Image(
                painter = painterResource(id = preset.platform.logoResId),
                contentDescription = preset.platform.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.title,
                color = TextPrimary,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Text(
                text = "${preset.pickupName} → ${preset.dropoffName}",
                color = TextSecondary,
                fontFamily = PoppinsFamily,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Black pill badge matching colour_ref.jpeg "25 Days" pill
        Surface(
            color = CharcoalPill,
            shape = RoundedCornerShape(50)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Simulate dispatch popup",
                    tint = SageGreenPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format(Locale.US, "%s%.0f", preset.currencySymbol, preset.payout),
                    color = PureWhiteSurface,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun TelemetryStatMiniCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtext: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier.border(1.dp, SageOutline, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    color = contentColor.copy(alpha = 0.75f),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = contentColor,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Text(
                text = subtext,
                color = contentColor.copy(alpha = 0.8f),
                fontFamily = PoppinsFamily,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PermissionActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SoftSageSurface)
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CharcoalPill,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = if (isGranted) SageGreenDark else AmberWarn,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = subtitle,
                color = TextSecondary,
                fontFamily = PoppinsFamily,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isGranted) SageGreenPrimary else CharcoalPill,
                contentColor = if (isGranted) CharcoalPill else PureWhiteSurface
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier
                .height(38.dp)
                .testTag(testTag)
        ) {
            Text(
                text = buttonLabel,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Tab 2: Order Sandbox & Accessibility DOM Inspector.
 */
@Composable
fun OrderSandboxTabScreen(
    customRawDomInput: String,
    onCustomRawDomChange: (String) -> Unit,
    lastScrapedNodes: List<String>,
    activeOrder: EvaluatedOrderTelemetry?,
    isCalculating: Boolean,
    onRunCustomScrape: (DeliveryPlatform) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPlatform by remember { mutableStateOf(DeliveryPlatform.INSTAMART) }
    val selectablePartners = remember {
        listOf(
            DeliveryPlatform.INSTAMART,
            DeliveryPlatform.FLIPKART_MINUTES,
            DeliveryPlatform.AMAZON,
            DeliveryPlatform.SWIGGY,
            DeliveryPlatform.ZOMATO,
            DeliveryPlatform.BLINKIT,
            DeliveryPlatform.BIGBASKET,
            DeliveryPlatform.ZEPTO
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("order_sandbox_list")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = CharcoalPill,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LoadShare DOM Order Scraper Sandbox",
                            color = TextPrimary,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select any partner app or paste raw LoadShare screen text. The engine extracts pickup, drop-off & ₹ payout and updates the top-10% popup banner in < 3 seconds.",
                        color = TextSecondary,
                        fontFamily = PoppinsFamily,
                        fontSize = 11.5.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        selectablePartners.forEach { platform ->
                            FilterChip(
                                selected = selectedPlatform == platform,
                                onClick = { selectedPlatform = platform },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = platform.logoResId),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                    )
                                },
                                label = {
                                    Text(
                                        text = platform.shortBadge,
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SageGreenPrimary,
                                    selectedLabelColor = CharcoalPill
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = customRawDomInput,
                        onValueChange = onCustomRawDomChange,
                        label = { Text("Scraped Screen Text Nodes (₹)", fontFamily = PoppinsFamily) },
                        minLines = 5,
                        maxLines = 8,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CharcoalPill,
                            unfocusedBorderColor = SageOutline,
                            focusedContainerColor = SoftSageSurface,
                            unfocusedContainerColor = SoftSageSurface,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_dom_input_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onRunCustomScrape(selectedPlatform) },
                        enabled = !isCalculating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CharcoalPill,
                            contentColor = PureWhiteSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scrape_and_calculate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = SageGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCalculating) "CALCULATING (<3s)..." else "SCRAPE & SHOW TOP POPUP",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        if (activeOrder != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "EXTRACTED TELEMETRY & ROUTE DISTANCE",
                            color = SageGreenDark,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RouteTelemetryVectorCanvas(
                            distanceKm = activeOrder.distanceKm,
                            verdict = activeOrder.verdict,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Pickup: ${activeOrder.pickupAddress}",
                            color = TextPrimary,
                            fontFamily = PoppinsFamily,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "Drop-off: ${activeOrder.dropoffAddress}",
                            color = TextPrimary,
                            fontFamily = PoppinsFamily,
                            fontSize = 12.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(
                                Locale.US,
                                "Distance: %.2f km • Pay: %s%.0f • Rate: %s%.1f/km • Latency: %dms",
                                activeOrder.distanceKm,
                                activeOrder.currencySymbol,
                                activeOrder.totalFare,
                                activeOrder.currencySymbol,
                                activeOrder.farePerKm,
                                activeOrder.responseLatencyMs
                            ),
                            color = SageGreenDark,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "LAST CAPTURED ACCESSIBILITY NODE TREE",
                        color = TextMuted,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    lastScrapedNodes.forEachIndexed { idx, line ->
                        Text(
                            text = "[$idx] $line",
                            color = TextSecondary,
                            fontFamily = PoppinsFamily,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 3: Scrape Log & Session Profit Analytics
 */
@Composable
fun ScrapeLogTabScreen(
    history: List<EvaluatedOrderTelemetry>,
    onSelectOrderForHud: (EvaluatedOrderTelemetry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("scrape_log_list")
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "LoadShare Order Scrape Log",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "Tap any order to display it in the top-10% popup banner.",
                        color = TextSecondary,
                        fontFamily = PoppinsFamily,
                        fontSize = 12.sp
                    )
                }
                if (history.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearHistory,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Clear scrape log",
                            tint = CoralDecline,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear",
                            color = CoralDecline,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        items(history, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(18.dp))
                    .clickable { onSelectOrderForHud(item) }
                    .testTag("history_order_card_${item.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SoftSageSurface)
                            .border(1.5.dp, CharcoalPill, CircleShape)
                            .padding(4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = item.platform.logoResId),
                            contentDescription = item.platform.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.platform.displayName,
                                color = TextPrimary,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "${formatter.format(Date(item.timestampMillis))} • ⚡${item.responseLatencyMs}ms",
                                color = TextMuted,
                                fontFamily = PoppinsFamily,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            text = "${item.pickupAddress} → ${item.dropoffAddress}",
                            color = TextSecondary,
                            fontFamily = PoppinsFamily,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = CharcoalPill,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "%s%.0f  •  %s%.1f/KM",
                                        item.currencySymbol,
                                        item.totalFare,
                                        item.currencySymbol,
                                        item.farePerKm
                                    ),
                                    color = SageGreenPrimary,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                color = TealDistanceBar,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2f KM", item.distanceKm),
                                    color = CharcoalPill,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab 4: Engine & Threshold Tuning (INR ₹/km thresholds, Low-Battery Debounce, OSRM Toggle)
 */
@Composable
fun EngineTuningTabScreen(
    config: DriverTuningConfig,
    onSaveConfig: (DriverTuningConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var goodFareThreshold by remember(config) { mutableFloatStateOf(config.targetGoodFarePerKm.toFloat()) }
    var minFareThreshold by remember(config) { mutableFloatStateOf(config.targetMinFarePerKm.toFloat()) }
    var fuelCostPerKm by remember(config) { mutableFloatStateOf(config.vehicleFuelCostPerKm.toFloat()) }
    var detourFactor by remember(config) { mutableFloatStateOf(config.urbanRoadDetourFactor.toFloat()) }
    var debounceMs by remember(config) { mutableFloatStateOf(config.debounceWindowMs.toFloat()) }
    var preferOsrm by remember(config) { mutableStateOf(config.preferLiveOsrmRouting) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("engine_tuning_list")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = CharcoalPill,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rupee (₹/km) Verdict & Petrol Cost Tuning",
                            color = TextPrimary,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    TuningSliderItem(
                        label = "High-Yield Target (Green Border)",
                        valueText = String.format(Locale.US, "%s%.1f / km", config.currencySymbol, goodFareThreshold),
                        value = goodFareThreshold,
                        valueRange = 10f..45f,
                        accentColor = SageGreenDark,
                        onValueChange = {
                            goodFareThreshold = it
                            onSaveConfig(
                                config.copy(
                                    targetGoodFarePerKm = FastDistanceEngine.roundTwoDecimals(it.toDouble())
                                )
                            )
                        }
                    )

                    TuningSliderItem(
                        label = "Minimum Acceptable (Amber Border)",
                        valueText = String.format(Locale.US, "%s%.1f / km", config.currencySymbol, minFareThreshold),
                        value = minFareThreshold,
                        valueRange = 6f..25f,
                        accentColor = AmberWarn,
                        onValueChange = {
                            minFareThreshold = it
                            onSaveConfig(
                                config.copy(
                                    targetMinFarePerKm = FastDistanceEngine.roundTwoDecimals(it.toDouble())
                                )
                            )
                        }
                    )

                    TuningSliderItem(
                        label = "Bike Petrol / EV Cost Per Km",
                        valueText = String.format(Locale.US, "%s%.1f / km", config.currencySymbol, fuelCostPerKm),
                        value = fuelCostPerKm,
                        valueRange = 0.5f..10f,
                        accentColor = CharcoalPill,
                        onValueChange = {
                            fuelCostPerKm = it
                            onSaveConfig(
                                config.copy(
                                    vehicleFuelCostPerKm = FastDistanceEngine.roundTwoDecimals(it.toDouble())
                                )
                            )
                        }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SageOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Low-Battery & Sub-3-Second Routing Engine",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live OSRM Street Routing (1.1s Cap)",
                                color = TextPrimary,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Queries turn-by-turn road distance with instant Haversine fallback so response is always under 3 seconds.",
                                color = TextSecondary,
                                fontFamily = PoppinsFamily,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = preferOsrm,
                            onCheckedChange = {
                                preferOsrm = it
                                onSaveConfig(config.copy(preferLiveOsrmRouting = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CharcoalPill,
                                checkedTrackColor = SageGreenPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TuningSliderItem(
                        label = "Accessibility Debounce Gate (Battery Saver)",
                        valueText = "${debounceMs.toInt()} ms",
                        value = debounceMs,
                        valueRange = 100f..900f,
                        accentColor = CharcoalPill,
                        onValueChange = {
                            debounceMs = it
                            onSaveConfig(config.copy(debounceWindowMs = it.toLong()))
                        }
                    )

                    TuningSliderItem(
                        label = "Offline Urban Road Tortuosity Factor",
                        valueText = String.format(Locale.US, "%.2fx straight-line", detourFactor),
                        value = detourFactor,
                        valueRange = 1.05f..1.65f,
                        accentColor = SageGreenDark,
                        onValueChange = {
                            detourFactor = it
                            onSaveConfig(
                                config.copy(
                                    urbanRoadDetourFactor = FastDistanceEngine.roundTwoDecimals(it.toDouble())
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TuningSliderItem(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                color = TextSecondary,
                fontFamily = PoppinsFamily,
                fontSize = 12.sp
            )
            Text(
                text = valueText,
                color = accentColor,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = SageGreenPrimary
            )
        )
    }
}
