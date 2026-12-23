package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Draws a bright glowing bundle of green 3D isometric paper cash bills (matching the reference image).
 */
fun DrawScope.drawGlowingCashBundle(
    center: Offset,
    billW: Float,
    billH: Float,
    amount: Long
) {
    if (amount <= 0L) return
    val layers = when {
        amount >= 100_000L -> 5
        amount >= 20_000L -> 4
        amount >= 5_000L -> 3
        amount >= 500L -> 2
        else -> 1
    }

    // Signature bright golden radial glow aura around cash bills
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xBBFFF04D), Color(0x44FFD400), Color.Transparent),
            center = center,
            radius = billW * 1.15f
        ),
        radius = billW * 1.15f,
        center = center
    )

    // Soft ground contact shadow
    drawOval(
        color = Color(0x3D2E2008),
        topLeft = Offset(center.x - billW * 0.56f, center.y + billH * 0.25f),
        size = Size(billW * 1.14f, billH * 0.85f)
    )

    val halfW = billW * 0.52f
    val halfH = billH * 0.42f
    repeat(layers) { i ->
        val cy = center.y - i * 5.2f
        val jx = if (i % 2 == 0) -1f else 1f
        val n = Offset(center.x + jx, cy - halfH)
        val e = Offset(center.x + halfW + jx, cy)
        val s = Offset(center.x + jx, cy + halfH)
        val w = Offset(center.x - halfW + jx, cy)
        val thickness = 4.6f

        // Left side wall
        val leftSide = Path().apply {
            moveTo(w.x, w.y); lineTo(s.x, s.y); lineTo(s.x, s.y + thickness); lineTo(w.x, w.y + thickness); close()
        }
        drawPath(leftSide, Color(0xFF288B38))
        // Right side wall
        val rightSide = Path().apply {
            moveTo(s.x, s.y); lineTo(e.x, e.y); lineTo(e.x, e.y + thickness); lineTo(s.x, s.y + thickness); close()
        }
        drawPath(rightSide, Color(0xFF1A6B27))
        // Glossy bright green bill top face
        val topFace = Path().apply {
            moveTo(n.x, n.y); lineTo(e.x, e.y); lineTo(s.x, s.y); lineTo(w.x, w.y); close()
        }
        drawPath(
            topFace,
            brush = Brush.linearGradient(listOf(Color(0xFF7CF76E), Color(0xFF34C749)), n, s)
        )
        drawPath(topFace, Color(0xFF165B21), style = Stroke(width = 1.2f))

        // Crisp white/cream cash band wrapping across the bill
        val strap = Path().apply {
            fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
            val p1 = lerp(w, n, 0.36f)
            val p2 = lerp(w, n, 0.64f)
            val p3 = lerp(s, e, 0.64f)
            val p4 = lerp(s, e, 0.36f)
            moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); lineTo(p4.x, p4.y); close()
        }
        drawPath(strap, Color(0xFFEFFFF0))
    }
}

/**
 * Draws stacked glossy 3D isometric red meat slabs with soft warm glow on the meat pickup pad.
 */
fun DrawScope.drawGlowingMeatStack(
    center: Offset,
    slabW: Float,
    slabH: Float,
    count: Int
) {
    if (count <= 0) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FF9E80), Color.Transparent),
            center = center,
            radius = slabW * 1.05f
        ),
        radius = slabW * 1.05f,
        center = center
    )
    drawOval(
        color = Color(0x3B40150D),
        topLeft = Offset(center.x - slabW * 0.56f, center.y + slabH * 0.25f),
        size = Size(slabW * 1.12f, slabH * 0.85f)
    )
    val layers = (count / 2).coerceIn(1, 5)
    val halfW = slabW * 0.5f
    val halfH = slabH * 0.42f
    repeat(layers) { i ->
        val cy = center.y - i * 4.8f
        val n = Offset(center.x, cy - halfH)
        val e = Offset(center.x + halfW, cy)
        val s = Offset(center.x, cy + halfH)
        val w = Offset(center.x - halfW, cy)
        val th = 4.2f
        val lWall = Path().apply { moveTo(w.x, w.y); lineTo(s.x, s.y); lineTo(s.x, s.y + th); lineTo(w.x, w.y + th); close() }
        val rWall = Path().apply { moveTo(s.x, s.y); lineTo(e.x, e.y); lineTo(e.x, e.y + th); lineTo(s.x, s.y + th); close() }
        val top = Path().apply { moveTo(n.x, n.y); lineTo(e.x, e.y); lineTo(s.x, s.y); lineTo(w.x, w.y); close() }
        drawPath(lWall, Color(0xFF9C241E))
        drawPath(rWall, Color(0xFF731914))
        drawPath(top, Brush.linearGradient(listOf(Color(0xFFFF6D60), Color(0xFFD63B30)), n, s))
        drawPath(top, Color(0xFF61130E), style = Stroke(width = 1.1f))
        drawCircle(Color(0xFFFFEAE3), radius = halfH * 0.34f, center = Offset(center.x - halfW * 0.14f, cy))
    }
}

