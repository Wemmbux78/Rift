package com.dipesht16.riftwalls.service

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.BatteryManager
import android.os.Build
import androidx.annotation.RequiresApi
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * One-shot charging effects shared by the live wallpaper and Studio preview.
 * Supports 9 animations, layer targeting (both / bg_only / subject_only),
 * and 3 distinct speed-based fade profiles (normal / fast / super_fast).
 */
class ChargingEffectRenderer {

    private var style = "off"
    private var t = 1f
    private var tier = TIER_DEFAULT
    private var node: RenderNode? = null
    private var recording: Canvas? = null
    private var shader: Any? = null

    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val digitPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun set(newStyle: String, progress: Float, speedTier: String = TIER_DEFAULT) {
        style = if (progress >= 1f || newStyle == "off") "off" else newStyle
        t = progress.coerceIn(0f, 1f)
        tier = speedTier
    }

    val isActive: Boolean get() = style != "off" && t < 1f
    val isRefraction: Boolean get() = style == "water_wave" || style == "shockwave" || style == "prism_ripple"

    private val eased: Float
        get() = when (tier) {
            TIER_SUPER_FAST -> 1f - (1f - t).pow(4) // explosive launch + long silky glide
            TIER_FAST -> 1f - (1f - t).pow(3.2f)
            TIER_NORMAL -> 0.5f - 0.5f * cos(t * PI).toFloat() // gentle sinusoidal glide
            else -> 1f - (1f - t) * (1f - t) * (1f - t)
        }

    /**
     * Three distinct speed-based fade envelopes:
     * - normal: soft, calm bell fade with modest brightness
     * - fast: crisp energetic ramp-up & clean smooth decay
     * - super_fast: instant punchy flash peak + sustained glow + long silky tail
     */
    private val fade: Float
        get() = when (tier) {
            TIER_NORMAL -> {
                val up = (t / 0.24f).coerceIn(0f, 1f)
                val down = ((1f - t) / 0.42f).coerceIn(0f, 1f)
                (up * up * down * 0.72f).coerceIn(0f, 1f)
            }
            TIER_FAST -> {
                val up = (t / 0.11f).coerceIn(0f, 1f)
                val down = ((1f - t) / 0.34f).coerceIn(0f, 1f)
                (up * down * 0.96f).coerceIn(0f, 1f)
            }
            TIER_SUPER_FAST -> {
                val up = (t / 0.045f).coerceIn(0f, 1f)
                val down = ((1f - t) / 0.48f).coerceIn(0f, 1f)
                val pulse = 1f + 0.16f * sin(t * PI.toFloat() * 3f).coerceAtLeast(0f)
                (up * down.pow(0.85f) * 1.15f * pulse).coerceIn(0f, 1.25f)
            }
            else -> {
                (t / 0.08f).coerceIn(0f, 1f) * ((1f - t) / 0.3f).coerceIn(0f, 1f)
            }
        }

    private fun tierStrength(): Float = when (tier) {
        TIER_NORMAL -> ((1f - t) / 0.42f).coerceIn(0f, 1f) * 0.68f
        TIER_FAST -> ((1f - t) / 0.34f).coerceIn(0f, 1f) * 0.95f
        TIER_SUPER_FAST -> ((1f - t) / 0.48f).coerceIn(0f, 1f) * 1.25f
        else -> ((1f - t) / 0.3f).coerceIn(0f, 1f)
    }

    /** Tier-matched color triplet (primary, secondary, accent) for light/glow effects. */
    private fun tierPalette(): Triple<Int, Int, Int> = when (tier) {
        TIER_NORMAL -> Triple(
            Color.rgb(120, 235, 175), // soft emerald
            Color.rgb(215, 255, 235), // warm mint-white
            Color.rgb(85, 200, 155)
        )
        TIER_FAST -> Triple(
            Color.rgb(65, 185, 255),  // electric sky blue
            Color.rgb(110, 240, 255), // vivid cyan
            Color.rgb(90, 130, 255)   // royal blue
        )
        TIER_SUPER_FAST -> Triple(
            Color.rgb(0, 255, 225),   // hyper teal
            Color.rgb(195, 115, 255), // neon violet
            Color.rgb(255, 230, 130)  // radiant gold flash
        )
        else -> Triple(
            Color.rgb(80, 255, 190),
            Color.rgb(80, 160, 255),
            Color.rgb(180, 100, 255)
        )
    }

