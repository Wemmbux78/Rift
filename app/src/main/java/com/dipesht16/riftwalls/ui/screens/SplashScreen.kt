package com.dipesht16.riftwalls.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView
import com.dipesht16.riftwalls.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DepthSplashOverlay(
    onFinished: () -> Unit
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val scope = rememberCoroutineScope()
    val fadeOut = remember { Animatable(1f) }
    var videoReady by remember { mutableStateOf(false) }
    var hasStartedFinish by remember { mutableStateOf(false) }
    val videoRevealAlpha by animateFloatAsState(
        targetValue = if (videoReady) 1f else 0f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "splashVideoReveal"
    )

    val playerHolder = remember { arrayOfNulls<MediaPlayer>(1) }
    val surfaceHolder = remember { arrayOfNulls<Surface>(1) }

    fun releasePlayer() {
        runCatching {
            playerHolder[0]?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        playerHolder[0] = null
        runCatching { surfaceHolder[0]?.release() }
        surfaceHolder[0] = null
    }

    fun triggerFinish() {
        if (hasStartedFinish) return
        hasStartedFinish = true
        scope.launch {
            fadeOut.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            releasePlayer()
            currentOnFinished()
        }
    }

    // Safety fallback so the splash can never stall if media decoding fails
    LaunchedEffect(Unit) {
        delay(7500L)
        triggerFinish()
    }

    DisposableEffect(Unit) {
        onDispose {
            releasePlayer()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fadeOut.value }
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = videoRevealAlpha },
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    var vidW = 0
                    var vidH = 0

                    fun applyCenterCrop(viewW: Int, viewH: Int) {
                        if (viewW <= 0 || viewH <= 0 || vidW <= 0 || vidH <= 0) return
                        val viewAspect = viewW.toFloat() / viewH.toFloat()
                        val videoAspect = vidW.toFloat() / vidH.toFloat()
                        val scaleX = if (videoAspect > viewAspect) videoAspect / viewAspect else 1f
                        val scaleY = if (videoAspect < viewAspect) viewAspect / videoAspect else 1f
                        val matrix = Matrix()
                        matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
                        setTransform(matrix)
                    }

                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(
                            st: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            releasePlayer()
                            val surface = Surface(st)
                            surfaceHolder[0] = surface
                            try {
                                val mp = MediaPlayer()
                                playerHolder[0] = mp
                                mp.setSurface(surface)
                                mp.isLooping = false
                                mp.setVolume(0f, 0f)
                                ctx.resources.openRawResourceFd(R.raw.shift_splash).use { afd ->
                                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                }
                                mp.setOnVideoSizeChangedListener { _, w, h ->
                                    vidW = w
                                    vidH = h
                                    applyCenterCrop(this@apply.width, this@apply.height)
                                }
                                mp.setOnInfoListener { _, what, _ ->
                                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                        videoReady = true
                                    }
                                    false
                                }
                                mp.setOnPreparedListener { prepared ->
                                    vidW = prepared.videoWidth
                                    vidH = prepared.videoHeight
                                    applyCenterCrop(this@apply.width, this@apply.height)
                                    prepared.start()
                                }
                                mp.setOnCompletionListener {
                                    triggerFinish()
                                }
                                mp.setOnErrorListener { _, _, _ ->
                                    triggerFinish()
                                    true
                                }
                                mp.prepareAsync()
                            } catch (_: Exception) {
                                triggerFinish()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            st: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            applyCenterCrop(width, height)
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            releasePlayer()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    }
                }
            }
        )
    }
}