/**
 * Draws stacked glossy 3D isometric farm product crates (Milk bottles, Eggs, Wool, Fur)
 * with a crisp warm aura so players immediately spot ready items to collect.
 */
fun DrawScope.drawGlowingProductCrates(
    center: Offset,
    crateW: Float,
    crateH: Float,
    milk: Int,
    eggs: Int,
    wool: Int,
    fur: Int
) {
    val total = milk + eggs + wool + fur
    if (total <= 0) return

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xAAFFFFFF), Color(0x5575E0FF), Color.Transparent),
            center = center,
            radius = crateW * 1.15f
        ),
        radius = crateW * 1.15f,
        center = center
    )
    drawOval(
        color = Color(0x3B1D2D36),
        topLeft = Offset(center.x - crateW * 0.56f, center.y + crateH * 0.25f),
        size = Size(crateW * 1.12f, crateH * 0.85f)
    )

    val colors = mutableListOf<Pair<Color, Color>>()
    if (milk > 0) colors.add(Color(0xFFFFFFFF) to Color(0xFF42A5F5))
    if (eggs > 0) colors.add(Color(0xFFFFF3C4) to Color(0xFFE6A23C))
    if (wool > 0) colors.add(Color(0xFFF5EFE6) to Color(0xFFBCA58C))
    if (fur > 0) colors.add(Color(0xFFFCE4EC) to Color(0xFFD68D6A))

    val layers = (total / 2).coerceIn(1, 5)
    val halfW = crateW * 0.50f
    val halfH = crateH * 0.42f
    repeat(layers) { i ->
        val (topCol, sideCol) = colors[i % colors.size]
        val cy = center.y - i * 5.2f
        val n = Offset(center.x, cy - halfH)
        val e = Offset(center.x + halfW, cy)
        val s = Offset(center.x, cy + halfH)
        val w = Offset(center.x - halfW, cy)
        val th = 5.0f
        val lWall = Path().apply { moveTo(w.x, w.y); lineTo(s.x, s.y); lineTo(s.x, s.y + th); lineTo(w.x, w.y + th); close() }
        val rWall = Path().apply { moveTo(s.x, s.y); lineTo(e.x, e.y); lineTo(e.x, e.y + th); lineTo(s.x, s.y + th); close() }
        val top = Path().apply { moveTo(n.x, n.y); lineTo(e.x, e.y); lineTo(s.x, s.y); lineTo(w.x, w.y); close() }
        drawPath(lWall, sideCol)
        drawPath(rWall, Color(0xFF0F3B4A).copy(alpha = 0.72f))
        drawPath(top, topCol)
        drawPath(top, Color(0xFF154354), style = Stroke(width = 1.15f))
        drawCircle(sideCol, radius = halfH * 0.30f, center = Offset(center.x, cy))
    }
}

/**
 * Draws a cute rounded 3D customer waiting inside the orange meat selling market pen.
 */
fun DrawScope.drawGlossyCustomer(foot: Offset, shirtTop: Color, shirtBottom: Color, bob: Float) {
    drawOval(Color(0x452A1D08), Offset(foot.x - 9f, foot.y - 4f), Size(18f, 8f))
    // Cute rounded torso
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(shirtTop, shirtBottom), foot.y - 20f + bob, foot.y - 2f + bob),
        topLeft = Offset(foot.x - 7f, foot.y - 20f + bob),
        size = Size(14f, 17f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = Color(0x44000000),
        topLeft = Offset(foot.x - 7f, foot.y - 20f + bob),
        size = Size(14f, 17f),
        cornerRadius = CornerRadius(7f, 7f),
        style = Stroke(width = 1.2f)
    )
    // Glossy peach head
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFDFB8), Color(0xFFE09F6C)),
            Offset(foot.x - 2f, foot.y - 27f + bob),
            9f
        ),
        radius = 6.5f,
        center = Offset(foot.x, foot.y - 25f + bob)
    )
    drawCircle(Color(0xFF8C5A33), 6.5f, Offset(foot.x, foot.y - 25f + bob), style = Stroke(width = 1.1f))
}

