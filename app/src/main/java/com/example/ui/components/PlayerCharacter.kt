package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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

        // Warm Sudanese skin tone + crisp white Jalabiya + brown Markoub sandals
        val skinBright = Color(0xFFE0AB7D)
        val skinMid = Color(0xFFBC8050)
        val skinOutline = Color(0xFF6B4021)
        val jellabiyaLight = Color(0xFFFFFFFF)
        val jellabiyaMid = Color(0xFFF3EFE6)
        val jellabiyaShade = Color(0xFFD9D0C0)
        val jellabiyaOutline = Color(0xFF8C7E6B)
        val markoubColor = Color(0xFF6B3A1E)

        // Back foot (traditional brown Sudanese Markoub peeking beneath the Jalabiya)
        rotate(degrees = -swing * 0.7f, pivot = Offset(cx - w * 0.09f, h * 0.74f + bob)) {
            drawRoundRect(
                color = markoubColor,
                topLeft = Offset(cx - w * 0.16f + faceDir * w * 0.02f, h * 0.83f + bob),
                size = Size(w * 0.155f, h * 0.082f),
                cornerRadius = CornerRadius(7f, 7f)
            )
        }
        // Front foot (traditional brown Sudanese Markoub)
        rotate(degrees = swing * 0.7f, pivot = Offset(cx + w * 0.09f, h * 0.74f + bob)) {
            drawRoundRect(
                color = Color(0xFF522A14),
                topLeft = Offset(cx + w * 0.015f + faceDir * w * 0.02f, h * 0.835f + bob),
                size = Size(w * 0.16f, h * 0.084f),
                cornerRadius = CornerRadius(7f, 7f)
            )
        }

        val carrying = carriedMeatCount > 0 || carriedProductCount > 0
        // Back arm with flowing white Jalabiya wide sleeve
        val backArmAngle = when {
            isActionActive -> -75f * faceDir + sin(walkPhase * 4f) * 18f
            carrying -> -52f * faceDir
            else -> swing * 0.8f
        }
        rotate(degrees = backArmAngle, pivot = Offset(cx - w * 0.16f, h * 0.45f + bob)) {
            drawLine(jellabiyaShade, Offset(cx - w * 0.16f, h * 0.45f + bob), Offset(cx - w * 0.25f, h * 0.59f + bob), strokeWidth = w * 0.125f, cap = StrokeCap.Round)
            drawLine(jellabiyaMid, Offset(cx - w * 0.16f, h * 0.445f + bob), Offset(cx - w * 0.245f, h * 0.58f + bob), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            drawCircle(skinMid, w * 0.052f, Offset(cx - w * 0.255f, h * 0.62f + bob))
        }

        // Flowing white Sudanese Jalabiya (full-length A-line robe from shoulders to ankles!)
        val hemSway = if (isMoving) sin(walkPhase) * w * 0.03f else 0f
        val robePath = Path().apply {
            moveTo(cx - w * 0.17f, h * 0.39f + bob)
            lineTo(cx + w * 0.17f, h * 0.39f + bob)
            lineTo(cx + w * 0.245f + hemSway, h * 0.82f + bob)
            quadraticTo(cx + hemSway * 0.5f, h * 0.865f + bob, cx - w * 0.245f + hemSway, h * 0.82f + bob)
            close()
        }
        drawPath(
            robePath,
            brush = Brush.horizontalGradient(
                colors = listOf(jellabiyaShade, jellabiyaLight, jellabiyaMid),
                startX = cx - w * 0.25f,
                endX = cx + w * 0.25f
            )
        )
        drawPath(robePath, jellabiyaOutline, style = Stroke(width = 1.6f))

        // Subtle soft vertical drape fold shading along the Jalabiya
        drawLine(
            color = Color(0x389B8B74),
            start = Offset(cx - w * 0.09f, h * 0.56f + bob),
            end = Offset(cx - w * 0.13f + hemSway, h * 0.81f + bob),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0x309B8B74),
            start = Offset(cx + w * 0.10f, h * 0.56f + bob),
            end = Offset(cx + w * 0.13f + hemSway, h * 0.81f + bob),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round
        )

        // Traditional Sudanese V-neck collar & buttoned chest placket
        val neckX = cx + faceDir * w * 0.015f
        drawLine(jellabiyaOutline, Offset(neckX - w * 0.055f, h * 0.39f + bob), Offset(neckX, h * 0.455f + bob), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(jellabiyaOutline, Offset(neckX + w * 0.055f, h * 0.39f + bob), Offset(neckX, h * 0.455f + bob), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(jellabiyaOutline, Offset(neckX, h * 0.455f + bob), Offset(neckX, h * 0.56f + bob), strokeWidth = 1.5f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFCBBBA0), w * 0.018f, Offset(neckX, h * 0.485f + bob))
        drawCircle(Color(0xFFCBBBA0), w * 0.018f, Offset(neckX, h * 0.535f + bob))

        // Glossy big cute rounded 3D head
        val headY = h * 0.275f + bob
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF3C69E), skinBright, skinMid),
                center = Offset(cx - w * 0.05f, headY - h * 0.04f),
                radius = w * 0.26f
            ),
            radius = w * 0.165f,
            center = Offset(cx, headY)
        )
        drawCircle(skinOutline, w * 0.165f, Offset(cx, headY), style = Stroke(width = 1.5f))

        // Friendly cute eyes & warm little smile facing movement direction
        val eyeShift = faceDir * w * 0.042f
        drawCircle(Color(0xFF23150B), w * 0.023f, Offset(cx - w * 0.045f + eyeShift, headY + w * 0.018f))
        drawCircle(Color(0xFF23150B), w * 0.023f, Offset(cx + w * 0.045f + eyeShift, headY + w * 0.018f))
        drawLine(
            color = Color(0xFF5E3119),
            start = Offset(cx - w * 0.032f + eyeShift, headY + w * 0.072f),
            end = Offset(cx + w * 0.032f + eyeShift, headY + w * 0.072f),
            strokeWidth = 1.7f,
            cap = StrokeCap.Round
        )

        // Iconic layered white Sudanese Imma (عمّة بيضاء) wrapped proudly on his head!
        val turbanCy = headY - w * 0.105f
        // Lower wrap band
        drawOval(
            brush = Brush.verticalGradient(listOf(jellabiyaLight, jellabiyaShade), turbanCy - w * 0.09f, turbanCy + w * 0.09f),
            topLeft = Offset(cx - w * 0.215f, turbanCy - w * 0.075f),
            size = Size(w * 0.43f, w * 0.17f)
        )
        drawOval(jellabiyaOutline, Offset(cx - w * 0.215f, turbanCy - w * 0.075f), Size(w * 0.43f, w * 0.17f), style = Stroke(width = 1.4f))
        // Upper plump crown fold of the Imma
        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, jellabiyaMid, jellabiyaShade), turbanCy - w * 0.18f, turbanCy + w * 0.04f),
            topLeft = Offset(cx - w * 0.185f, turbanCy - w * 0.155f),
            size = Size(w * 0.37f, w * 0.18f)
        )
        drawOval(jellabiyaOutline, Offset(cx - w * 0.185f, turbanCy - w * 0.155f), Size(w * 0.37f, w * 0.18f), style = Stroke(width = 1.3f))
        // Crisp diagonal twist fold lines across the white turban cloth
        drawLine(Color(0x669B8B74), Offset(cx - w * 0.13f, turbanCy - w * 0.09f), Offset(cx + w * 0.12f, turbanCy - w * 0.01f), 1.5f, cap = StrokeCap.Round)
        drawLine(Color(0x669B8B74), Offset(cx - w * 0.14f, turbanCy + w * 0.01f), Offset(cx + w * 0.13f, turbanCy - w * 0.08f), 1.5f, cap = StrokeCap.Round)
        // Bright sunlit top highlight on the Imma
        drawOval(Color(0xBBFFFFFF), Offset(cx - w * 0.09f, turbanCy - w * 0.125f), Size(w * 0.14f, w * 0.055f))
        // Cute short cloth end ("ذيل العمّة") tucked cleanly on the trailing side
        val tailX = cx - faceDir * w * 0.21f
        drawOval(jellabiyaMid, Offset(tailX - w * 0.04f, turbanCy - w * 0.01f), Size(w * 0.08f, w * 0.14f))
        drawOval(jellabiyaOutline, Offset(tailX - w * 0.04f, turbanCy - w * 0.01f), Size(w * 0.08f, w * 0.14f), style = Stroke(width = 1.1f))

        // Front arm with flowing white Jalabiya wide sleeve
        val frontArmAngle = when {
            isActionActive -> 75f * faceDir - sin(walkPhase * 4f) * 18f
            carrying -> 52f * faceDir
            else -> -swing * 0.8f
        }
        rotate(degrees = frontArmAngle, pivot = Offset(cx + w * 0.16f, h * 0.45f + bob)) {
            drawLine(jellabiyaShade, Offset(cx + w * 0.16f, h * 0.45f + bob), Offset(cx + w * 0.25f, h * 0.59f + bob), strokeWidth = w * 0.125f, cap = StrokeCap.Round)
            drawLine(jellabiyaLight, Offset(cx + w * 0.16f, h * 0.445f + bob), Offset(cx + w * 0.245f, h * 0.58f + bob), strokeWidth = w * 0.092f, cap = StrokeCap.Round)
            drawCircle(skinBright, w * 0.054f, Offset(cx + w * 0.255f, h * 0.62f + bob))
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
    val arrowPath = remember { Path() }

    Canvas(
        modifier = modifier
            .size(sizeDp)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = (size.width * 0.31f).coerceAtLeast(1f)

                    fun updateThumb(pos: Offset) {
                        val rel = pos - center
                        val dist = hypot(rel.x, rel.y)
                        val clamped = if (dist > maxRadius) {
                            Offset(rel.x / dist * maxRadius, rel.y / dist * maxRadius)
                        } else rel
                        knobOffset = clamped
                        onDirectionChanged(Offset(clamped.x / maxRadius, clamped.y / maxRadius))
                    }

                    down.consume()
                    updateThumb(down.position)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        updateThumb(change.position)
                    }
                    knobOffset = Offset.Zero
                    onDirectionChanged(Offset.Zero)
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.width * 0.47f
        val knobR = size.width * 0.19f

        // Translucent frosted white outer pad
        drawCircle(Color(0x38FFFFFF), outerR, center)
        drawCircle(Color(0xCCFFFFFF), outerR, center, style = Stroke(width = 2.2f))

        // 4 subtle directional arrow triangles (▲ ▼ ◄ ►) using one reused Path
        val arrowDist = outerR * 0.72f
        val arrowSz = size.width * 0.055f
        val arrowColor = Color(0xBBFFFFFF)
        // Up
        arrowPath.apply {
            reset()
            moveTo(center.x, center.y - arrowDist - arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        // Down
        arrowPath.apply {
            reset()
            moveTo(center.x, center.y + arrowDist + arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        // Left
        arrowPath.apply {
            reset()
            moveTo(center.x - arrowDist - arrowSz, center.y)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        // Right
        arrowPath.apply {
            reset()
            moveTo(center.x + arrowDist + arrowSz, center.y)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }
        drawPath(arrowPath, arrowColor)

        // Crisp soft-white center thumb knob
        val knobCenter = center + knobOffset
        drawCircle(Color(0x44000000), knobR, Offset(knobCenter.x, knobCenter.y + 3f))
        drawCircle(Color(0xE8F5F7F2), knobR, knobCenter)
        drawCircle(Color(0xFFFFFFFF), knobR, knobCenter, style = Stroke(width = 1.6f))
    }
}

/**
 * Pure visual floating joystick drawn right under the player's finger when pressing
 * anywhere on the farm scene. Does not consume touch events itself.
 */
@Composable
fun FloatingJoystickOverlay(
    knobOffset: Offset,
    sizeDp: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val arrowPath = remember { Path() }
    Canvas(
        modifier = modifier
            .size(sizeDp)
            .testTag("virtual_joystick")
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.width * 0.46f
        val knobR = size.width * 0.19f

        // Soft glowing frosted ring so it looks clear on grass, sand, or wood
        drawCircle(Color(0x2E000000), outerR + 3f, Offset(center.x, center.y + 3f))
        drawCircle(Color(0x45FFFFFF), outerR, center)
        drawCircle(Color(0xDDFFFFFF), outerR, center, style = Stroke(width = 2.4f))

        val arrowDist = outerR * 0.72f
        val arrowSz = size.width * 0.055f
        val arrowColor = Color(0xCCFFFFFF)
        arrowPath.apply {
            reset()
            moveTo(center.x, center.y - arrowDist - arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y - arrowDist + arrowSz * 0.45f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        arrowPath.apply {
            reset()
            moveTo(center.x, center.y + arrowDist + arrowSz)
            lineTo(center.x - arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            lineTo(center.x + arrowSz * 0.85f, center.y + arrowDist - arrowSz * 0.45f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        arrowPath.apply {
            reset()
            moveTo(center.x - arrowDist - arrowSz, center.y)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x - arrowDist + arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }
        drawPath(arrowPath, arrowColor)
        arrowPath.apply {
            reset()
            moveTo(center.x + arrowDist + arrowSz, center.y)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y - arrowSz * 0.85f)
            lineTo(center.x + arrowDist - arrowSz * 0.45f, center.y + arrowSz * 0.85f)
            close()
        }
        drawPath(arrowPath, arrowColor)

        val knobCenter = center + knobOffset
        drawCircle(Color(0x55000000), knobR, Offset(knobCenter.x, knobCenter.y + 3f))
        drawCircle(Color(0xF0FFFDF5), knobR, knobCenter)
        drawCircle(Color(0xFFE0B42D), knobR, knobCenter, style = Stroke(width = 2.0f))
    }
}

