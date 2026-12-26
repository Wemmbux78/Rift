package com.dipesht16.riftwalls.service

import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi

/** One-shot charging effects, shared by the live wallpaper and the Studio preview. */
class ChargingEffectRenderer {

    private var style = "off"
    private var t = 1f
    private var underDrawn = false
    private var node: RenderNode? = null
    private var recording: Canvas? = null
    private var shader: Any? = null

    fun set(newStyle: String, progress: Float) {
        style = if (progress >= 1f) "off" else newStyle
        t = progress.coerceIn(0f, 1f)
    }

    private val eased: Float get() = 1f - (1f - t) * (1f - t) * (1f - t)
    private val fade: Float
        get() = (t / 0.08f).coerceIn(0f, 1f) * ((1f - t) / 0.3f).coerceIn(0f, 1f)
    private val refracts: Boolean get() = style == "water_wave" || style == "shockwave"

    /** Refraction effect for the current frame, or null if not needed or unsupported. */
    fun refraction(w: Float, h: Float): RenderEffect? {
        if (Build.VERSION.SDK_INT < 33 || !refracts || w <= 0f || h <= 0f) return null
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
        s.setFloatUniform("strength", ((1f - t) / 0.3f).coerceIn(0f, 1f))
        s.setFloatUniform("ring", if (style == "shockwave") 1f else 0f)
        return RenderEffect.createRuntimeShaderEffect(s, "content")
    }

    /** Returns the canvas the wallpaper scene must be drawn into. */
    fun begin(surface: Canvas, w: Int, h: Int): Canvas {
        underDrawn = false
        recording = null
        if (Build.VERSION.SDK_INT >= 33 && refracts && surface.isHardwareAccelerated) {
            val n = node ?: RenderNode("charging").also { node = it }
            n.setPosition(0, 0, w, h)
            recording = n.beginRecording()
        }
        return recording ?: surface
    }

    fun end(surface: Canvas) {
        val scene = recording
        // Home Screen or no subject: draw the light over the wallpaper instead
        if (!underDrawn) behindSubject(scene ?: surface)
        val n = node
        if (scene != null && n != null && Build.VERSION.SDK_INT >= 33) {
            n.endRecording()
            n.setRenderEffect(refraction(surface.width.toFloat(), surface.height.toFloat()))
            surface.drawRenderNode(n)
            recording = null
        }
    }

    /** Aurora and shimmer light, drawn before the subject cutout. */
    fun behindSubject(canvas: Canvas) {
        underDrawn = true
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()
        val paint = Paint()
        if (Build.VERSION.SDK_INT >= 29) paint.blendMode = BlendMode.SCREEN
        when (style) {
            "aurora" -> {
                val y = h * (1.25f - 1.35f * eased)
                val a = fade
                paint.shader = LinearGradient(
                    0f, y - h * 0.22f, w * 0.35f, y + h * 0.28f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((110 * a).toInt(), 80, 255, 190),
                        Color.argb((130 * a).toInt(), 80, 160, 255),
                        Color.argb((90 * a).toInt(), 180, 100, 255),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
            }
            "shimmer" -> {
                paint.shader = band(h, (70 * fade).toInt())
                canvas.drawRect(0f, 0f, w, h, paint)
            }
        }
    }

    /** Lights up the clock digits as the shimmer passes. */
    fun digits(canvas: Canvas, h: Int, drawDigits: () -> Unit) {
        if (style != "shimmer" || Build.VERSION.SDK_INT < 29) return
        val count = canvas.saveLayer(null, null)
        drawDigits()
        val paint = Paint().apply {
            blendMode = BlendMode.SRC_IN
            shader = band(h.toFloat(), (255 * fade).toInt())
        }
        canvas.drawPaint(paint)
        canvas.restoreToCount(count)
    }

    private fun band(h: Float, alpha: Int): LinearGradient {
        val y = h * (1.15f - 1.3f * eased)
        return LinearGradient(
            0f, y - h * 0.09f, 0f, y + h * 0.09f,
            intArrayOf(Color.TRANSPARENT, Color.argb(alpha.coerceIn(0, 255), 255, 240, 200), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
    }

    private companion object {
        const val AGSL = """
            uniform shader content;
            uniform float2 size;
            uniform float travel;
            uniform float strength;
            uniform float ring;

            half4 main(float2 coord) {
                float2 origin = float2(size.x * 0.5, size.y);
                float2 delta = coord - origin;
                float d = length(delta);
                float width = size.x * mix(0.17, 0.065, ring);
                float front = travel * (length(float2(size.x * 0.5, size.y)) + 2.0 * width) - width;
                float x = (d - front) / width;
                float wave = sin(x * mix(4.7, 3.14, ring)) * exp(-x * x);
                float2 dir = delta / max(d, 1.0);
                float2 p = clamp(coord - dir * wave * size.x * mix(0.035, 0.025, ring) * strength,
                                 float2(0.5), size - float2(0.5));
                half4 c = content.eval(p);
                float edge = x + 0.35;
                float glint = exp(-edge * edge * 14.0) * mix(0.16, 0.11, ring) * strength;
                c.rgb = min(c.rgb + half3(half(glint)), half3(1.0));
                return c;
            }
        """
    }
}
