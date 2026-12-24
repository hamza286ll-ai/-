package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.WheatPlot
import com.example.data.WheatPlotState
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * True diagonal 3D isometric quadrilateral defined in clockwise order:
 * top (back), right, bottom (front), left.
 */
data class IsoQuad(
    val top: Offset,
    val right: Offset,
    val bottom: Offset,
    val left: Offset
) {
    val center: Offset
        get() = Offset(
            (top.x + right.x + bottom.x + left.x) * 0.25f,
            (top.y + right.y + bottom.y + left.y) * 0.25f
        )

    /** Bilinear interpolation with u: left->right(top->right), v: top->bottom(left->bottom). */
    fun pointAt(u: Float, v: Float): Offset {
        val topEdgeX = top.x + (right.x - top.x) * u
        val topEdgeY = top.y + (right.y - top.y) * u
        val botEdgeX = left.x + (bottom.x - left.x) * u
        val botEdgeY = left.y + (bottom.y - left.y) * u
        return Offset(
            topEdgeX + (botEdgeX - topEdgeX) * v,
            topEdgeY + (botEdgeY - topEdgeY) * v
        )
    }

    fun subQuad(u0: Float, v0: Float, u1: Float, v1: Float): IsoQuad = IsoQuad(
        top = pointAt(u0, v0),
        right = pointAt(u1, v0),
        bottom = pointAt(u1, v1),
        left = pointAt(u0, v1)
    )

    fun vertices(): List<Offset> = listOf(top, right, bottom, left)

    fun edges(): List<Pair<Offset, Offset>> = listOf(
        top to right,
        right to bottom,
        bottom to left,
        left to top
    )

    fun contains(p: Offset): Boolean {
        val c0 = (right.x - top.x) * (p.y - top.y) - (right.y - top.y) * (p.x - top.x)
        val c1 = (bottom.x - right.x) * (p.y - right.y) - (bottom.y - right.y) * (p.x - right.x)
        val c2 = (left.x - bottom.x) * (p.y - bottom.y) - (left.y - bottom.y) * (p.x - bottom.x)
        val c3 = (top.x - left.x) * (p.y - left.y) - (top.y - left.y) * (p.x - left.x)
        val hasPos = c0 > 0.001f || c1 > 0.001f || c2 > 0.001f || c3 > 0.001f
        val hasNeg = c0 < -0.001f || c1 < -0.001f || c2 < -0.001f || c3 < -0.001f
        return !(hasPos && hasNeg)
    }

    fun fillPath(target: Path, offsetY: Float = 0f, offsetX: Float = 0f): Path = target.apply {
        reset()
        moveTo(top.x + offsetX, top.y + offsetY)
        lineTo(right.x + offsetX, right.y + offsetY)
        lineTo(bottom.x + offsetX, bottom.y + offsetY)
        lineTo(left.x + offsetX, left.y + offsetY)
        close()
    }

    fun toPath(offsetY: Float = 0f, offsetX: Float = 0f): Path = fillPath(Path(), offsetY, offsetX)
}

private fun closestPointOnSegment(p: Offset, a: Offset, b: Offset): Offset {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val lenSq = abx * abx + aby * aby
    if (lenSq < 0.0001f) return a
    val t = (((p.x - a.x) * abx + (p.y - a.y) * aby) / lenSq).coerceIn(0f, 1f)
    return Offset(a.x + abx * t, a.y + aby * t)
}

/**
 * Smooth polygon sliding collision strictly keeping the player OUTSIDE
 * every diagonal 3D wooden corral and booth!
 */
fun resolveIsoQuadCollision(
    pos: Offset,
    radius: Float,
    blockers: List<IsoQuad>,
    worldW: Float,
    worldH: Float
): Offset {
    var x = pos.x.coerceIn(worldW * 0.04f, worldW * 0.96f)
    var y = pos.y.coerceIn(worldH * 0.08f, worldH * 0.93f)
    repeat(3) {
        val cur = Offset(x, y)
        for (quad in blockers) {
            val inside = quad.contains(cur)
            var bestDist = Float.MAX_VALUE
            var bestClosest = cur
            var a = quad.top
            var b = quad.right
            repeat(4) { edgeIdx ->
                when (edgeIdx) {
                    1 -> { a = quad.right; b = quad.bottom }
                    2 -> { a = quad.bottom; b = quad.left }
                    3 -> { a = quad.left; b = quad.top }
                }
                val c = closestPointOnSegment(cur, a, b)
                val d = hypot(cur.x - c.x, cur.y - c.y)
                if (d < bestDist) {
                    bestDist = d
                    bestClosest = c
                }
            }
            if (inside) {
                val dx = cur.x - quad.center.x
                val dy = cur.y - quad.center.y
                val edgeDirX = bestClosest.x - cur.x
                val edgeDirY = bestClosest.y - cur.y
                val eLen = sqrt(edgeDirX * edgeDirX + edgeDirY * edgeDirY)
                if (eLen > 0.001f) {
                    x = bestClosest.x + (edgeDirX / eLen) * radius
                    y = bestClosest.y + (edgeDirY / eLen) * radius
                } else {
                    val dLen = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                    x += (dx / dLen) * radius
                    y += (dy / dLen) * radius
                }
            } else if (bestDist < radius) {
                val dx = cur.x - bestClosest.x
                val dy = cur.y - bestClosest.y
                val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                val push = radius - bestDist
                x += (dx / len) * push
                y += (dy / len) * push
            }
        }
    }
    return Offset(
        x.coerceIn(worldW * 0.04f, worldW * 0.96f),
        y.coerceIn(worldH * 0.08f, worldH * 0.93f)
    )
}