    /** Refraction effect for the current frame, or null if not needed or unsupported. */
    fun refraction(w: Float, h: Float): RenderEffect? {
        if (Build.VERSION.SDK_INT < 33 || !isRefraction || w <= 0f || h <= 0f) return null
        return try {
            createEffect(w, h)
        } catch (e: Exception) {
            android.util.Log.e("ChargingEffect", "Shader failed", e)
            null
        }
    }

    @RequiresApi(33)
    private fun createEffect(w: Float, h: Float): RenderEffect {
        val s = (shader as? RuntimeShader) ?: RuntimeShader(AGSL).also { shader = it }
        s.setFloatUniform("size", w, h)
        s.setFloatUniform("travel", eased)
        s.setFloatUniform("strength", tierStrength())
        val mode = when (style) {
            "shockwave" -> 1f
            "prism_ripple" -> 2f
            else -> 0f
        }
        s.setFloatUniform("mode", mode)
        return RenderEffect.createRuntimeShaderEffect(s, "content")
    }

    /**
     * Begins hardware-accelerated RenderNode recording for a refraction effect
     * (can wrap the full scene, background-only, or subject-PNG-only).
     */
    fun beginLayer(surface: Canvas, w: Int, h: Int): Canvas {
        recording = null
        if (Build.VERSION.SDK_INT >= 33 && isRefraction && surface.isHardwareAccelerated && w > 0 && h > 0) {
            val n = node ?: RenderNode("charging").also { node = it }
            n.setPosition(0, 0, w, h)
            recording = n.beginRecording()
        }
        return recording ?: surface
    }

    /** Ends RenderNode recording and composites the refracted layer onto [surface]. */
    fun endLayer(surface: Canvas) {
        val scene = recording
        val n = node
        if (scene != null && n != null && Build.VERSION.SDK_INT >= 33) {
            n.endRecording()
            n.setRenderEffect(refraction(surface.width.toFloat(), surface.height.toFloat()))
            surface.drawRenderNode(n)
            recording = null
        }
    }

