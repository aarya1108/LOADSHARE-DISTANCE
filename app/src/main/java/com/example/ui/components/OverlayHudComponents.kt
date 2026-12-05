package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.EvaluatedOrderTelemetry
import com.example.domain.FareVerdict
import com.example.domain.SimulatedOrderPreset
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Compact Top-of-Screen (< 10% screen height, max ~84dp) Draggable Popup Overlay Banner
 * faithfully implementing the user's wireframe PNG (`RS__99-_-_1607648e.png`) and light palette:
 * - Left: Circular Partner App Logo Badge (Instamart, Flipkart Minutes, Amazon, Swiggy, Zomato, Blinkit, BigBasket, Zepto)
 * - Right Top: Bold Total Pay (`₹99`) + `₹34.7/KM (AMOUNT PER KM)`
 * - Right Middle: Teal capsule (`#7BC4C4`) with `2.85 KM DISTANCE`
 * - Bottom Row: `PICKUP LOCATION` ━━━▶ `DROP LOCATION`
 */
@Composable
fun DraggableHudOverlayBanner(
    order: EvaluatedOrderTelemetry?,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(
        visible = visible && order != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .testTag("floating_hud_overlay_card")
    ) {
        if (order == null) return@AnimatedVisibility

        val borderAccent = when (order.verdict) {
            FareVerdict.HIGH_YIELD -> SageGreenPrimary
            FareVerdict.BORDERLINE -> AmberWarn
            FareVerdict.LOW_YIELD -> CoralDecline
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFD8DDD5) // Clean light neutral grey-sage matching the provided PNG
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 88.dp) // Strictly < 10% of screen height
                .border(1.5.dp, borderAccent, RoundedCornerShape(20.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                // Top Row: [Circular Partner App Logo] + [ ₹99  AMOUNT PER KM / Teal Distance Bar ]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Double-ringed circular Logo of App badge matching PNG
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PureWhiteSurface)
                            .border(2.dp, CharcoalPill, CircleShape)
                            .padding(4.dp)
                            .testTag("hud_partner_logo_badge")
                    ) {
                        Image(
                            painter = painterResource(id = order.platform.logoResId),
                            contentDescription = "${order.platform.displayName} logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Right column: ₹99 + AMOUNT PER KM + Teal DISTANCE IN KM pill
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val formattedPay = if (order.totalFare % 1.0 == 0.0) {
                                String.format(Locale.US, "%s%.0f", order.currencySymbol, order.totalFare)
                            } else {
                                String.format(Locale.US, "%s%.2f", order.currencySymbol, order.totalFare)
                            }
                            Text(
                                text = formattedPay,
                                color = CharcoalPill,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%s%.1f / KM",
                                    order.currencySymbol,
                                    order.farePerKm
                                ),
                                color = CharcoalPill,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier
                                    .padding(bottom = 1.dp)
                                    .testTag("hud_fare_per_km_value")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = order.platform.shortBadge.uppercase(),
                                color = SageGreenDark,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                modifier = Modifier.padding(end = 4.dp, bottom = 2.dp)
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(20.dp)
                                    .testTag("dismiss_hud_overlay_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss overlay HUD",
                                    tint = CharcoalPill,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Teal capsule bar: DISTANCE IN KM (#7BC4C4 from PNG)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TealDistanceBar)
                        ) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.2f KM DISTANCE  •  ⚡%dms",
                                    order.distanceKm,
                                    order.responseLatencyMs
                                ),
                                color = CharcoalPill,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Row: PICKUP LOCATION ━━━▶ DROP LOCATION
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = order.pickupAddress.uppercase(),
                        color = CharcoalPill,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )

                    // Thick horizontal vector arrow matching PNG
                    Canvas(
                        modifier = Modifier
                            .width(68.dp)
                            .height(12.dp)
                            .padding(horizontal = 6.dp)
                    ) {
                        val cy = size.height / 2f
                        drawLine(
                            color = Color(0xFFC5CFD6),
                            start = Offset(0f, cy),
                            end = Offset(size.width - 8f, cy),
                            strokeWidth = 6f,
                            cap = StrokeCap.Butt
                        )
                        val arrowHead = Path().apply {
                            moveTo(size.width, cy)
                            lineTo(size.width - 10f, 1f)
                            lineTo(size.width - 10f, size.height - 1f)
                            close()
                        }
                        drawPath(arrowHead, color = Color(0xFFC5CFD6))
                    }

                    Text(
                        text = order.dropoffAddress.uppercase(),
                        color = CharcoalPill,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Simulated LoadShare Incoming Order Popup Card.
 */
@Composable
fun SimulatedPartnerOrderPopupCard(
    preset: SimulatedOrderPreset,
    evaluatedOrder: EvaluatedOrderTelemetry?,
    onAcceptSimulatedOrder: () -> Unit,
    onDeclineSimulatedOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, SageGreenPrimary, RoundedCornerShape(22.dp))
            .testTag("simulated_partner_popup_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = preset.platform.logoResId),
                        contentDescription = preset.platform.displayName,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LOADSHARE • ${preset.platform.displayName.uppercase()}",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
                Surface(
                    color = CharcoalPill,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "LIVE SCRAPED",
                        color = SageGreenPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = String.format(Locale.US, "%s%.0f", preset.currencySymbol, preset.payout),
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                    Text(
                        text = "Est. ${preset.expectedMinutes} mins • LoadShare Dispatch",
                        color = TextSecondary,
                        fontFamily = PoppinsFamily,
                        fontSize = 12.sp
                    )
                }

                if (evaluatedOrder != null) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(CharcoalPill)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "POPUP RATE",
                            color = SageGreenPrimary,
                            fontFamily = PoppinsFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%s%.1f / km",
                                evaluatedOrder.currencySymbol,
                                evaluatedOrder.farePerKm
                            ),
                            color = PureWhiteSurface,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.2f km • %dms",
                                evaluatedOrder.distanceKm,
                                evaluatedOrder.responseLatencyMs
                            ),
                            color = SageGreenPrimary,
                            fontFamily = PoppinsFamily,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            RouteTelemetryVectorCanvas(
                distanceKm = evaluatedOrder?.distanceKm ?: 2.85,
                verdict = evaluatedOrder?.verdict ?: FareVerdict.HIGH_YIELD,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftSageSurface)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "Pickup Point",
                        tint = CharcoalPill,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PICKUP: ${preset.pickupAddress}",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Drop-off Point",
                        tint = SageGreenDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DROP-OFF: ${preset.dropoffAddress}",
                        color = TextPrimary,
                        fontFamily = PoppinsFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDeclineSimulatedOrder,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("decline_simulated_order_button")
                ) {
                    Text(
                        text = "Skip Order",
                        color = CoralDecline,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onAcceptSimulatedOrder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CharcoalPill,
                        contentColor = PureWhiteSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("accept_simulated_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = SageGreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Accept Order",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RouteTelemetryVectorCanvas(
    distanceKm: Double,
    verdict: FareVerdict,
    modifier: Modifier = Modifier
) {
    val lineColor = when (verdict) {
        FareVerdict.HIGH_YIELD -> SageGreenDark
        FareVerdict.BORDERLINE -> AmberWarn
        FareVerdict.LOW_YIELD -> CoralDecline
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SoftSageSurface)
            .border(1.dp, SageOutline, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            val startX = 16f
            val endX = size.width - 16f
            val centerY = size.height / 2f

            drawLine(
                color = lineColor,
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
            )

            drawCircle(
                color = CharcoalPill,
                radius = 7f,
                center = Offset(startX, centerY)
            )

            drawCircle(
                color = lineColor,
                radius = 7f,
                center = Offset(endX, centerY)
            )
        }

        Surface(
            color = CharcoalPill,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = String.format(Locale.US, "%.2f KM ROUTE", distanceKm),
                color = PureWhiteSurface,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}