/**
 * Draws a chunky beveled 3D diagonal wooden fence divider matching the exact lighting,
 * shadows, post caps, and rail thickness of img_farm_world_iso_3d.jpg!
 */
fun DrawScope.drawIsoWoodFenceSegment(
    start: Offset,
    end: Offset,
    postCount: Int = 4
) {
    val woodDark = Color(0xFF7A471A)
    val woodMid = Color(0xFFB57233)
    val woodLight = Color(0xFFE0A259)
    val woodCap = Color(0xFFF3C582)
    val shadowColor = Color(0x453B2405)

    // Cast ground shadow slightly down-right matching scene sunlight
    drawLine(shadowColor, Offset(start.x + 5f, start.y + 6f), Offset(end.x + 5f, end.y + 6f), strokeWidth = 10f, cap = StrokeCap.Round)

    // Double horizontal timber rails rising vertically in 3D space
    for (railH in listOf(-7f, -15f)) {
        drawLine(woodDark, Offset(start.x, start.y + railH + 2f), Offset(end.x, end.y + railH + 2f), strokeWidth = 5.4f, cap = StrokeCap.Round)
        drawLine(woodMid, Offset(start.x, start.y + railH), Offset(end.x, end.y + railH), strokeWidth = 4.2f, cap = StrokeCap.Round)
        drawLine(woodLight, Offset(start.x, start.y + railH - 1.2f), Offset(end.x, end.y + railH - 1.2f), strokeWidth = 1.6f, cap = StrokeCap.Round)
    }

    // Chunky vertical wooden fence posts with beveled sunlit tops
    val denom = (postCount - 1).coerceAtLeast(1)
    for (i in 0 until postCount) {
        val t = i.toFloat() / denom
        val px = start.x + (end.x - start.x) * t
        val py = start.y + (end.y - start.y) * t
        drawOval(shadowColor, Offset(px - 2f, py - 1f), Size(11f, 6f))
        drawRoundRect(woodDark, Offset(px - 4.8f, py - 21f), Size(9.6f, 22.5f), CornerRadius(2.5f, 2.5f))
        drawRoundRect(woodMid, Offset(px - 4.0f, py - 21.5f), Size(7.4f, 20.5f), CornerRadius(2f, 2f))
        drawRoundRect(woodLight, Offset(px - 3.6f, py - 21.5f), Size(3.6f, 19.5f), CornerRadius(1.5f, 1.5f))
        drawRoundRect(woodCap, Offset(px - 4.2f, py - 22.5f), Size(8.4f, 3.8f), CornerRadius(1.6f, 1.6f))
    }
}

/**
 * Draws a true angled 3D isometric raised wooden planter bed inside the diagonal garden terrace,
 * with left/right extruded timber walls, diagonal soil furrows, drop shadow, and upright swaying 3D wheat!
 */
