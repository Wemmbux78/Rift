package com.dipesht16.riftwalls.service

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.ui.theme.FontHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.pow

class DepthWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return DepthWallpaperEngine()
    }

    inner class DepthWallpaperEngine : Engine(), SharedPreferences.OnSharedPreferenceChangeListener {
        private val TAG = "DepthWallpaperEngine"
        private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private var loadJob: Job? = null

        private var backgroundBitmap: Bitmap? = null
        private var homeBackgroundBitmap: Bitmap? = null
        private var foregroundBitmap: Bitmap? = null
        private var foregroundShadowBitmap: Bitmap? = null
        private val stickerBitmaps = mutableMapOf<String, Bitmap>()
        private var shadowOffsetX: Float = 0f
        private var shadowOffsetY: Float = 0f

        private var loadedBgPath: String? = null
        private var loadedHomeBgPath: String? = null
        private var loadedFgPath: String? = null
        private var loadedWidth: Int = 0
        private var loadedHeight: Int = 0

        private var loadingBgPath: String? = null
        private var loadingHomeBgPath: String? = null
        private var loadingFgPath: String? = null
        private var loadingWidth: Int = 0
        private var loadingHeight: Int = 0

        private lateinit var config: WallpaperConfig
        private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            color = Color.BLACK
            alpha = 65
        }
        private val destRect = Rect()

        private var canvasWidth: Int = 0
        private var canvasHeight: Int = 0
        private var isVisible = false
        private var animStartTimeMs: Long = System.currentTimeMillis()

        // Continuous unlock transition (ColorOS / OriginOS-style layer handoff)
        private val unlockDurationMs = 420L
        private var wasLocked: Boolean = false
        private var isUnlockAnimating: Boolean = false
        private var unlockAnimStartMs: Long = 0L
        private val homeFadePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Multi-plane parallax (launcher swipe + optional gyro tilt)
        private var swipeOffsetX: Float = 0f
        private var touchSwipeX: Float = 0f
        private var touchDownX: Float = 0f
        private var isTouchDragging: Boolean = false
        private var tiltX: Float = 0f
        private var tiltY: Float = 0f
        private var basePitch: Float = 0f
        private var baseRoll: Float = 0f
        private var hasTiltBaseline: Boolean = false
        private var lastGyroRedrawMs: Long = 0L
        private var isGyroRegistered: Boolean = false
        private val rotationMatrix = FloatArray(9)
        private val orientationAngles = FloatArray(3)

        private val sensorManager by lazy {
            getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }
        private val gyroListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (!isVisible || !::config.isInitialized || !config.parallaxEnabled || !config.gyroParallaxEnabled) {
                    return
                }
                if (powerManager?.isPowerSaveMode == true) return
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val pitch = orientationAngles[1]
                val roll = orientationAngles[2]
                if (!hasTiltBaseline) {
                    basePitch = pitch
                    baseRoll = roll
                    hasTiltBaseline = true
                    return
                }
                // Slowly re-center baseline so natural viewing angles stay balanced
                basePitch += (pitch - basePitch) * 0.02f
                baseRoll += (roll - baseRoll) * 0.02f

                val maxAngle = 0.35f // ~20 deg
                val targetX = ((roll - baseRoll) / maxAngle).coerceIn(-1f, 1f)
                val targetY = ((pitch - basePitch) / maxAngle).coerceIn(-1f, 1f)
                val nextX = tiltX + (targetX - tiltX) * 0.25f
                val nextY = tiltY + (targetY - tiltY) * 0.25f

                val delta = abs(nextX - tiltX) + abs(nextY - tiltY)
                tiltX = nextX
                tiltY = nextY
                val now = System.currentTimeMillis()
                if (delta > 0.005f && now - lastGyroRedrawMs >= 32L && !isUnlockAnimating) {
                    lastGyroRedrawMs = now
                    drawWallpaper()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        private val keyguardManager by lazy {
            getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        }
        private val powerManager by lazy {
            getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        }
        private val lockStateReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (!::config.isInitialized) return
                if (intent?.action == Intent.ACTION_USER_PRESENT) {
                    triggerUnlockTransition()
                } else if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                    isUnlockAnimating = false
                    wasLocked = true
                }
                if (config.liveDisplayTarget != "both" || isUnlockAnimating) {
                    drawWallpaper()
                    if (isUnlockAnimating) {
                        handler.removeCallbacks(updateRunnable)
                        scheduleNextUpdate()
                    }
                }
            }
        }

        private val handler = Handler(Looper.getMainLooper())
        private val updateRunnable = object : Runnable {
            override fun run() {
                drawWallpaper()
                if (isVisible) {
                    scheduleNextUpdate()
                }
            }
        }

        private val midnightRunnable = object : Runnable {
            override fun run() {
                drawWallpaper()
                if (isVisible && config.showDate) {
                    handler.postDelayed(this, 24 * 60 * 60 * 1000L)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            val prefs = getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.registerOnSharedPreferenceChangeListener(this)
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
            registerReceiver(lockStateReceiver, filter)
            loadConfigAndBitmaps()
        }

        override fun onDestroy() {
            super.onDestroy()
            unregisterGyroSensor()
            try {
                unregisterReceiver(lockStateReceiver)
            } catch (_: Exception) {
            }
            val prefs = getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.unregisterOnSharedPreferenceChangeListener(this)
            handler.removeCallbacks(updateRunnable)
            handler.removeCallbacks(midnightRunnable)
            loadJob?.cancel()
            serviceScope.cancel()
            recycleBitmaps()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.isVisible = visible
            if (visible) {
                loadConfigAndBitmaps()
                updateGyroRegistration()
                drawWallpaper()
                handler.removeCallbacks(updateRunnable)
                handler.removeCallbacks(midnightRunnable)
                scheduleNextUpdate()
                if (config.showDate) scheduleMidnightUpdate()
            } else {
                isUnlockAnimating = false
                unregisterGyroSensor()
                handler.removeCallbacks(updateRunnable)
                handler.removeCallbacks(midnightRunnable)
            }
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            super.onOffsetsChanged(xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset)
            swipeOffsetX = ((xOffset - 0.5f) * 2f).coerceIn(-1f, 1f)
            if (isVisible && ::config.isInitialized && config.parallaxEnabled && !isUnlockAnimating) {
                drawWallpaper()
            }
        }

        override fun onTouchEvent(event: MotionEvent?) {
            super.onTouchEvent(event)
            if (event == null || !isVisible || !::config.isInitialized || !config.parallaxEnabled) return
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touchDownX = event.x
                    isTouchDragging = true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (isTouchDragging && canvasWidth > 0) {
                        val dx = event.x - touchDownX
                        touchSwipeX = (dx / (canvasWidth * 0.45f)).coerceIn(-1f, 1f)
                        if (!isUnlockAnimating) drawWallpaper()
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isTouchDragging = false
                    if (touchSwipeX != 0f) {
                        touchSwipeX = 0f
                        if (!isUnlockAnimating) drawWallpaper()
                    }
                }
            }
        }

        private fun triggerUnlockTransition() {
            if (!::config.isInitialized || !config.unlockTransitionEnabled) return
            if (powerManager?.isPowerSaveMode == true) return
            isUnlockAnimating = true
            unlockAnimStartMs = System.currentTimeMillis()
        }

        private fun updateGyroRegistration() {
            val wantGyro = isVisible &&
                ::config.isInitialized &&
                config.parallaxEnabled &&
                config.gyroParallaxEnabled &&
                powerManager?.isPowerSaveMode != true
            if (wantGyro && !isGyroRegistered) {
                val mgr = sensorManager ?: return
                val sensor = mgr.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                    ?: mgr.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                    ?: return
                hasTiltBaseline = false
                isGyroRegistered = mgr.registerListener(gyroListener, sensor, SensorManager.SENSOR_DELAY_GAME)
            } else if (!wantGyro && isGyroRegistered) {
                unregisterGyroSensor()
            }
        }

        private fun unregisterGyroSensor() {
            if (isGyroRegistered) {
                sensorManager?.unregisterListener(gyroListener)
                isGyroRegistered = false
            }
            hasTiltBaseline = false
            tiltX = 0f
            tiltY = 0f
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            val frame = holder?.surfaceFrame
            if (frame != null && frame.width() > 0 && frame.height() > 0) {
                this.canvasWidth = frame.width()
                this.canvasHeight = frame.height()
            }
            loadConfigAndBitmaps()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.canvasWidth = width
            this.canvasHeight = height
            loadConfigAndBitmaps()
            drawWallpaper()
            if (isVisible) {
                handler.removeCallbacks(updateRunnable)
                scheduleNextUpdate()
            }
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder?) {
            super.onSurfaceRedrawNeeded(holder)
            if (backgroundBitmap == null || backgroundBitmap?.isRecycled == true) {
                loadConfigAndBitmaps()
            }
            drawWallpaper()
        }

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
            loadConfigAndBitmaps()
            updateGyroRegistration()
            drawWallpaper()
        }

        private fun loadConfigAndBitmaps() {
            config = WallpaperConfig.fromSharedPreferences(this@DepthWallpaperService)
            setupPaints()

            if (canvasWidth <= 0 || canvasHeight <= 0) return

            val targetW = canvasWidth
            val targetH = canvasHeight
            val targetBgPath = config.backgroundPath
            val targetHomeBgPath = config.homeBackgroundPath
            val targetFgPath = config.foregroundPath

            val needBg = (backgroundBitmap == null || backgroundBitmap?.isRecycled == true ||
                loadedBgPath != targetBgPath || loadedWidth != targetW || loadedHeight != targetH) &&
                !targetBgPath.isNullOrEmpty()
            val needHomeBg = (homeBackgroundBitmap == null || homeBackgroundBitmap?.isRecycled == true ||
                loadedHomeBgPath != targetHomeBgPath || loadedWidth != targetW || loadedHeight != targetH) &&
                !targetHomeBgPath.isNullOrEmpty()
            val needFg = (foregroundBitmap == null || foregroundBitmap?.isRecycled == true ||
                loadedFgPath != targetFgPath || loadedWidth != targetW || loadedHeight != targetH) &&
                !targetFgPath.isNullOrEmpty()

            if (!needBg && !needHomeBg && !needFg) {
                if (targetBgPath.isNullOrEmpty() && backgroundBitmap != null) {
                    if (backgroundBitmap?.isRecycled == false) backgroundBitmap?.recycle()
                    backgroundBitmap = null
                    loadedBgPath = null
                }
                if (targetHomeBgPath.isNullOrEmpty() && homeBackgroundBitmap != null) {
                    if (homeBackgroundBitmap?.isRecycled == false) homeBackgroundBitmap?.recycle()
                    homeBackgroundBitmap = null
                    loadedHomeBgPath = null
                }
                if (targetFgPath.isNullOrEmpty() && foregroundBitmap != null) {
                    if (foregroundBitmap?.isRecycled == false) foregroundBitmap?.recycle()
                    foregroundBitmap = null
                    if (foregroundShadowBitmap?.isRecycled == false) foregroundShadowBitmap?.recycle()
                    foregroundShadowBitmap = null
                    loadedFgPath = null
                }
                return
            }

            if (loadJob?.isActive == true &&
                loadingBgPath == targetBgPath &&
                loadingHomeBgPath == targetHomeBgPath &&
                loadingFgPath == targetFgPath &&
                loadingWidth == targetW &&
                loadingHeight == targetH
            ) {
                return
            }

            loadingBgPath = targetBgPath
            loadingHomeBgPath = targetHomeBgPath
            loadingFgPath = targetFgPath
            loadingWidth = targetW
            loadingHeight = targetH

            loadJob?.cancel()
            val density = resources.displayMetrics.density
            loadJob = serviceScope.launch {
                val newBg = if (needBg) {
                    BitmapLoader.loadOptimizedBitmap(targetBgPath, targetW, targetH)
                } else null

                val newHomeBg = if (needHomeBg) {
                    BitmapLoader.loadOptimizedBitmap(targetHomeBgPath, targetW, targetH)
                } else null

                val newFg = if (needFg) {
                    BitmapLoader.loadOptimizedBitmap(targetFgPath, targetW, targetH)
                } else null

                var newShadow: Bitmap? = null
                var newShadowOffsetX = 0f
                var newShadowOffsetY = 0f
                if (newFg != null) {
                    try {
                        val blurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            maskFilter = BlurMaskFilter(12f * density, BlurMaskFilter.Blur.NORMAL)
                        }
                        val offsetXY = IntArray(2)
                        newShadow = newFg.extractAlpha(blurPaint, offsetXY)
                        newShadowOffsetX = offsetXY[0].toFloat()
                        newShadowOffsetY = offsetXY[1].toFloat() + 4f * density
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to create foreground shadow", e)
                    }
                }

                withContext(Dispatchers.Main) {
                    loadingWidth = 0
                    loadingHeight = 0
                    if (targetW != canvasWidth || targetH != canvasHeight) {
                        newBg?.recycle()
                        newHomeBg?.recycle()
                        newFg?.recycle()
                        newShadow?.recycle()
                        return@withContext
                    }
                    if (needBg && newBg != null) {
                        if (backgroundBitmap?.isRecycled == false) backgroundBitmap?.recycle()
                        backgroundBitmap = newBg
                        loadedBgPath = targetBgPath
                    }
                    if (needHomeBg && newHomeBg != null) {
                        if (homeBackgroundBitmap?.isRecycled == false) homeBackgroundBitmap?.recycle()
                        homeBackgroundBitmap = newHomeBg
                        loadedHomeBgPath = targetHomeBgPath
                    }
                    if (needFg && newFg != null) {
                        if (foregroundBitmap?.isRecycled == false) foregroundBitmap?.recycle()
                        foregroundBitmap = newFg
                        if (foregroundShadowBitmap?.isRecycled == false) foregroundShadowBitmap?.recycle()
                        foregroundShadowBitmap = newShadow
                        shadowOffsetX = newShadowOffsetX
                        shadowOffsetY = newShadowOffsetY
                        loadedFgPath = targetFgPath
                    }
                    loadedWidth = targetW
                    loadedHeight = targetH
                    drawWallpaper()
                }
            }
        }

        private fun setupPaints() {
            val density = resources.displayMetrics.density

            clockPaint.apply {
                color = config.fontColor
                textSize = config.fontSize * canvasWidth
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = FontHelper.getTypeface(this@DepthWallpaperService, config.fontFamily)
                letterSpacing = config.letterSpacing / 100f
                alpha = (config.textOpacity * 255).toInt()

                if (config.shadowEnabled) {
                    setShadowLayer(8f * density, 0f, 4f * density, Color.BLACK)
                } else {
                    clearShadowLayer()
                }
            }

            strokePaint.apply {
                color = if (config.strokeEnabled) config.strokeColor else Color.BLACK
                textSize = config.fontSize * canvasWidth
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                style = Paint.Style.STROKE
                val strokeDp = (if (config.strokeEnabled) config.strokeWidth else 0f) + (if (config.edgeStrokeEnabled) 2f else 0f)
                strokeWidth = strokeDp * density
                typeface = clockPaint.typeface
                letterSpacing = clockPaint.letterSpacing
            }
        }

        private fun recycleBitmaps() {
            backgroundBitmap?.recycle()
            backgroundBitmap = null
            homeBackgroundBitmap?.recycle()
            homeBackgroundBitmap = null
            foregroundBitmap?.recycle()
            foregroundBitmap = null
            foregroundShadowBitmap?.recycle()
            foregroundShadowBitmap = null
            stickerBitmaps.values.forEach { if (!it.isRecycled) it.recycle() }
            stickerBitmaps.clear()
            ClockGlassRenderer.clearCache()
            loadedBgPath = null
            loadedHomeBgPath = null
            loadedFgPath = null
            loadedFgPath = null
        }

        private fun shouldAnimateNow(): Boolean {
            if (!isVisible || !::config.isInitialized) return false
            if (!config.animatedGradientEnabled && !config.glassShimmerEnabled) return false
            // Respect Android Battery Saver — pause animations automatically
            if (powerManager?.isPowerSaveMode == true) return false
            val isLocked = keyguardManager?.isKeyguardLocked ?: false
            // If a separate plain Home wallpaper is active and the phone is unlocked, stay static
            if (!isLocked && homeBackgroundBitmap != null && homeBackgroundBitmap?.isRecycled == false) {
                return false
            }
            return when (config.liveDisplayTarget) {
                "lock" -> isLocked
                "home" -> !isLocked
                else -> true
            }
        }

        private fun getCurrentAnimPhase(): Float {
            if (!shouldAnimateNow()) return 0f
            val durationMs = (5000f / config.animationSpeed.coerceIn(0.25f, 3f)).coerceAtLeast(1500f)
            val elapsed = (System.currentTimeMillis() - animStartTimeMs).toFloat()
            return (elapsed % durationMs) / durationMs
        }

        private fun drawWallpaper() {
            if (!isVisible || canvasWidth <= 0 || canvasHeight <= 0 || surfaceHolder.surface?.isValid != true) return

            val isLocked = keyguardManager?.isKeyguardLocked ?: false
            val needBgNow = !::config.isInitialized ||
                (!config.backgroundPath.isNullOrEmpty() && (backgroundBitmap == null || backgroundBitmap?.isRecycled == true))
            val needHomeBgNow = ::config.isInitialized && !isLocked &&
                !config.homeBackgroundPath.isNullOrEmpty() && (homeBackgroundBitmap == null || homeBackgroundBitmap?.isRecycled == true)
            val needFgNow = ::config.isInitialized && config.depthEnabled &&
                !config.foregroundPath.isNullOrEmpty() && (foregroundBitmap == null || foregroundBitmap?.isRecycled == true)

            if (needBgNow || needHomeBgNow || needFgNow) {
                if (loadJob?.isActive != true) {
                    loadConfigAndBitmaps()
                }
                // Avoid painting a black #121212 + clock frame while the background bitmap is still decoding.
                if (needBgNow || needHomeBgNow) {
                    return
                }
            }

            val canvas = try {
                surfaceHolder.lockHardwareCanvas()
            } catch (_: Exception) {
                surfaceHolder.lockCanvas()
            } ?: return
            try {
                if (wasLocked && !isLocked) {
                    triggerUnlockTransition()
                }
                wasLocked = isLocked

                val animPhase = getCurrentAnimPhase()
                val unlockProgress = if (isUnlockAnimating) {
                    val elapsed = System.currentTimeMillis() - unlockAnimStartMs
                    if (elapsed >= unlockDurationMs) {
                        isUnlockAnimating = false
                        1f
                    } else {
                        val t = (elapsed.toFloat() / unlockDurationMs.toFloat()).coerceIn(0f, 1f)
                        1f - (1f - t).pow(3)
                    }
                } else {
                    1f
                }

                val density = resources.displayMetrics.density
                val parallaxActive = ::config.isInitialized && config.parallaxEnabled
                val strength = if (parallaxActive) config.parallaxStrength.coerceIn(0.2f, 1.0f) else 0f
                val maxShiftPx = 22f * density * strength
                val activeSwipe = if (isLocked) 0f else (swipeOffsetX + touchSwipeX).coerceIn(-1f, 1f)
                val combinedX = (activeSwipe + tiltX * 0.85f).coerceIn(-1f, 1f)
                val combinedY = (tiltY * 0.85f).coerceIn(-1f, 1f)
                val shiftX = combinedX * maxShiftPx
                val shiftY = combinedY * maxShiftPx
                val parallaxScalePad = if (parallaxActive) 0.08f * strength else 0f

                val settleProgress = if (isUnlockAnimating) 1f - unlockProgress else 0f
                val bgSettleScale = 1f + parallaxScalePad + 0.018f * settleProgress
                val fgSettleScale = 1f + parallaxScalePad + 0.038f * settleProgress

                val homeBg = homeBackgroundBitmap
                val showSeparateHome = !isLocked && homeBg != null && !homeBg.isRecycled

                if (showSeparateHome && !isUnlockAnimating) {
                    drawHomeBackground(canvas, homeBg, shiftX * 0.4f, shiftY * 0.4f, 1f + parallaxScalePad)
                    return
                }

                drawBackground(canvas, shiftX * 0.4f, shiftY * 0.4f, bgSettleScale)
                val target = if (::config.isInitialized) config.liveDisplayTarget else "both"
                val showDepthClock = when (target) {
                    "lock" -> isLocked
                    "home" -> !isLocked
                    else -> true
                }
                val fadingOutLockClock = isUnlockAnimating && target == "lock" && !isLocked
                val clockAlpha = if (fadingOutLockClock) (1f - unlockProgress).coerceIn(0f, 1f) else 1f
                if (showDepthClock || fadingOutLockClock) {
                    val splitDepth = ::config.isInitialized && config.depthEnabled && config.depthMode != "Standard"
                    val clockShiftX = shiftX * 0.7f
                    val clockShiftY = shiftY * 0.7f

                    val drawClockAndHudBack: () -> Unit = {
                        if (clockAlpha < 0.999f) {
                            canvas.saveLayerAlpha(
                                0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(),
                                (clockAlpha * 255).toInt().coerceIn(0, 255)
                            )
                        }
                        canvas.save()
                        canvas.translate(clockShiftX, clockShiftY)
                        drawClock(canvas, if (splitDepth) ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL, animPhase)
                        canvas.restore()
                        if (clockAlpha < 0.999f) canvas.restore()
                    }
                    drawClockAndHudBack()

                    if (::config.isInitialized && config.stickers.any { it.layer == "behind_subject" }) {
                        canvas.save()
                        canvas.translate(shiftX * 0.85f, shiftY * 0.85f)
                        ClockGlassRenderer.drawStickersLayer(
                            canvas, canvasWidth, canvasHeight, config.stickers, "behind_subject", ::resolveStickerBitmap
                        )
                        canvas.restore()
                    }
                    if (::config.isInitialized && config.depthEnabled) {
                        drawForeground(canvas, shiftX * 1.0f, shiftY * 1.0f, fgSettleScale)
                    }
                    if (splitDepth) {
                        if (clockAlpha < 0.999f) {
                            canvas.saveLayerAlpha(
                                0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(),
                                (clockAlpha * 255).toInt().coerceIn(0, 255)
                            )
                        }
                        canvas.save()
                        canvas.translate(clockShiftX, clockShiftY)
                        drawClock(canvas, ClockDrawPass.FRONT_ONLY, animPhase)
                        canvas.restore()
                        if (clockAlpha < 0.999f) canvas.restore()
                    }
                    if (::config.isInitialized && config.stickers.any { it.layer == "in_front" }) {
                        canvas.save()
                        canvas.translate(shiftX * 1.2f, shiftY * 1.2f)
                        ClockGlassRenderer.drawStickersLayer(
                            canvas, canvasWidth, canvasHeight, config.stickers, "in_front", ::resolveStickerBitmap
                        )
                        canvas.restore()
                    }
                    if (::config.isInitialized && config.showDate) {
                        if (clockAlpha < 0.999f) {
                            canvas.saveLayerAlpha(
                                0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(),
                                (clockAlpha * 255).toInt().coerceIn(0, 255)
                            )
                        }
                        canvas.save()
                        canvas.translate(clockShiftX, clockShiftY)
                        drawDate(canvas, animPhase)
                        canvas.restore()
                        if (clockAlpha < 0.999f) canvas.restore()
                    }
                    if (::config.isInitialized && config.customTextEnabled && config.customText.isNotBlank()) {
                        val batteryPct = if (config.customText.contains("{BATTERY}", ignoreCase = true)) {
                            ClockGlassRenderer.readBatteryPercent(this@DepthWallpaperService)
                        } else null
                        val hudTypeface = FontHelper.getTypeface(this@DepthWallpaperService, config.dateFont)
                        if (clockAlpha < 0.999f) {
                            canvas.saveLayerAlpha(
                                0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(),
                                (clockAlpha * 255).toInt().coerceIn(0, 255)
                            )
                        }
                        canvas.save()
                        canvas.translate(clockShiftX, clockShiftY)
                        ClockGlassRenderer.drawCustomTextLayer(
                            canvas = canvas,
                            canvasWidth = canvasWidth,
                            canvasHeight = canvasHeight,
                            density = density,
                            rawText = config.customText,
                            config = config,
                            typeface = hudTypeface,
                            backgroundBitmap = backgroundBitmap,
                            batteryPercent = batteryPct,
                            animPhase = animPhase
                        )
                        canvas.restore()
                        if (clockAlpha < 0.999f) canvas.restore()
                    }
                }

                if (showSeparateHome && isUnlockAnimating) {
                    homeFadePaint.alpha = (unlockProgress * 255).toInt().coerceIn(0, 255)
                    val homeSettle = 1f + parallaxScalePad + 0.024f * settleProgress
                    drawHomeBackground(canvas, homeBg, shiftX * 0.4f, shiftY * 0.4f, homeSettle, homeFadePaint)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error drawing wallpaper", e)
            } finally {
                surfaceHolder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawHomeBackground(
            canvas: Canvas,
            bmp: Bitmap,
            shiftX: Float = 0f,
            shiftY: Float = 0f,
            extraScale: Float = 1f,
            paint: Paint = bitmapPaint
        ) {
            val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val dstRatio = canvasWidth.toFloat() / canvasHeight.toFloat()
            val srcRect = if (srcRatio > dstRatio) {
                val newW = (bmp.height * dstRatio).toInt()
                val left = (bmp.width - newW) / 2
                Rect(left, 0, left + newW, bmp.height)
            } else {
                val newH = (bmp.width / dstRatio).toInt()
                val top = (bmp.height - newH) / 2
                Rect(0, top, bmp.width, top + newH)
            }
            canvas.save()
            canvas.translate(shiftX, shiftY)
            if (extraScale != 1f) {
                canvas.scale(extraScale, extraScale, canvasWidth / 2f, canvasHeight / 2f)
            }
            destRect.set(0, 0, canvasWidth, canvasHeight)
            canvas.drawBitmap(bmp, srcRect, destRect, paint)
            canvas.restore()
        }

        private fun drawBackground(
            canvas: Canvas,
            shiftX: Float = 0f,
            shiftY: Float = 0f,
            extraScale: Float = 1f
        ) {
            val bg = backgroundBitmap
            if (bg != null && !bg.isRecycled) {
                canvas.save()
                val scale = (if (::config.isInitialized) config.photoScale.coerceIn(1f, 3f) else 1f) * extraScale
                val ox = if (::config.isInitialized) config.photoOffsetX else 0f
                val oy = if (::config.isInitialized) config.photoOffsetY else 0f
                canvas.translate(ox * canvasWidth * 0.5f + shiftX, oy * canvasHeight * 0.5f + shiftY)
                canvas.scale(scale, scale, canvasWidth / 2f, canvasHeight / 2f)
                destRect.set(0, 0, canvasWidth, canvasHeight)
                canvas.drawBitmap(bg, null, destRect, bitmapPaint)
                canvas.restore()
            } else {
                canvas.drawColor(Color.parseColor("#121212"))
            }
        }

        private fun drawClock(canvas: Canvas, pass: ClockDrawPass = ClockDrawPass.ALL, animPhase: Float = 0f) {
            val time = getCurrentTime()
            val density = resources.displayMetrics.density
            ClockGlassRenderer.drawClockLayer(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = time,
                config = config,
                typeface = FontHelper.getTypeface(this@DepthWallpaperService, config.fontFamily),
                backgroundBitmap = backgroundBitmap,
                pass = pass,
                animPhase = animPhase
            )
        }

        private fun applyTransformations(canvas: Canvas, pivotX: Float, pivotY: Float) {
            if (config.rotation != 0f) {
                canvas.rotate(config.rotation, pivotX, pivotY)
            }
            if (config.stretch != 1f) {
                canvas.scale(1f, config.stretch, pivotX, pivotY)
            }
            val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
            val ky = config.verticalSkew + config.leftSkew * 0.5f
            if (kx != 0f || ky != 0f) {
                val skewMatrix = Matrix()
                skewMatrix.setSkew(kx, ky, pivotX, pivotY)
                canvas.concat(skewMatrix)
            }
        }

        private fun resolveStickerBitmap(path: String): Bitmap? {
            stickerBitmaps[path]?.let { if (!it.isRecycled) return it }
            return try {
                val file = java.io.File(path)
                if (!file.exists()) return null
                android.graphics.BitmapFactory.decodeFile(path)?.also { stickerBitmaps[path] = it }
            } catch (_: Exception) {
                null
            }
        }

        private fun drawForeground(
            canvas: Canvas,
            shiftX: Float = 0f,
            shiftY: Float = 0f,
            extraScale: Float = 1f
        ) {
            val fg = foregroundBitmap
            if (fg != null && !fg.isRecycled) {
                canvas.save()
                val scale = (if (::config.isInitialized) config.photoScale.coerceIn(1f, 3f) else 1f) * extraScale
                val ox = if (::config.isInitialized) config.photoOffsetX else 0f
                val oy = if (::config.isInitialized) config.photoOffsetY else 0f
                canvas.translate(ox * canvasWidth * 0.5f + shiftX, oy * canvasHeight * 0.5f + shiftY)
                canvas.scale(scale, scale, canvasWidth / 2f, canvasHeight / 2f)
                val shadow = foregroundShadowBitmap
                if (shadow != null && !shadow.isRecycled) {
                    canvas.drawBitmap(shadow, shadowOffsetX, shadowOffsetY, shadowPaint)
                }
                destRect.set(0, 0, canvasWidth, canvasHeight)
                canvas.drawBitmap(fg, null, destRect, bitmapPaint)
                canvas.restore()
            }
        }

        private fun getCurrentTime(): String {
            val hourToken = if (config.is24HourFormat) "HH" else "hh"
            val pattern = when (config.clockFormat) {
                "HHMM" -> "${hourToken}mm"
                "HH:MM:SS" -> "$hourToken:mm:ss"
                "HH.MM" -> "$hourToken.mm"
                "HH/MM" -> "$hourToken/mm"
                "HH MM" -> "$hourToken mm"
                else -> "$hourToken:mm"
            }
            return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
        }

        private fun scheduleNextUpdate() {
            if (!isVisible) return
            if (isUnlockAnimating) {
                handler.postDelayed(updateRunnable, 16L)
                return
            }
            if (shouldAnimateNow()) {
                // ~12 fps is smooth for slow breathing gradients/shimmer with much lower battery use
                handler.postDelayed(updateRunnable, 85L)
                return
            }
            val intervalMs = getUpdateInterval()
            if (intervalMs == 1000L) {
                handler.postDelayed(updateRunnable, 1000L)
            } else {
                val now = Calendar.getInstance()
                val seconds = now.get(Calendar.SECOND)
                val milliseconds = now.get(Calendar.MILLISECOND)
                val delayToNextMinute = ((60 - seconds) * 1000 - milliseconds).toLong()
                val safeDelay = if (delayToNextMinute < 100L) 60000L else delayToNextMinute
                handler.postDelayed(updateRunnable, safeDelay)
            }
        }

        private fun getUpdateInterval(): Long {
            return if (::config.isInitialized && config.clockFormat.contains("SS")) {
                1000L
            } else {
                60000L
            }
        }

        private fun drawDate(canvas: Canvas, animPhase: Float = 0f) {
            var dateText = getFormattedDate()
            val dateLocaleObj = if (config.dateLocale.isBlank()) {
                Locale.ENGLISH
            } else {
                Locale.forLanguageTag(config.dateLocale)
            }
            if (config.dateAllCaps) dateText = dateText.uppercase(dateLocaleObj)

            val dateTypeface = FontHelper.getTypeface(this@DepthWallpaperService, config.dateFont)
            ClockGlassRenderer.drawDateLayer(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = resources.displayMetrics.density,
                dateText = dateText,
                config = config,
                backgroundBitmap = backgroundBitmap,
                alignTop = true,
                dateTypeface = dateTypeface,
                shimmerPhase = animPhase
            )
        }

        private fun getFormattedDate(): String {
            val locale = if (config.dateLocale.isBlank()) {
                Locale.ENGLISH
            } else {
                Locale.forLanguageTag(config.dateLocale)
            }
            return try {
                val pattern = when (config.dateFormat) {
                    "MMM dd, yyyy" -> "MMM dd, yyyy"
                    "dd/MM/yyyy" -> "dd/MM/yyyy"
                    "MM-dd-yyyy" -> "MM-dd-yyyy"
                    "EEEE, MMMM dd" -> "EEEE, MMMM dd"
                    else -> "EEE, MMM dd"
                }
                SimpleDateFormat(pattern, locale).format(Date())
            } catch (_: Exception) {
                SimpleDateFormat("EEE, MMM dd", locale).format(Date())
            }
        }

        private fun scheduleMidnightUpdate() {
            if (!isVisible || !::config.isInitialized || !config.showDate) return
            val now = Calendar.getInstance()
            val tomorrow = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val delayToMidnight = tomorrow.timeInMillis - now.timeInMillis
            handler.postDelayed(midnightRunnable, delayToMidnight)
        }
    }
}