    /**
     * Draws non-refraction charging light/glow/particle overlays.
     * When [maskedToAlpha] is true (used for Subject PNG Only inside a saveLayer),
     * uses SRC_ATOP so ONLY opaque pixels of the subject PNG are illuminated.
     */
    fun drawOverlay(canvas: Canvas, maskedToAlpha: Boolean = false, alphaScale: Float = 1f) {
        if (!isActive || isRefraction) return
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()
        if (w <= 0f || h <= 0f) return

        val a = (fade * alphaScale).coerceIn(0f, 1.25f)
        if (a <= 0.004f) return

        overlayPaint.reset()
        overlayPaint.isAntiAlias = true
        if (Build.VERSION.SDK_INT >= 29) {
            overlayPaint.blendMode = if (maskedToAlpha) BlendMode.SRC_ATOP else BlendMode.SCREEN
        } else {
            overlayPaint.xfermode = PorterDuffXfermode(
                if (maskedToAlpha) PorterDuff.Mode.SRC_ATOP else PorterDuff.Mode.SCREEN
            )
        }

        val (c1, c2, c3) = tierPalette()
        val e = eased

        when (style) {
            "aurora" -> {
                val y = h * (1.25f - 1.35f * e)
                overlayPaint.shader = LinearGradient(
                    0f, y - h * 0.22f, w * 0.35f, y + h * 0.28f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(c1, 115 * a),
                        withAlpha(c2, 138 * a),
                        withAlpha(c3, 98 * a),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, overlayPaint)
            }

            "shimmer" -> {
                val tint = if (tier == TIER_DEFAULT) Color.rgb(255, 240, 200) else c2
                val alphaBoost = if (maskedToAlpha) 175f else 85f
                overlayPaint.shader = band(h, (alphaBoost * a).toInt(), tint)
                canvas.drawRect(0f, 0f, w, h, overlayPaint)
            }

            "edge_glow" -> {
                val borderW = w * (0.09f + 0.03f * sin(t * PI.toFloat()))
                val surgeTop = h * (1.05f - 1.25f * e)
                val surgeH = h * 0.58f
                val peakAlpha = (185 * a).toInt().coerceIn(0, 255)
                val midAlpha = (90 * a).toInt().coerceIn(0, 255)

                // Bottom charging port core glow
                overlayPaint.shader = RadialGradient(
                    w * 0.5f, h, w * 0.65f,
                    intArrayOf(withAlpha(c2, peakAlpha * 1.1f), withAlpha(c1, midAlpha.toFloat()), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, h * 0.55f, w, h, overlayPaint)

                // Left & right climbing edge bars
                val vertColors = intArrayOf(
                    Color.TRANSPARENT,
                    withAlpha(c1, peakAlpha.toFloat()),
                    withAlpha(c2, (peakAlpha * 0.9f)),
                    withAlpha(c3, midAlpha.toFloat()),
                    Color.TRANSPARENT
                )
                overlayPaint.shader = LinearGradient(
                    0f, surgeTop, 0f, surgeTop + surgeH,
                    vertColors, null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, borderW, h, overlayPaint)
                canvas.drawRect(w - borderW, 0f, w, h, overlayPaint)

                // Top crown glow once the surge reaches the top
                val topReveal = ((e - 0.55f) / 0.45f).coerceIn(0f, 1f)
                if (topReveal > 0.01f) {
                    overlayPaint.shader = LinearGradient(
                        0f, 0f, 0f, borderW * 1.25f,
                        intArrayOf(withAlpha(c2, peakAlpha * topReveal), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(0f, 0f, w, borderW * 1.25f, overlayPaint)
                }
            }

            "radial_bloom" -> {
                val cx = w * 0.5f
                val cy = h * (1.06f - 0.52f * e)
                val radius = maxOf(w, h) * (0.18f + 0.88f * e)
                overlayPaint.shader = RadialGradient(
                    cx, cy, radius.coerceAtLeast(1f),
                    intArrayOf(
                        withAlpha(c2, 165 * a),
                        withAlpha(c1, 120 * a),
                        withAlpha(c3, 60 * a),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.34f, 0.68f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, overlayPaint)
            }

            "plasma_beams" -> {
                val sweep1 = -0.35f + 1.75f * e
                val sweep2 = -0.55f + 1.95f * e
                val x1 = w * sweep1
                val y1 = h * (1.15f - 1.15f * sweep1)
                overlayPaint.shader = LinearGradient(
                    x1 - w * 0.28f, y1 - h * 0.14f,
                    x1 + w * 0.28f, y1 + h * 0.14f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(c1, 130 * a),
                        withAlpha(c2, 190 * a),
                        withAlpha(c1, 110 * a),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, overlayPaint)

                val x2 = w * (1f - sweep2)
                val y2 = h * (1.15f - 1.05f * sweep2)
                overlayPaint.shader = LinearGradient(
                    x2 - w * 0.22f, y2 + h * 0.12f,
                    x2 + w * 0.22f, y2 - h * 0.12f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(c3, 120 * a),
                        withAlpha(c2, 145 * a),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, overlayPaint)
            }

            "spark_surge" -> {
                // Bottom ambient port glow
                overlayPaint.shader = RadialGradient(
                    w * 0.5f, h * 1.02f, w * 0.72f,
                    intArrayOf(withAlpha(c1, 135 * a), withAlpha(c2, 65 * a), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, h * 0.45f, w, h, overlayPaint)

                // 28 deterministic rising luminous particles (zero per-frame heap allocation)
                sparkPaint.shader = null
                if (Build.VERSION.SDK_INT >= 29) {
                    sparkPaint.blendMode = if (maskedToAlpha) BlendMode.SRC_ATOP else BlendMode.SCREEN
                } else {
                    sparkPaint.xfermode = PorterDuffXfermode(
                        if (maskedToAlpha) PorterDuff.Mode.SRC_ATOP else PorterDuff.Mode.SCREEN
                    )
                }
                val count = if (tier == TIER_SUPER_FAST) 34 else if (tier == TIER_NORMAL) 18 else 26
                for (i in 0 until count) {
                    val seed = i * 1.6180339f
                    val spread = ((sin(seed * 12.9898f) * 43758.545f) % 1f + 1f) % 1f
                    val speed = 0.72f + 0.55f * (((cos(seed * 78.233f) * 19341.23f) % 1f + 1f) % 1f)
                    val delay = 0.26f * (((sin(seed * 39.17f) * 9182.7f) % 1f + 1f) % 1f)
                    val localT = ((t - delay) / (1f - delay).coerceAtLeast(0.2f)).coerceIn(0f, 1f)
                    if (localT <= 0.001f || localT >= 0.999f) continue
                    val localEase = 1f - (1f - localT) * (1f - localT)
                    val sway = sin(localT * 6.5f + seed * 5f) * w * 0.035f
                    val px = w * (0.08f + 0.84f * spread) + sway
                    val py = h * (1.02f - localEase * 0.92f * speed)
                    val lifeAlpha = sin(localT * PI.toFloat()) * a
                    val r = w * (0.006f + 0.011f * (i % 4) / 3f) * (0.55f + 0.45f * sin(localT * PI.toFloat()))
                    val sparkColor = when (i % 3) {
                        0 -> c1
                        1 -> c2
                        else -> c3
                    }
                    // Soft outer halo
                    sparkPaint.color = withAlpha(sparkColor, 110 * lifeAlpha)
                    canvas.drawCircle(px, py, r * 2.5f, sparkPaint)
                    // Bright hot core
                    sparkPaint.color = withAlpha(Color.WHITE, 230 * lifeAlpha)
                    canvas.drawCircle(px, py, r, sparkPaint)
                }
            }
        }
    }

    /** Lights up the clock digits as the shimmer or plasma wave passes. */
    fun digits(canvas: Canvas, h: Int, drawDigits: () -> Unit) {
        if ((style != "shimmer" && style != "plasma_beams") || Build.VERSION.SDK_INT < 29 || !isActive) return
        val count = canvas.saveLayer(null, null)
        drawDigits()
        val (_, c2, _) = tierPalette()
        val tint = if (tier == TIER_DEFAULT && style == "shimmer") Color.rgb(255, 240, 200) else c2
        digitPaint.reset()
        digitPaint.isAntiAlias = true
        digitPaint.blendMode = BlendMode.SRC_IN
        digitPaint.shader = band(h.toFloat(), (255 * fade).toInt(), tint)
        canvas.drawPaint(digitPaint)
        canvas.restoreToCount(count)
    }

    private fun band(h: Float, alpha: Int, colorRgb: Int): LinearGradient {
        val y = h * (1.15f - 1.3f * eased)
        val a = alpha.coerceIn(0, 255)
        return LinearGradient(
            0f, y - h * 0.09f, 0f, y + h * 0.09f,
            intArrayOf(
                Color.TRANSPARENT,
                Color.argb(a, Color.red(colorRgb), Color.green(colorRgb), Color.blue(colorRgb)),
                Color.TRANSPARENT
            ),
            null, Shader.TileMode.CLAMP
        )
    }

    private fun withAlpha(rgb: Int, alpha: Float): Int =
        Color.argb(alpha.toInt().coerceIn(0, 255), Color.red(rgb), Color.green(rgb), Color.blue(rgb))

    companion object {
        const val TIER_DEFAULT = "default"
        const val TIER_NORMAL = "normal"
        const val TIER_FAST = "fast"
        const val TIER_SUPER_FAST = "super_fast"

        /**
         * Resolves which animation style should play for the detected charging speed tier.
         */
        fun resolveStyle(config: WallpaperConfig, tier: String): String {
            if (!config.chargingSpeedModeEnabled) return config.chargingStyle
            return when (tier) {
                TIER_NORMAL -> config.chargingStyleNormal
                TIER_FAST -> config.chargingStyleFast
                TIER_SUPER_FAST -> config.chargingStyleSuperFast
                else -> config.chargingStyle
            }
        }

        /**
         * Returns true if at least one charging animation is enabled in [config].
         */
        fun isAnyChargingEnabled(config: WallpaperConfig): Boolean {
            return if (config.chargingSpeedModeEnabled) {
                config.chargingStyleNormal != "off" ||
                    config.chargingStyleFast != "off" ||
                    config.chargingStyleSuperFast != "off"
            } else {
                config.chargingStyle != "off"
            }
        }

        fun tierRank(tier: String): Int = when (tier) {
            TIER_NORMAL -> 1
            TIER_FAST -> 2
            TIER_SUPER_FAST -> 3
            else -> 0
        }

        /**
         * Detects Normal (<12W), Fast (12-19.9W), or Super Fast (20W+ / 25W PPS) charging
         * using the live ACTION_BATTERY_CHANGED intent (or sticky fallback) + BatteryManager telemetry.
         */
        fun detectChargingTier(context: Context, batteryIntent: Intent? = null): String {
            return try {
                val intent = batteryIntent ?: context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
                if (plugged == BatteryManager.BATTERY_PLUGGED_USB) return TIER_NORMAL

                // 1. Negotiated charger capability (accurate even above 80% or in Bypass Charging)
                val rawMaxCur = intent?.getIntExtra("max_charging_current", -1) ?: -1
                val rawMaxVolt = intent?.getIntExtra("max_charging_voltage", -1) ?: -1
                var negotiatedWatts = 0f
                if (rawMaxCur > 0 && rawMaxVolt > 0) {
                    val amps = when {
                        rawMaxCur > 50_000 -> rawMaxCur / 1_000_000f
                        rawMaxCur > 50 -> rawMaxCur / 1_000f
                        else -> rawMaxCur.toFloat()
                    }
                    val volts = when {
                        rawMaxVolt > 50_000 -> rawMaxVolt / 1_000_000f
                        rawMaxVolt > 50 -> rawMaxVolt / 1_000f
                        else -> rawMaxVolt.toFloat()
                    }
                    negotiatedWatts = amps * volts
                }
                if (negotiatedWatts >= 20f) return TIER_SUPER_FAST
                if (negotiatedWatts >= 12f) return TIER_FAST

                // 2. Samsung-specific battery extras (PD/PPS super fast online codes)
                val samsungOnline = intent?.getIntExtra("online", -1) ?: -1
                if (samsungOnline == 25 || samsungOnline == 27 || samsungOnline == 29 || samsungOnline == 30 || samsungOnline == 31) {
                    return TIER_SUPER_FAST
                }
                val hvCharger = intent?.getBooleanExtra("hv_charger", false) == true

                // 3. Live battery input power (BatteryManager CURRENT_NOW * EXTRA_VOLTAGE)
                val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                val rawNow = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
                val battMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4000) ?: 4000
                if (rawNow != 0 && rawNow != Int.MIN_VALUE) {
                    val absCur = abs(rawNow)
                    val ampsNow = if (absCur > 20_000) absCur / 1_000_000f else absCur / 1_000f
                    val liveWatts = ampsNow * (battMv / 1000f)
                    if (liveWatts >= 17.5f) return TIER_SUPER_FAST
                    if (liveWatts >= 10.5f) return TIER_FAST
                }

                if (hvCharger || samsungOnline == 10 || samsungOnline == 11) TIER_FAST else TIER_NORMAL
            } catch (_: Exception) {
                TIER_NORMAL
            }
        }

        private const val AGSL = """
            uniform shader content;
            uniform float2 size;
            uniform float travel;
            uniform float strength;
            uniform float mode;

            half4 main(float2 coord) {
                float2 origin = float2(size.x * 0.5, size.y);
                float2 delta = coord - origin;
                float d = length(delta);
                float isRing = (mode > 0.5 && mode < 1.5) ? 1.0 : 0.0;
                float isPrism = (mode >= 1.5) ? 1.0 : 0.0;
                float width = size.x * mix(0.17, 0.065, isRing);
                float front = travel * (length(float2(size.x * 0.5, size.y)) + 2.0 * width) - width;
                float x = (d - front) / width;
                float wave = sin(x * mix(4.7, 3.14, isRing)) * exp(-x * x);
                float2 dir = delta / max(d, 1.0);
                float disp = wave * size.x * mix(0.035, 0.025, isRing) * strength;
                float2 p = clamp(coord - dir * disp, float2(0.5), size - float2(0.5));
                half4 c = content.eval(p);
                if (isPrism > 0.5) {
                    float chroma = size.x * 0.014 * exp(-x * x * 2.2) * strength;
                    float2 pR = clamp(p - dir * chroma, float2(0.5), size - float2(0.5));
                    float2 pB = clamp(p + dir * chroma, float2(0.5), size - float2(0.5));
                    c.r = content.eval(pR).r;
                    c.b = content.eval(pB).b;
                }
                float edge = x + 0.35;
                float glint = exp(-edge * edge * 14.0) * mix(0.16, 0.11, isRing) * strength;
                c.rgb = min(c.rgb + half3(half(glint)), half3(1.0));
                return c;
            }
        """
    }
}