fun DrawScope.drawIsoWheatPlot3D(
    quad: IsoQuad,
    plot: WheatPlot?,
    unlocked: Boolean,
    swayTime: Float,
    scratchPath: Path = Path()
) {
    val wallH = 10f
    if (!unlocked) {
        drawPath(quad.fillPath(scratchPath, offsetY = 2f), color = Color(0x28295206))
        val topPath = quad.fillPath(scratchPath)
        drawPath(topPath, color = Color(0x36FFF8D1))
        drawPath(topPath, color = Color(0xA6FFFFFF), style = Stroke(width = 1.6f))
        val c = quad.center
        drawLine(Color(0xE6FFFFFF), Offset(c.x - 7f, c.y), Offset(c.x + 7f, c.y), 2.4f, cap = StrokeCap.Round)
        drawLine(Color(0xE6FFFFFF), Offset(c.x, c.y - 7f), Offset(c.x, c.y + 7f), 2.4f, cap = StrokeCap.Round)
        return
    }

    val state = plot?.state ?: WheatPlotState.EMPTY
    val progress = plot?.progress ?: 0f

    // 1. Soft angled sunlight shadow on the green terrace
    drawPath(quad.fillPath(scratchPath, offsetX = 4.5f, offsetY = wallH + 3.5f), color = Color(0x4D203A04))

    // 2. Extruded 3D left-front wooden side wall
    scratchPath.apply {
        reset()
        moveTo(quad.left.x, quad.left.y)
        lineTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        lineTo(quad.left.x, quad.left.y + wallH)
        close()
    }
    drawPath(scratchPath, color = Color(0xFFAE6A2E))

    // 3. Extruded 3D right-front wooden side wall
    scratchPath.apply {
        reset()
        moveTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.right.x, quad.right.y)
        lineTo(quad.right.x, quad.right.y + wallH)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        close()
    }
    drawPath(scratchPath, color = Color(0xFF6B3C15))

    // 4. Beveled wooden top deck frame
    val topPath = quad.fillPath(scratchPath)
    drawPath(topPath, color = Color(0xFFE3A962))
    if (state == WheatPlotState.READY) {
        drawPath(topPath, color = Color(0xCCFFE959), style = Stroke(width = 3.2f))
    }

    // 5. Recessed inner rich brown isometric soil bed with deeper furrows
    val soil = quad.subQuad(0.09f, 0.09f, 0.91f, 0.91f)
    drawPath(soil.fillPath(scratchPath), color = Color(0xFF693B17))
    for (v in listOf(0.24f, 0.44f, 0.64f, 0.84f)) {
        val a = soil.pointAt(0.05f, v)
        val b = soil.pointAt(0.95f, v)
        drawLine(Color(0xFF3E1F09), Offset(a.x, a.y + 1.4f), Offset(b.x, b.y + 1.4f), 2.8f, cap = StrokeCap.Round)
        drawLine(Color(0xFF91592E), Offset(a.x, a.y - 0.8f), Offset(b.x, b.y - 0.8f), 1.6f, cap = StrokeCap.Round)
    }

    when (state) {
        WheatPlotState.EMPTY -> Unit
        WheatPlotState.GROWING -> {
            val baseColor = if (progress > 0.65f) Color(0xFF94B823) else Color(0xFF2EA32B)
            val tipColor = if (progress > 0.65f) Color(0xFFF0C92B) else Color(0xFF7CF05B)
            val stalkH = 9f + progress * 28f
            for (v in listOf(0.26f, 0.56f, 0.82f)) {
                for (u in listOf(0.18f, 0.42f, 0.66f, 0.88f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 2.7f + u * 4f + v * 3f) * (3.0f * progress)
                    drawOval(Color(0x55221104), Offset(b.x - 3.2f, b.y - 1.5f), Size(6.4f, 3.0f))
                    drawLine(baseColor, b, Offset(b.x + sway, b.y - stalkH), strokeWidth = 3.4f, cap = StrokeCap.Round)
                    drawCircle(tipColor, 2.5f + progress * 1.4f, Offset(b.x + sway, b.y - stalkH))
                }
            }
            val pA = Offset(quad.left.x + 3f, quad.left.y + wallH * 0.55f)
            val pB = Offset(quad.bottom.x - 3f, quad.bottom.y + wallH * 0.55f)
            val pEnd = Offset(pA.x + (pB.x - pA.x) * progress.coerceIn(0f, 1f), pA.y + (pB.y - pA.y) * progress.coerceIn(0f, 1f))
            drawLine(Color(0xCC1E1004), pA, pB, strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFF7CF76E), pA, pEnd, strokeWidth = 3.0f, cap = StrokeCap.Round)
        }
        WheatPlotState.READY -> {
            val stalkH = 38f
            for (v in listOf(0.24f, 0.52f, 0.78f)) {
                for (u in listOf(0.16f, 0.39f, 0.62f, 0.85f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 3.0f + u * 4.5f + v * 3.2f) * 4.2f
                    drawOval(Color(0x66221104), Offset(b.x - 3.8f, b.y - 1.5f), Size(7.6f, 3.5f))
                    drawLine(Color(0xFFC27E0C), b, Offset(b.x + sway, b.y - stalkH), strokeWidth = 4.2f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF6C83A), Offset(b.x - 0.6f, b.y), Offset(b.x + sway - 0.6f, b.y - stalkH), strokeWidth = 2.0f, cap = StrokeCap.Round)
                    drawOval(Color(0xFFD9910F), Offset(b.x + sway - 4.6f, b.y - stalkH - 6.0f), Size(9.2f, 13.0f))
                    drawOval(Color(0xFFFFE559), Offset(b.x + sway - 3.8f, b.y - stalkH - 6.8f), Size(7.6f, 11.2f))
                    drawCircle(Color(0xDDFFFFFF), 1.8f, Offset(b.x + sway - 1.3f, b.y - stalkH - 3.0f))
                }
            }
            drawPath(quad.fillPath(scratchPath), color = Color(0xFFFFE352), style = Stroke(width = 2.2f))
        }
    }
}

/**
 * Draws a large raised 3D isometric Corn planter bed with lush green stalks, broad arching leaves,
 * golden tassels, and plump yellow corn cobs when ripe!
 */
