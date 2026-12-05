package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.TelemetryRepository
import com.example.domain.EvaluatedOrderTelemetry
import java.util.Locale

/**
 * Compact Top-of-Screen (< 10% screen height, ~82dp) Cross-App Visual Popup Overlay
 * matching the user's exact wireframe PNG (`RS__99-_-_1607648e.png`) and Poppins font:
 *
 * - Top Row:
 *   - Left: Circular Partner App Logo Badge (Instamart, Flipkart Minutes, Amazon, Swiggy, Zomato, Blinkit, BigBasket, Zepto, LoadShare)
 *   - Right Column:
 *     - Big Total Pay (`₹99`) alongside `₹34.7/KM` (Amount Per Km)
 *     - Teal Pill Bar (`#7BC4C4`) showing `2.85 KM DISTANCE`
 * - Bottom Row:
 *   - `PICKUP LOCATION` ➔ thick arrow ➔ `DROP LOCATION`
 */
class OverlayHudController(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var rootView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var ivAppLogo: ImageView? = null
    private var tvTotalPay: TextView? = null
    private var tvAmountPerKm: TextView? = null
    private var tvDistancePill: TextView? = null
    private var tvPickupLocation: TextView? = null
    private var tvDropLocation: TextView? = null

    private val poppinsTypeface: Typeface by lazy {
        try {
            ResourcesCompat.getFont(context, R.font.poppins) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    private val autoDismissRunnable = Runnable {
        dismissOverlay()
    }

    fun canDrawSystemOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun showOrUpdateOverlay(
        order: EvaluatedOrderTelemetry,
        autoDismissSeconds: Int = 15,
        useAccessibilityWindowType: Boolean = false
    ) {
        mainHandler.post {
            TelemetryRepository.setOverlayVisible(true)
            val canDraw = canDrawSystemOverlays() || useAccessibilityWindowType
            if (!canDraw) {
                return@post
            }

            try {
                if (rootView == null) {
                    createAndAttachWindow(useAccessibilityWindowType)
                }
                bindOrderToViews(order)

                mainHandler.removeCallbacks(autoDismissRunnable)
                if (autoDismissSeconds > 0) {
                    mainHandler.postDelayed(autoDismissRunnable, autoDismissSeconds * 1000L)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun dismissOverlay() {
        mainHandler.post {
            mainHandler.removeCallbacks(autoDismissRunnable)
            TelemetryRepository.setOverlayVisible(false)
            val currentView = rootView ?: return@post
            try {
                windowManager.removeViewImmediate(currentView)
            } catch (_: Exception) {
            } finally {
                rootView = null
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createAndAttachWindow(useAccessibilityWindowType: Boolean) {
        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        // Outer rounded banner container covering < 10% at top of screen (~82dp tall)
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                // Clean warm neutral card surface matching the provided PNG & light theme
                setColor(Color.parseColor("#F5D8DDD5"))
                setStroke(dp(1), Color.parseColor("#9AC847"))
            }
            elevation = dp(10).toFloat()
        }

        // Top section: [Circular App Logo] + [ ₹99  AMOUNT PER KM / Teal Distance Pill ] + [Close X]
        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logoFrame = FrameLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                marginEnd = dp(10)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
                setStroke(dp(2), Color.parseColor("#1A1D1F"))
            }
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        val logoImage = ImageView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        ivAppLogo = logoImage
        logoFrame.addView(logoImage)

        // Right column inside topRow
        val rightMetricsCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        // Price + Amount Per Km row
        val payRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
        }

        val totalPayView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1D1F"))
            includeFontPadding = false
        }
        tvTotalPay = totalPayView

        val amountPerKmView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1D1F"))
            setPadding(dp(8), 0, 0, dp(2))
            includeFontPadding = false
        }
        tvAmountPerKm = amountPerKmView

        val spacer = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(1), 1f)
        }

        val closeBtn = TextView(context).apply {
            text = "✕"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#4A5347"))
            setPadding(dp(6), 0, dp(2), dp(2))
            setOnClickListener { dismissOverlay() }
        }

        payRow.addView(totalPayView)
        payRow.addView(amountPerKmView)
        payRow.addView(spacer)
        payRow.addView(closeBtn)

        // Teal Distance in KM Bar (#7BC4C4 from PNG)
        val distancePillView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1D1F"))
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(2), dp(10), dp(2))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#7BC4C4"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(2)
            }
        }
        tvDistancePill = distancePillView

        rightMetricsCol.addView(payRow)
        rightMetricsCol.addView(distancePillView)

        topRow.addView(logoFrame)
        topRow.addView(rightMetricsCol)

        // Bottom Row: PICKUP LOCATION ━━━▶ DROP LOCATION
        val bottomRouteRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(5)
            }
        }

        val pickupView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1D1F"))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        tvPickupLocation = pickupView

        val arrowView = TextView(context).apply {
            text = "  ━━━▶  "
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#5C6B73"))
        }

        val dropView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTypeface(poppinsTypeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1D1F"))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.START
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        tvDropLocation = dropView

        bottomRouteRow.addView(pickupView)
        bottomRouteRow.addView(arrowView)
        bottomRouteRow.addView(dropView)

        container.addView(topRow)
        container.addView(bottomRouteRow)

        val windowType = when {
            useAccessibilityWindowType && !canDrawSystemOverlays() ->
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ->
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else ->
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
        }

        val overlayWidth = (displayMetrics.widthPixels * 0.94).toInt()
        val params = WindowManager.LayoutParams(
            overlayWidth,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(34)
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        container.setOnTouchListener { _, event ->
            val currentParams = layoutParams ?: return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = currentParams.x
                    initialY = currentParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    currentParams.x = initialX + (event.rawX - initialTouchX).toInt()
                    currentParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    try {
                        windowManager.updateViewLayout(container, currentParams)
                    } catch (_: Exception) {
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(container, params)
        rootView = container
        layoutParams = params
    }

    private fun bindOrderToViews(order: EvaluatedOrderTelemetry) {
        ivAppLogo?.setImageResource(order.platform.logoResId)

        val formattedTotal = if (order.totalFare % 1.0 == 0.0) {
            String.format(Locale.US, "%s%.0f", order.currencySymbol, order.totalFare)
        } else {
            String.format(Locale.US, "%s%.2f", order.currencySymbol, order.totalFare)
        }
        tvTotalPay?.text = formattedTotal

        tvAmountPerKm?.text = String.format(
            Locale.US,
            "%s%.1f / KM  (%s)",
            order.currencySymbol,
            order.farePerKm,
            order.platform.shortBadge.uppercase()
        )
        tvDistancePill?.text = String.format(
            Locale.US,
            "%.2f KM DISTANCE • ⚡%dms",
            order.distanceKm,
            order.responseLatencyMs
        )
        tvPickupLocation?.text = order.pickupAddress.uppercase()
        tvDropLocation?.text = order.dropoffAddress.uppercase()
    }
}