/**
 * Glossy 3D toy farmer character matching the user's reference image:
 * round glossy peach head, bright royal-blue overalls, chunky brown shoes,
 * swinging arms & legs, carrying meat cuts (or glowing cash when idle on cash pad!).
 */
@Composable
fun SimplePlayerSprite(
    isMoving: Boolean,
    facingRight: Boolean,
    walkPhase: Float,
    carriedMeatCount: Int,
    carriedProductCount: Int = 0,
    isActionActive: Boolean = false,
    sizeDp: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val swing = if (isMoving) sin(walkPhase) * 28f else 0f
        val bob = if (isMoving) -abs(sin(walkPhase)) * (h * 0.06f) else sin(walkPhase * 0.4f) * (h * 0.015f)
        val faceDir = if (facingRight) 1f else -1f

        // Ground contact shadow
        drawOval(Color(0x523D280A), Offset(cx - w * 0.25f, h * 0.85f), Size(w * 0.54f, h * 0.14f))

        val skinBright = Color(0xFFFFDFB3)
        val skinMid = Color(0xFFEDB482)
        val skinOutline = Color(0xFF8F5A32)
        val overallLight = Color(0xFF4CA6FF)
        val overallDark = Color(0xFF1A6FD1)
        val overallOutline = Color(0xFF13488C)
        val shoeColor = Color(0xFF5D3A21)

        // Back leg + brown boot
        rotate(degrees = -swing, pivot = Offset(cx - w * 0.09f, h * 0.65f + bob)) {
            drawLine(overallDark, Offset(cx - w * 0.09f, h * 0.65f + bob), Offset(cx - w * 0.10f, h * 0.86f + bob), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
            drawRoundRect(
                color = shoeColor,
                topLeft = Offset(cx - w * 0.16f + faceDir * w * 0.02f, h * 0.83f + bob),
                size = Size(w * 0.15f, h * 0.085f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        // Front leg + brown boot
        rotate(degrees = swing, pivot = Offset(cx + w * 0.09f, h * 0.65f + bob)) {
            drawLine(overallLight, Offset(cx + w * 0.09f, h * 0.65f + bob), Offset(cx + w * 0.10f, h * 0.86f + bob), strokeWidth = w * 0.125f, cap = StrokeCap.Round)
            drawRoundRect(
                color = Color(0xFF4D2D17),
                topLeft = Offset(cx + w * 0.02f + faceDir * w * 0.02f, h * 0.83f + bob),
                size = Size(w * 0.155f, h * 0.088f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }

        val carrying = carriedMeatCount > 0 || carriedProductCount > 0
        // Back arm (raises smoothly when carrying crates or feeding/watering!)
        val backArmAngle = when {
            isActionActive -> -75f * faceDir + sin(walkPhase * 4f) * 18f
            carrying -> -52f * faceDir
            else -> swing * 0.85f
        }
        rotate(degrees = backArmAngle, pivot = Offset(cx - w * 0.16f, h * 0.45f + bob)) {
            drawLine(skinMid, Offset(cx - w * 0.16f, h * 0.45f + bob), Offset(cx - w * 0.25f, h * 0.62f + bob), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
            drawCircle(skinBright, w * 0.055f, Offset(cx - w * 0.25f, h * 0.63f + bob))
        }

        // Chunky glossy 3D blue overalls torso
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(overallLight, overallDark), h * 0.37f + bob, h * 0.69f + bob),
            topLeft = Offset(cx - w * 0.19f, h * 0.38f + bob),
            size = Size(w * 0.38f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        drawRoundRect(
            color = overallOutline,
            topLeft = Offset(cx - w * 0.19f, h * 0.38f + bob),
            size = Size(w * 0.38f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = 1.8f)
        )
        // Overall gold buttons
        drawCircle(Color(0xFFFFD84D), w * 0.025f, Offset(cx - w * 0.09f, h * 0.46f + bob))
        drawCircle(Color(0xFFFFD84D), w * 0.025f, Offset(cx + w * 0.09f, h * 0.46f + bob))

        // Glossy big cute rounded 3D peach head (toy proportion matching reference!)
        val headY = h * 0.24f + bob
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0D4), skinBright, skinMid),
                center = Offset(cx - w * 0.06f, headY - h * 0.06f),
                radius = w * 0.28f
            ),
            radius = w * 0.19f,
            center = Offset(cx, headY)
        )
        // Soft glossy highlight reflection on forehead
        drawOval(
            color = Color(0x88FFFFFF),
            topLeft = Offset(cx - w * 0.11f, headY - w * 0.135f),
            size = Size(w * 0.11f, w * 0.06f)
        )
        drawCircle(skinOutline, w * 0.19f, Offset(cx, headY), style = Stroke(width = 1.7f))

        // Friendly cute eyes facing movement direction
        val eyeShift = faceDir * w * 0.045f
        drawCircle(Color(0xFF2B1A0E), w * 0.024f, Offset(cx - w * 0.05f + eyeShift, headY + w * 0.02f))
        drawCircle(Color(0xFF2B1A0E), w * 0.024f, Offset(cx + w * 0.05f + eyeShift, headY + w * 0.02f))

        // Front arm
        val frontArmAngle = when {
            isActionActive -> 75f * faceDir - sin(walkPhase * 4f) * 18f
            carrying -> 52f * faceDir
            else -> -swing * 0.85f
        }
        rotate(degrees = frontArmAngle, pivot = Offset(cx + w * 0.16f, h * 0.45f + bob)) {
            drawLine(skinBright, Offset(cx + w * 0.16f, h * 0.45f + bob), Offset(cx + w * 0.25f, h * 0.62f + bob), strokeWidth = w * 0.095f, cap = StrokeCap.Round)
            drawCircle(skinBright, w * 0.056f, Offset(cx + w * 0.25f, h * 0.63f + bob))
        }

        // Stacked farm products (milk/eggs/wool/fur) or meat slabs carried overhead!
        if (carriedProductCount > 0) {
            drawGlowingProductCrates(
                center = Offset(cx, h * 0.04f + bob),
                crateW = w * 0.44f,
                crateH = h * 0.16f,
                milk = carriedProductCount,
                eggs = if (carriedProductCount >= 2) 1 else 0,
                wool = if (carriedProductCount >= 3) 1 else 0,
                fur = 0
            )
        } else if (carriedMeatCount > 0) {
            drawGlowingMeatStack(
                center = Offset(cx, h * 0.05f + bob),
                slabW = w * 0.44f,
                slabH = h * 0.16f,
                count = carriedMeatCount
            )
        }
    }
}

/**
 * Translucent white virtual analog joystick matching the EXACT style in the user's reference image:
 * thin crisp white outer ring, 4 directional triangles (▲ ▼ ◄ ►), soft solid white thumb knob.
 */
@Composable
fun VirtualJoystick(
    onDirectionChanged: (Offset) -> Unit,
    sizeDp: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        modifier = modifier
            .size(sizeDp)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onDirectionChanged(Offset.Zero)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onDirectionChanged(Offset.Zero)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val maxRadius = (size.width * 0.30f).coerceAtLeast(1f)
                        val candidate = knobOffset + dragAmount
                        val dist = hypot(candidate.x, candidate.y)
                        val clamped = if (dist > maxRadius) {
                            Offset(candidate.x / dist * maxRadius, candidate.y / dist * maxRadius)
                        } else candidate
                        knobOffset = clamped
                        onDirectionChanged(Offset(clamped.x / maxRadius, clamped.y / maxRadius))
                    }
                )
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.width * 0.47f
        val knobR = size.width * 0.19f

        // Translucent frosted white outer pad
        drawCircle(Color(0x38FFFFFF), outerR, center)
        drawCircle(Color(0xCCFFFFFF), outerR, center, style = Stroke(width = 2.2f))

        // 4 subtle directional arrow triangles (▲ ▼ ◄ ►)
        val arrowDist = outerR * 0.72f
        val arrowSz = size.width * 0.055f
        val arrowColor = Color(0xBBFFFFFF)
        // Up
        drawPath(Path().apply {
            moveTo(center.x, center.y - arrowDist - arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            close()
        }, arrowColor)
        // Down
        drawPath(Path().apply {
            moveTo(center.x, center.y + arrowDist + arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            close()
        }, arrowColor)
        // Left
        drawPath(Path().apply {
            moveTo(center.x - arrowDist - arrowSz, center.y)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }, arrowColor)
        // Right
        drawPath(Path().apply {
            moveTo(center.x + arrowDist + arrowSz, center.y)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }, arrowColor)

        // Crisp soft-white center thumb knob
        val knobCenter = center + knobOffset
        drawCircle(Color(0x44000000), knobR, Offset(knobCenter.x, knobCenter.y + 3f))
        drawCircle(Color(0xE8F5F7F2), knobR, knobCenter)
        drawCircle(Color(0xFFFFFFFF), knobR, knobCenter, style = Stroke(width = 1.6f))
    }
}