fun DrawScope.drawIsoCornPlot3D(
    quad: IsoQuad,
    plot: WheatPlot?,
    unlocked: Boolean,
    swayTime: Float,
    scratchPath: Path = Path()
) {
    val wallH = 10f
    if (!unlocked) {
        drawPath(quad.fillPath(scratchPath, offsetY = 2f), color = Color(0x281B4316))
        val topPath = quad.fillPath(scratchPath)
        drawPath(topPath, color = Color(0x36DCFFCC))
        drawPath(topPath, color = Color(0xA6FFFFFF), style = Stroke(width = 1.6f))
        val c = quad.center
        drawLine(Color(0xE6FFFFFF), Offset(c.x - 7f, c.y), Offset(c.x + 7f, c.y), 2.4f, cap = StrokeCap.Round)
        drawLine(Color(0xE6FFFFFF), Offset(c.x, c.y - 7f), Offset(c.x, c.y + 7f), 2.4f, cap = StrokeCap.Round)
        return
    }

    val state = plot?.state ?: WheatPlotState.EMPTY
    val progress = plot?.progress ?: 0f

    // 1. Cast ground shadow
    drawPath(quad.fillPath(scratchPath, offsetX = 4.5f, offsetY = wallH + 3.5f), color = Color(0x4D173004))

    // 2. Extruded 3D left & right dark-oak planter walls
    scratchPath.apply {
        reset()
        moveTo(quad.left.x, quad.left.y)
        lineTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        lineTo(quad.left.x, quad.left.y + wallH)
        close()
    }
    drawPath(scratchPath, color = Color(0xFF9E6128))

    scratchPath.apply {
        reset()
        moveTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.right.x, quad.right.y)
        lineTo(quad.right.x, quad.right.y + wallH)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        close()
    }
    drawPath(scratchPath, color = Color(0xFF5D3411))

    // 3. Top wooden rim with green-gold ready highlight
    val topPath = quad.fillPath(scratchPath)
    drawPath(topPath, color = Color(0xFFD69A54))
    if (state == WheatPlotState.READY) {
        drawPath(topPath, color = Color(0xCCFFE14A), style = Stroke(width = 3.2f))
    }

    // 4. Deep fertile corn soil bed
    val soil = quad.subQuad(0.09f, 0.09f, 0.91f, 0.91f)
    drawPath(soil.fillPath(scratchPath), color = Color(0xFF593114))
    for (v in listOf(0.28f, 0.56f, 0.82f)) {
        val a = soil.pointAt(0.05f, v)
        val b = soil.pointAt(0.95f, v)
        drawLine(Color(0xFF331807), Offset(a.x, a.y + 1.4f), Offset(b.x, b.y + 1.4f), 2.8f, cap = StrokeCap.Round)
        drawLine(Color(0xFF7D4B24), Offset(a.x, a.y - 0.8f), Offset(b.x, b.y - 0.8f), 1.6f, cap = StrokeCap.Round)
    }

    when (state) {
        WheatPlotState.EMPTY -> Unit
        WheatPlotState.GROWING -> {
            val stalkH = 10f + progress * 34f
            for (v in listOf(0.30f, 0.72f)) {
                for (u in listOf(0.22f, 0.52f, 0.82f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 2.5f + u * 4f + v * 3f) * (3.2f * progress)
                    val top = Offset(b.x + sway, b.y - stalkH)
                    drawOval(Color(0x55180E03), Offset(b.x - 3.6f, b.y - 1.5f), Size(7.2f, 3.2f))
                    drawLine(Color(0xFF2B7A1E), b, top, strokeWidth = 4.2f, cap = StrokeCap.Round)
                    // Arching corn leaves
                    val mid = Offset(b.x + sway * 0.5f, b.y - stalkH * 0.55f)
                    drawLine(Color(0xFF47B832), mid, Offset(mid.x - 9f, mid.y + 3f), strokeWidth = 3.0f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF5CD640), mid, Offset(mid.x + 9f, mid.y + 2f), strokeWidth = 3.0f, cap = StrokeCap.Round)
                }
            }
            val pA = Offset(quad.left.x + 3f, quad.left.y + wallH * 0.55f)
            val pB = Offset(quad.bottom.x - 3f, quad.bottom.y + wallH * 0.55f)
            val pEnd = Offset(pA.x + (pB.x - pA.x) * progress.coerceIn(0f, 1f), pA.y + (pB.y - pA.y) * progress.coerceIn(0f, 1f))
            drawLine(Color(0xCC1E1004), pA, pB, strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFD93B), pA, pEnd, strokeWidth = 3.0f, cap = StrokeCap.Round)
        }
        WheatPlotState.READY -> {
            val stalkH = 44f
            for (v in listOf(0.28f, 0.70f)) {
                for (u in listOf(0.22f, 0.52f, 0.82f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 2.6f + u * 4.2f + v * 3.1f) * 3.8f
                    val top = Offset(b.x + sway, b.y - stalkH)
                    drawOval(Color(0x66180E03), Offset(b.x - 4.2f, b.y - 1.6f), Size(8.4f, 3.8f))
                    // Thick tall emerald stalk
                    drawLine(Color(0xFF1F6E17), b, top, strokeWidth = 5.0f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF47B832), Offset(b.x - 0.8f, b.y), Offset(top.x - 0.8f, top.y), strokeWidth = 2.0f, cap = StrokeCap.Round)
                    // Lush arching corn leaves
                    val mid = Offset(b.x + sway * 0.5f, b.y - stalkH * 0.52f)
                    val upper = Offset(b.x + sway * 0.78f, b.y - stalkH * 0.76f)
                    drawLine(Color(0xFF39A829), mid, Offset(mid.x - 12f, mid.y + 5f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF56CC39), mid, Offset(mid.x + 12f, mid.y + 4f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF4DC433), upper, Offset(upper.x - 10f, upper.y - 1f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                    // Golden plump corn cob peeking out from the husk!
                    val cobX = mid.x + 4.5f
                    val cobY = mid.y - 3f
                    drawOval(Color(0xFFD18E08), Offset(cobX - 4.5f, cobY - 7.5f), Size(9.0f, 14.5f))
                    drawOval(Color(0xFFFFE447), Offset(cobX - 3.6f, cobY - 8.2f), Size(7.2f, 12.6f))
                    drawCircle(Color(0xEEFFFFFF), 1.6f, Offset(cobX - 1.2f, cobY - 4.5f))
                    // Golden tassel crown at top of stalk
                    drawLine(Color(0xFFE0B42D), top, Offset(top.x - 4.5f, top.y - 6.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFFFE566), top, Offset(top.x + 4.5f, top.y - 6.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                }
            }
            drawPath(quad.fillPath(scratchPath), color = Color(0xFFFFD83B), style = Stroke(width = 2.2f))
        }
    }
}

/**
 * Draws a chunky, sunlit 3D isometric Crop Market Stall (سوق المحاصيل) with gold-and-emerald
 * striped awning, wooden counter, baskets overflowing with wheat & corn, and a glowing pulse when
 * harvested crops are ready to sell!
 */
fun DrawScope.drawIsoCropMarketStall3D(
    center: Offset,
    scale: Float,
    hasCropsToSell: Boolean,
    pulse: Float,
    scratchPath: Path = Path()
) {
    val s = scale
    if (hasCropsToSell) {
        drawCircle(
            color = Color(0xBBFFE652),
            radius = 52f * s * pulse,
            center = Offset(center.x, center.y + 8f * s),
            style = Stroke(width = 3.2f)
        )
    }

    // Soft cast shadow on meadow
    drawOval(
        color = Color(0x52261804),
        topLeft = Offset(center.x - 42f * s, center.y + 6f * s),
        size = Size(88f * s, 30f * s)
    )

    // Wooden base counter box (front shaded + top sunlit)
    drawRoundRect(
        color = Color(0xFF7D481A),
        topLeft = Offset(center.x - 34f * s, center.y - 2f * s),
        size = Size(68f * s, 26f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )
    drawRoundRect(
        color = Color(0xFFB57131),
        topLeft = Offset(center.x - 32f * s, center.y - 2f * s),
        size = Size(64f * s, 22f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s)
    )
    drawRoundRect(
        color = Color(0xFFE5AB64),
        topLeft = Offset(center.x - 36f * s, center.y - 6f * s),
        size = Size(72f * s, 9f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s)
    )

    // Basket of golden wheat sheaves (left)
    drawOval(Color(0xFF6B3E16), Offset(center.x - 27f * s, center.y - 12f * s), Size(20f * s, 11f * s))
    drawOval(Color(0xFFFFD847), Offset(center.x - 25f * s, center.y - 17f * s), Size(16f * s, 11f * s))
    drawCircle(Color(0xFFFFF1A6), 3.5f * s, Offset(center.x - 19f * s, center.y - 14f * s))

    // Basket of bright yellow corn cobs (right)
    drawOval(Color(0xFF6B3E16), Offset(center.x + 7f * s, center.y - 12f * s), Size(20f * s, 11f * s))
    drawOval(Color(0xFF47B832), Offset(center.x + 9f * s, center.y - 18f * s), Size(16f * s, 10f * s))
    drawOval(Color(0xFFFFE447), Offset(center.x + 11f * s, center.y - 20f * s), Size(12f * s, 9f * s))

    // Two chunky wooden roof support posts
    drawRoundRect(Color(0xFF6A3D17), Offset(center.x - 32f * s, center.y - 44f * s), Size(7f * s, 40f * s), CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFF6A3D17), Offset(center.x + 25f * s, center.y - 44f * s), Size(7f * s, 40f * s), CornerRadius(2f, 2f))

    // Striped diagonal emerald-green & warm golden awning roof
    val stripeCount = 5
    val roofW = 82f * s
    val roofLeft = center.x - roofW / 2f
    val roofTop = center.y - 54f * s
    val roofBot = center.y - 34f * s
    val stripeW = roofW / stripeCount
    for (i in 0 until stripeCount) {
        val sx = roofLeft + i * stripeW
        val color = if (i % 2 == 0) Color(0xFF1F7A38) else Color(0xFFF6C634)
        scratchPath.apply {
            reset()
            moveTo(sx + 5f * s, roofTop)
            lineTo(sx + stripeW + 5f * s, roofTop)
            lineTo(sx + stripeW, roofBot)
            lineTo(sx, roofBot)
            close()
        }
        drawPath(scratchPath, color)
        drawCircle(color, stripeW * 0.48f, Offset(sx + stripeW * 0.5f, roofBot))
    }
    // Roof rim highlight
    drawLine(Color(0x99FFFFFF), Offset(roofLeft + 6f * s, roofTop + 1f), Offset(roofLeft + roofW + 4f * s, roofTop + 1f), 2.4f, cap = StrokeCap.Round)
}

/**
 * Draws a seamless sunlit meadow extension below the main farm diorama, continuing the warm
 * golden diagonal dirt roads down to a crossroads between the two giant fenced crop fields.
 */
fun DrawScope.drawFarmingValleyMeadow(
    mapBottomY: Float,
    worldW: Float,
    worldH: Float
) {
    // 1. Exact color-matched sunlit meadow grass filling the southern farming valley
    drawRect(
        color = Color(0xFF7BC800),
        topLeft = Offset(0f, mapBottomY - 6f),
        size = Size(worldW, worldH - mapBottomY + 12f)
    )
    // Gentle sunlit shading toward the very bottom edge
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            colors = listOf(Color(0xFF7BC800), Color(0xFF6FB900), Color(0xFF63AA00)),
            startY = mapBottomY,
            endY = worldH
        ),
        topLeft = Offset(0f, mapBottomY),
        size = Size(worldW, worldH - mapBottomY)
    )

    // 2. Diagonal warm sandy roads connecting the upper farm smoothly to the Crop Market & giant fields
    val roadColor = Color(0xFFF3B756)
    val roadEdge = Color(0xFFD99535)
    val roadCenterX = worldW * 0.50f
    val crossY = mapBottomY + (worldH - mapBottomY) * 0.24f

    // Central vertical-diagonal entry road coming straight down from the Livestock Market terrace
    drawLine(roadEdge, Offset(roadCenterX, mapBottomY - 12f), Offset(roadCenterX, crossY + 45f), strokeWidth = worldW * 0.135f, cap = StrokeCap.Round)
    drawLine(roadColor, Offset(roadCenterX, mapBottomY - 12f), Offset(roadCenterX, crossY + 45f), strokeWidth = worldW * 0.118f, cap = StrokeCap.Round)

    // Diagonal lane sweeping down-left past the Wheat Field
    drawLine(roadEdge, Offset(roadCenterX, crossY), Offset(worldW * 0.04f, worldH * 0.99f), strokeWidth = worldW * 0.105f, cap = StrokeCap.Round)
    drawLine(roadColor, Offset(roadCenterX, crossY), Offset(worldW * 0.04f, worldH * 0.99f), strokeWidth = worldW * 0.088f, cap = StrokeCap.Round)

    // Diagonal lane sweeping down-right past the Corn Field
    drawLine(roadEdge, Offset(roadCenterX, crossY), Offset(worldW * 0.96f, worldH * 0.99f), strokeWidth = worldW * 0.105f, cap = StrokeCap.Round)
    drawLine(roadColor, Offset(roadCenterX, crossY), Offset(worldW * 0.96f, worldH * 0.99f), strokeWidth = worldW * 0.088f, cap = StrokeCap.Round)

    // Subtle pebbles & sandy speckles along the road
    val speckles = listOf(0.46f to 0.08f, 0.53f to 0.14f, 0.49f to 0.24f, 0.36f to 0.34f, 0.64f to 0.35f, 0.44f to 0.42f, 0.56f to 0.44f)
    for ((sx, sy) in speckles) {
        drawOval(
            color = Color(0xFFE09F42),
            topLeft = Offset(worldW * sx, mapBottomY + (worldH - mapBottomY) * sy),
            size = Size(worldW * 0.014f, worldW * 0.008f)
        )
    }

    // 3. Soft rounded shrubs & white wildflowers lining the transition along mapBottomY
    val bushCenters = listOf(0.06f, 0.14f, 0.23f, 0.34f, 0.66f, 0.77f, 0.86f, 0.94f)
    for (bx in bushCenters) {
        val cx = worldW * bx
        val cy = mapBottomY + 4f
        val r = worldW * 0.042f
        drawOval(Color(0x3D1F3E02), Offset(cx - r * 1.1f, cy - r * 0.25f), Size(r * 2.2f, r * 1.1f))
        drawCircle(Color(0xFF288B14), r * 0.92f, Offset(cx - r * 0.36f, cy - r * 0.25f))
        drawCircle(Color(0xFF33A31C), r * 0.95f, Offset(cx + r * 0.32f, cy - r * 0.20f))
        drawCircle(Color(0xFF56CC2C), r * 0.82f, Offset(cx, cy - r * 0.46f))
        drawCircle(Color(0xFF7BE842), r * 0.36f, Offset(cx - r * 0.12f, cy - r * 0.72f))
    }
    // Cute grass tufts & tiny daisies around the valley corners
    val daisies = listOf(0.05f to 0.18f, 0.95f to 0.16f, 0.48f to 0.88f, 0.52f to 0.93f, 0.04f to 0.72f, 0.96f to 0.74f)
    for ((dx, dy) in daisies) {
        val px = worldW * dx
        val py = mapBottomY + (worldH - mapBottomY) * dy
        drawCircle(Color(0xFF52A80C), 9f, Offset(px, py + 2f))
        drawCircle(Color.White, 4.5f, Offset(px, py))
        drawCircle(Color(0xFFFFD93B), 2.1f, Offset(px, py))
    }
}

