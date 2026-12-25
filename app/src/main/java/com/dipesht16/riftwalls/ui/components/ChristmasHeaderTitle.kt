package com.dipesht16.riftwalls.ui.components

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dipesht16.riftwalls.ui.theme.AppColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Festive header text with volumetric 3D snow caps on letters, a 3D velvet Santa hat
 * perched on the final non-space character, and rotating crystalline snowflakes.
 */
@Composable
fun ChristmasHeaderTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
    fontSize: TextUnit = 26.sp,
    fontWeight: FontWeight? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    color: Color = AppColors.TextPrimary
) {
    var textLayout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val infiniteTransition = rememberInfiniteTransition(label = "xmasSnow")
    val snowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowPhase"
    )
    val scaleFactor = (fontSize.value / 26f).coerceIn(0.72f, 1.0f)
    val density = LocalDensity.current
    val fontFamilyResolver = LocalFontFamilyResolver.current
    val resolvedTypefaceState = remember(fontFamily, fontWeight) {
        fontFamilyResolver.resolve(
            fontFamily = fontFamily,
            fontWeight = fontWeight ?: FontWeight.Normal
        )
    }
    val measurePaint = remember(resolvedTypefaceState.value, fontSize, letterSpacing, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = resolvedTypefaceState.value as? Typeface ?: Typeface.DEFAULT
            textSize = with(density) { fontSize.toPx() }
            if (letterSpacing.isSp) {
                this.letterSpacing = letterSpacing.value / fontSize.value
            }
        }
    }
    val inkRect = remember { Rect() }

    Box(
        modifier = modifier.padding(top = 4.dp, end = 10.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            onTextLayout = { textLayout = it }
        )

        Canvas(modifier = Modifier.matchParentSize()) {
            val layout = textLayout ?: return@Canvas
            if (layout.lineCount == 0) return@Canvas
            val baselineY = layout.getLineBaseline(0)
            val hatIdx = text.indexOfLast { !it.isWhitespace() }

            fun charInkBounds(index: Int): androidx.compose.ui.geometry.Rect? {
                val slotBox = runCatching { layout.getBoundingBox(index) }.getOrNull() ?: return null
                measurePaint.getTextBounds(text, index, index + 1, inkRect)
                if (inkRect.isEmpty) return null
                return androidx.compose.ui.geometry.Rect(
                    left = slotBox.left + inkRect.left,
                    top = baselineY + inkRect.top,
                    right = slotBox.left + inkRect.right,
                    bottom = baselineY + inkRect.bottom
                )
            }

            // 1. Volumetric 3D snow caps with contact shadows & organic drips per letter
            for (i in text.indices) {
                val ch = text[i]
                if (ch.isWhitespace() || i == hatIdx) continue
                val bounds = charInkBounds(i) ?: continue
                if (bounds.width <= 1f || bounds.height <= 1f) continue

                val padX = (bounds.width * 0.12f).coerceAtLeast(1.0.dp.toPx() * scaleFactor)
                val left = bounds.left - padX
                val right = bounds.right + padX
                val midX = (left + right) * 0.5f
                val puffH = (bounds.height * 0.14f).coerceIn(2.0.dp.toPx(), 4.2.dp.toPx())
                val capTop = bounds.top - puffH
                val dripY = bounds.top + puffH * 0.85f

                val snowPath = Path().apply {
                    moveTo(left, bounds.top + 1.4.dp.toPx() * scaleFactor)
                    cubicTo(
                        left - 0.5.dp.toPx() * scaleFactor, capTop + puffH * 0.15f,
                        left + (midX - left) * 0.55f, capTop - 0.8.dp.toPx() * scaleFactor,
                        midX, capTop + 0.5.dp.toPx() * scaleFactor
                    )
                    cubicTo(
                        midX + (right - midX) * 0.45f, capTop - 0.9.dp.toPx() * scaleFactor,
                        right + 0.5.dp.toPx() * scaleFactor, capTop + puffH * 0.2f,
                        right, bounds.top + 1.3.dp.toPx() * scaleFactor
                    )
                    cubicTo(
                        right - padX * 0.15f, dripY + 1.2.dp.toPx() * scaleFactor,
                        midX + (right - midX) * 0.35f, bounds.top + 1.0.dp.toPx() * scaleFactor,
                        midX, dripY * 0.5f + bounds.top * 0.5f + 0.6.dp.toPx() * scaleFactor
                    )
                    cubicTo(
                        left + (midX - left) * 0.45f, bounds.top + 0.8.dp.toPx() * scaleFactor,
                        left + padX * 0.2f, dripY + 0.9.dp.toPx() * scaleFactor,
                        left, bounds.top + 1.4.dp.toPx() * scaleFactor
                    )
                    close()
                }

                // Contact shadow cast onto the letter directly beneath the snow
                val shadowOffsetPx = 1.6.dp.toPx() * scaleFactor
                withTransform({ translate(top = shadowOffsetPx) }) {
                    drawPath(path = snowPath, color = Color.Black.copy(alpha = 0.42f))
                }

                // 3D volumetric snow body (bright top highlight -> cool icy underside)
                val snowVolumeBrush = Brush.verticalGradient(
                    0.0f to Color.White,
                    0.55f to Color(0xFFEAF4FF),
                    1.0f to Color(0xFFB3CDE6),
                    startY = capTop,
                    endY = dripY + 1.2.dp.toPx() * scaleFactor
                )
                drawPath(path = snowPath, brush = snowVolumeBrush)

                // Crisp top-left highlight ridge
                val highlightPath = Path().apply {
                    moveTo(left + 1.5.dp.toPx() * scaleFactor, bounds.top - 0.3.dp.toPx() * scaleFactor)
                    quadraticTo(
                        midX,
                        capTop - 0.2.dp.toPx() * scaleFactor,
                        right - 1.5.dp.toPx() * scaleFactor,
                        bounds.top - 0.2.dp.toPx() * scaleFactor
                    )
                }
                drawPath(
                    path = highlightPath,
                    color = Color.White.copy(alpha = 0.9f),
                    style = Stroke(
                        width = 0.9.dp.toPx() * scaleFactor,
                        cap = StrokeCap.Round
                    )
                )
            }

            // 2. 3D Velvet Santa Hat perched on the final non-space character
            if (hatIdx >= 0) {
                val hatBounds = charInkBounds(hatIdx)
                if (hatBounds != null && hatBounds.width > 1f) {
                    val hatW = (hatBounds.width * 1.55f).coerceIn(15.dp.toPx(), 30.dp.toPx())
                    val hatH = hatW * 0.88f
                    val pivotX = hatBounds.center.x + 0.8.dp.toPx() * scaleFactor
                    val pivotY = hatBounds.top + 2.2.dp.toPx() * scaleFactor

                    // Contact shadow on top of the final letter
                    drawOval(
                        color = Color.Black.copy(alpha = 0.45f),
                        topLeft = Offset(hatBounds.left - 1.dp.toPx(), hatBounds.top - 0.5.dp.toPx()),
                        size = Size(hatBounds.width + 2.dp.toPx(), 4.dp.toPx() * scaleFactor)
                    )

                    withTransform({
                        translate(left = pivotX - hatW * 0.44f, top = pivotY - hatH * 0.82f)
                        rotate(degrees = 16f, pivot = Offset(hatW * 0.44f, hatH * 0.82f))
                    }) {
                        val redBody = Path().apply {
                            moveTo(hatW * 0.14f, hatH * 0.72f)
                            cubicTo(
                                hatW * 0.16f, hatH * 0.22f,
                                hatW * 0.54f, hatH * 0.02f,
                                hatW * 0.88f, hatH * 0.30f
                            )
                            cubicTo(
                                hatW * 0.74f, hatH * 0.40f,
                                hatW * 0.70f, hatH * 0.56f,
                                hatW * 0.76f, hatH * 0.72f
                            )
                            close()
                        }
                        val velvetBrush = Brush.linearGradient(
                            0.0f to Color(0xFFFF5C6A),
                            0.48f to Color(0xFFD92334),
                            1.0f to Color(0xFF7A0C18),
                            start = Offset(hatW * 0.15f, hatH * 0.08f),
                            end = Offset(hatW * 0.82f, hatH * 0.75f)
                        )
                        drawPath(path = redBody, brush = velvetBrush)

                        // Subtle fold crease shadow near the drooping tip
                        val creasePath = Path().apply {
                            moveTo(hatW * 0.55f, hatH * 0.22f)
                            quadraticTo(hatW * 0.66f, hatH * 0.36f, hatW * 0.72f, hatH * 0.48f)
                        }
                        drawPath(
                            path = creasePath,
                            color = Color(0xFF5A0710).copy(alpha = 0.45f),
                            style = Stroke(
                                width = 1.6.dp.toPx() * scaleFactor,
                                cap = StrokeCap.Round
                            )
                        )

                        // Fluffy 3D fur brim
                        val brimY = hatH * 0.72f
                        val brimBrush = Brush.verticalGradient(
                            0.0f to Color.White,
                            0.65f to Color(0xFFEAF2FA),
                            1.0f to Color(0xFFB5C7DA),
                            startY = brimY - hatH * 0.14f,
                            endY = brimY + hatH * 0.14f
                        )
                        val puffCenters = listOf(0.16f, 0.32f, 0.48f, 0.63f, 0.76f)
                        puffCenters.forEach { cx ->
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.22f),
                                radius = hatH * 0.125f,
                                center = Offset(hatW * cx, brimY + 1.2.dp.toPx() * scaleFactor)
                            )
                        }
                        puffCenters.forEachIndexed { idx, cx ->
                            val r = if (idx == 0 || idx == puffCenters.lastIndex) hatH * 0.11f else hatH * 0.13f
                            drawCircle(
                                brush = brimBrush,
                                radius = r,
                                center = Offset(hatW * cx, brimY)
                            )
                        }

                        // 3D shaded pom-pom
                        val pomCenter = Offset(hatW * 0.90f, hatH * 0.31f)
                        val pomRadius = hatW * 0.13f
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.28f),
                            radius = pomRadius,
                            center = Offset(pomCenter.x + 0.8.dp.toPx() * scaleFactor, pomCenter.y + 1.2.dp.toPx() * scaleFactor)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to Color.White,
                                0.62f to Color(0xFFE6EFF8),
                                1.0f to Color(0xFFAEBFD1),
                                center = Offset(pomCenter.x - pomRadius * 0.3f, pomCenter.y - pomRadius * 0.3f),
                                radius = pomRadius * 1.25f
                            ),
                            radius = pomRadius,
                            center = pomCenter
                        )
                    }
                }
            }

            // 3. 3D rotating crystalline snowflakes around the header
            val flakes = listOf(
                Triple(0.08f, 0.0f, 4.4.dp.toPx() * scaleFactor),
                Triple(0.34f, 0.38f, 3.6.dp.toPx() * scaleFactor),
                Triple(0.62f, 0.18f, 4.2.dp.toPx() * scaleFactor),
                Triple(0.84f, 0.62f, 3.4.dp.toPx() * scaleFactor)
            )
            flakes.forEachIndexed { idx, (xFrac, phaseOffset, r) ->
                val p = (snowPhase + phaseOffset) % 1f
                val fx = size.width * xFrac + sin(p * Math.PI * 2.0).toFloat() * 4.dp.toPx() * scaleFactor
                val fy = -6.dp.toPx() * scaleFactor + p * (size.height + 14.dp.toPx() * scaleFactor)
                val alpha = (sin(p * Math.PI).toFloat()).coerceIn(0f, 1f) * 0.88f
                val rotDeg = p * 120f * (if (idx % 2 == 0) 1f else -1f)

                withTransform({
                    translate(left = fx, top = fy)
                    rotate(degrees = rotDeg, pivot = Offset.Zero)
                }) {
                    val shadowColor = Color.Black.copy(alpha = alpha * 0.38f)
                    val armBrush = Brush.radialGradient(
                        0.0f to Color.White.copy(alpha = alpha),
                        0.55f to Color(0xFFD8EEFF).copy(alpha = alpha * 0.95f),
                        1.0f to Color(0xFF9AC5EB).copy(alpha = alpha * 0.75f),
                        center = Offset.Zero,
                        radius = r * 1.15f
                    )
                    val shadowOff = 0.8.dp.toPx() * scaleFactor
                    for (arm in 0 until 6) {
                        val angleRad = Math.toRadians(arm * 60.0)
                        val cosA = cos(angleRad).toFloat()
                        val sinA = sin(angleRad).toFloat()
                        val tip = Offset(cosA * r, sinA * r)
                        val branchBase = Offset(cosA * (r * 0.56f), sinA * (r * 0.56f))
                        val bAngle1 = angleRad + 0.55
                        val bAngle2 = angleRad - 0.55
                        val bLen = r * 0.36f
                        val b1 = Offset(branchBase.x + cos(bAngle1).toFloat() * bLen, branchBase.y + sin(bAngle1).toFloat() * bLen)
                        val b2 = Offset(branchBase.x + cos(bAngle2).toFloat() * bLen, branchBase.y + sin(bAngle2).toFloat() * bLen)

                        drawLine(
                            shadowColor,
                            Offset(shadowOff, shadowOff),
                            Offset(tip.x + shadowOff, tip.y + shadowOff),
                            strokeWidth = 1.1.dp.toPx() * scaleFactor,
                            cap = StrokeCap.Round
                        )
                        drawLine(armBrush, Offset.Zero, tip, strokeWidth = 1.0.dp.toPx() * scaleFactor, cap = StrokeCap.Round)
                        drawLine(armBrush, branchBase, b1, strokeWidth = 0.75.dp.toPx() * scaleFactor, cap = StrokeCap.Round)
                        drawLine(armBrush, branchBase, b2, strokeWidth = 0.75.dp.toPx() * scaleFactor, cap = StrokeCap.Round)
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = r * 0.22f,
                        center = Offset.Zero
                    )
                }
            }
        }
    }
}