/**
 * Draws a MASSIVE full pen-sized diagonal 3D plowed crop field surrounded on all 4 sides by
 * chunky beveled wooden double-rail fences, sculpted brown rounded furrows, and lush swaying
 * wheat or corn — matching the exact style and scale of the user's reference picture!
 */
fun DrawScope.drawGiantFencedCropField3D(
    quad: IsoQuad,
    isCorn: Boolean,
    state: WheatPlotState,
    progress: Float,
    swayTime: Float,
    level: Int,
    scratchPath: Path = Path()
) {
    // 1. Soft darker grass fringe right outside the wooden fence
    drawPath(quad.fillPath(scratchPath, offsetY = 4f), color = Color(0x452A5404))

    // 2. Back wooden fence edges (behind the tall crops for true 3D occlusion!)
    drawIsoWoodFenceSegment(quad.left, quad.top, postCount = 6)
    drawIsoWoodFenceSegment(quad.top, quad.right, postCount = 6)

    // 3. Rich dark tilled earth base filling the entire fenced yard
    val soilQuad = quad.subQuad(0.03f, 0.03f, 0.97f, 0.97f)
    drawPath(soilQuad.fillPath(scratchPath), color = Color(0xFF7D451B))

    // 4. Sculpted puffy diagonal brown plowed ridges (7 bold rows matching the reference photo!)
    val ridgeCount = 7
    val ridgeStroke = (hypot(quad.right.x - quad.top.x, quad.right.y - quad.top.y) / (ridgeCount * 1.45f)).coerceIn(10f, 32f)
    for (r in 0 until ridgeCount) {
        val v = (r + 0.5f) / ridgeCount
        val pStart = soilQuad.pointAt(0.055f, v)
        val pEnd = soilQuad.pointAt(0.945f, v)
        // Shadow trough right underneath each rounded ridge
        drawLine(Color(0xFF693714), Offset(pStart.x, pStart.y + ridgeStroke * 0.24f), Offset(pEnd.x, pEnd.y + ridgeStroke * 0.24f), strokeWidth = ridgeStroke * 0.95f, cap = StrokeCap.Round)
        // Main plump warm brown earth mound
        drawLine(Color(0xFFA9652D), pStart, pEnd, strokeWidth = ridgeStroke * 0.84f, cap = StrokeCap.Round)
        // Sunlit rounded crest highlight running along the top of the ridge
        drawLine(Color(0xFFC98242), Offset(pStart.x, pStart.y - ridgeStroke * 0.14f), Offset(pEnd.x, pEnd.y - ridgeStroke * 0.14f), strokeWidth = ridgeStroke * 0.44f, cap = StrokeCap.Round)
        drawLine(Color(0xFFD99655), Offset(pStart.x + 2f, pStart.y - ridgeStroke * 0.22f), Offset(pEnd.x - 2f, pEnd.y - ridgeStroke * 0.22f), strokeWidth = ridgeStroke * 0.14f, cap = StrokeCap.Round)
    }

    // Subtle sunlit soil pebbles scattered on freshly-plowed dirt just like the reference image
    val pebbleSpots = listOf(0.28f to 0.36f, 0.54f to 0.50f, 0.72f to 0.64f, 0.38f to 0.78f, 0.64f to 0.24f)
    for ((u, v) in pebbleSpots) {
        val p = soilQuad.pointAt(u, v)
        drawOval(Color(0xFF6E3B16), Offset(p.x - 5f, p.y - 1f), Size(10f, 5.5f))
        drawOval(Color(0xFFC69463), Offset(p.x - 4.5f, p.y - 2.5f), Size(9f, 5f))
    }

    // 5. Lush crops growing evenly across EVERY plowed ridge inside the giant fenced field!
    val cols = 7
    val maxUnlockedRows = (4 + (level - 1) * 2).coerceIn(4, ridgeCount)
    when (state) {
        WheatPlotState.EMPTY -> Unit
        WheatPlotState.GROWING -> {
            val maxH = if (isCorn) 14f + progress * 42f else 12f + progress * 34f
            for (r in 0 until maxUnlockedRows) {
                val v = (r + 0.5f) / ridgeCount
                for (c in 0 until cols) {
                    val u = 0.08f + (c.toFloat() / (cols - 1)) * 0.84f
                    val b = soilQuad.pointAt(u, v)
                    val sway = sin(swayTime * 2.6f + u * 5f + v * 4f) * (3.8f * progress)
                    val top = Offset(b.x + sway, b.y - maxH)
                    drawOval(Color(0x55221104), Offset(b.x - 5f, b.y - 2f), Size(10f, 4.5f))
                    if (isCorn) {
                        drawLine(Color(0xFF28781C), b, top, strokeWidth = 5.2f, cap = StrokeCap.Round)
                        val mid = Offset(b.x + sway * 0.5f, b.y - maxH * 0.52f)
                        drawLine(Color(0xFF47B832), mid, Offset(mid.x - 11f, mid.y + 4f), strokeWidth = 3.6f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF5DD840), mid, Offset(mid.x + 11f, mid.y + 3f), strokeWidth = 3.6f, cap = StrokeCap.Round)
                    } else {
                        val stalkCol = if (progress > 0.65f) Color(0xFF9EB824) else Color(0xFF33A328)
                        val tipCol = if (progress > 0.65f) Color(0xFFF6CF30) else Color(0xFF83F05B)
                        drawLine(stalkCol, b, top, strokeWidth = 4.6f, cap = StrokeCap.Round)
                        drawCircle(tipCol, 3.6f + progress * 1.8f, top)
                    }
                }
            }
        }
        WheatPlotState.READY -> {
            // Golden glowing rim along soil edge when ripe!
            drawPath(soilQuad.fillPath(scratchPath), color = Color(0xCCFFE959), style = Stroke(width = 4.0f))
            val stalkH = if (isCorn) 56f else 48f
            for (r in 0 until ridgeCount) {
                val v = (r + 0.5f) / ridgeCount
                for (c in 0 until cols) {
                    val u = 0.08f + (c.toFloat() / (cols - 1)) * 0.84f
                    val b = soilQuad.pointAt(u, v)
                    val sway = sin(swayTime * 2.9f + u * 5f + v * 3.8f) * 5.0f
                    val top = Offset(b.x + sway, b.y - stalkH)
                    drawOval(Color(0x66221104), Offset(b.x - 6f, b.y - 2.2f), Size(12f, 5f))
                    if (isCorn) {
                        drawLine(Color(0xFF1F6E17), b, top, strokeWidth = 6.2f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF4AC433), Offset(b.x - 1f, b.y), Offset(top.x - 1f, top.y), strokeWidth = 2.6f, cap = StrokeCap.Round)
                        val mid = Offset(b.x + sway * 0.5f, b.y - stalkH * 0.50f)
                        val upper = Offset(b.x + sway * 0.78f, b.y - stalkH * 0.75f)
                        drawLine(Color(0xFF39A829), mid, Offset(mid.x - 15f, mid.y + 6f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF56CC39), mid, Offset(mid.x + 15f, mid.y + 5f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF4DC433), upper, Offset(upper.x - 12f, upper.y - 1f), strokeWidth = 3.4f, cap = StrokeCap.Round)
                        val cobX = mid.x + 5.5f
                        val cobY = mid.y - 4f
                        drawOval(Color(0xFFD18E08), Offset(cobX - 5.5f, cobY - 9.5f), Size(11f, 18f))
                        drawOval(Color(0xFFFFE447), Offset(cobX - 4.4f, cobY - 10.2f), Size(8.8f, 15.6f))
                        drawCircle(Color(0xEEFFFFFF), 2.0f, Offset(cobX - 1.5f, cobY - 5.5f))
                        drawLine(Color(0xFFE0B42D), top, Offset(top.x - 5.5f, top.y - 8f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                        drawLine(Color(0xFFFFE566), top, Offset(top.x + 5.5f, top.y - 8f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                    } else {
                        drawLine(Color(0xFFC27E0C), b, top, strokeWidth = 5.2f, cap = StrokeCap.Round)
                        drawLine(Color(0xFFF6C83A), Offset(b.x - 0.8f, b.y), Offset(top.x - 0.8f, top.y), strokeWidth = 2.6f, cap = StrokeCap.Round)
                        drawOval(Color(0xFFD9910F), Offset(top.x - 6.0f, top.y - 8.5f), Size(12.0f, 16.5f))
                        drawOval(Color(0xFFFFE559), Offset(top.x - 5.0f, top.y - 9.5f), Size(10.0f, 14.2f))
                        drawCircle(Color(0xEEFFFFFF), 2.2f, Offset(top.x - 1.8f, top.y - 4.5f))
                    }
                }
            }
        }
    }

    // 6. Front wooden fence edges (drawn in front of crops for authentic 3D depth!)
    drawIsoWoodFenceSegment(quad.right, quad.bottom, postCount = 6)
    drawIsoWoodFenceSegment(quad.bottom, quad.left, postCount = 6)

    // 7. Crisp wide progress bar along the bottom-left front fence rail while growing
    if (state == WheatPlotState.GROWING) {
        val barStart = Offset(
            quad.left.x + (quad.bottom.x - quad.left.x) * 0.14f,
            quad.left.y + (quad.bottom.y - quad.left.y) * 0.14f - 10f
        )
        val barEnd = Offset(
            quad.left.x + (quad.bottom.x - quad.left.x) * 0.86f,
            quad.left.y + (quad.bottom.y - quad.left.y) * 0.86f - 10f
        )
        val barFill = Offset(
            barStart.x + (barEnd.x - barStart.x) * progress.coerceIn(0f, 1f),
            barStart.y + (barEnd.y - barStart.y) * progress.coerceIn(0f, 1f)
        )
        drawLine(Color(0xDD1E1004), barStart, barEnd, strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(if (isCorn) Color(0xFFFFDC3B) else Color(0xFF7CF76E), barStart, barFill, strokeWidth = 6.5f, cap = StrokeCap.Round)
    }
}

/** Convenience helper so hit-testing stays fast & readable. */
fun Offset.distanceTo(other: Offset): Float = abs(hypot(x - other.x, y - other.y))
