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
        val v = vertices()
        var hasPos = false
        var hasNeg = false
        for (i in 0..3) {
            val a = v[i]
            val b = v[(i + 1) % 4]
            val cross = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
            if (cross > 0.001f) hasPos = true
            if (cross < -0.001f) hasNeg = true
            if (hasPos && hasNeg) return false
        }
        return true
    }

    fun toPath(offsetY: Float = 0f, offsetX: Float = 0f): Path = Path().apply {
        moveTo(top.x + offsetX, top.y + offsetY)
        lineTo(right.x + offsetX, right.y + offsetY)
        lineTo(bottom.x + offsetX, bottom.y + offsetY)
        lineTo(left.x + offsetX, left.y + offsetY)
        close()
    }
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
            for ((a, b) in quad.edges()) {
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
    swayTime: Float
) {
    val wallH = 6.5f
    if (!unlocked) {
        // Soft translucent diagonal expansion marker showing where the next wheat upgrade expands
        drawPath(quad.toPath(offsetY = 1.5f), color = Color(0x22295206))
        drawPath(quad.toPath(), color = Color(0x30FFFFFF))
        drawPath(quad.toPath(), color = Color(0x8FFFFFFF), style = Stroke(width = 1.2f))
        val c = quad.center
        drawLine(Color(0xD9FFFFFF), Offset(c.x - 4.5f, c.y), Offset(c.x + 4.5f, c.y), 1.9f, cap = StrokeCap.Round)
        drawLine(Color(0xD9FFFFFF), Offset(c.x, c.y - 4.5f), Offset(c.x, c.y + 4.5f), 1.9f, cap = StrokeCap.Round)
        return
    }

    val state = plot?.state ?: WheatPlotState.EMPTY
    val progress = plot?.progress ?: 0f

    // 1. Soft angled sunlight shadow on the green terrace
    drawPath(quad.toPath(offsetX = 3f, offsetY = wallH + 2.5f), color = Color(0x45203A04))

    // 2. Extruded 3D left-front wooden side wall (brighter warm wood facing sun-left)
    val leftWall = Path().apply {
        moveTo(quad.left.x, quad.left.y)
        lineTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        lineTo(quad.left.x, quad.left.y + wallH)
        close()
    }
    drawPath(leftWall, color = Color(0xFFAB682D))

    // 3. Extruded 3D right-front wooden side wall (darker shaded wood facing away)
    val rightWall = Path().apply {
        moveTo(quad.bottom.x, quad.bottom.y)
        lineTo(quad.right.x, quad.right.y)
        lineTo(quad.right.x, quad.right.y + wallH)
        lineTo(quad.bottom.x, quad.bottom.y + wallH)
        close()
    }
    drawPath(rightWall, color = Color(0xFF6B3C15))

    // 4. Beveled wooden top deck frame
    drawPath(quad.toPath(), color = Color(0xFFE0A45F))
    // 5. Recessed inner rich brown isometric soil bed
    val soil = quad.subQuad(0.11f, 0.11f, 0.89f, 0.89f)
    drawPath(soil.toPath(), color = Color(0xFF6A3C18))
    // Subtle dark-to-light soil furrow lines running parallel to the isometric axis
    for (v in listOf(0.28f, 0.52f, 0.76f)) {
        val a = soil.pointAt(0.06f, v)
        val b = soil.pointAt(0.94f, v)
        drawLine(Color(0xFF42220B), Offset(a.x, a.y + 1.0f), Offset(b.x, b.y + 1.0f), 2.1f, cap = StrokeCap.Round)
        drawLine(Color(0xFF8C562C), Offset(a.x, a.y - 0.6f), Offset(b.x, b.y - 0.6f), 1.3f, cap = StrokeCap.Round)
    }

    if (state == WheatPlotState.READY) {
        drawPath(quad.toPath(), color = Color(0xAAFFE959), style = Stroke(width = 2.6f))
    }

    when (state) {
        WheatPlotState.EMPTY -> Unit
        WheatPlotState.GROWING -> {
            val baseColor = if (progress > 0.65f) Color(0xFF94B823) else Color(0xFF2EA32B)
            val tipColor = if (progress > 0.65f) Color(0xFFF0C92B) else Color(0xFF7CF05B)
            val stalkH = 6f + progress * 19f
            for (v in listOf(0.32f, 0.72f)) {
                for (u in listOf(0.25f, 0.55f, 0.82f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 2.8f + u * 4f + v * 3f) * (2.3f * progress)
                    drawOval(Color(0x55221104), Offset(b.x - 2.6f, b.y - 1.2f), Size(5.2f, 2.6f))
                    drawLine(baseColor, b, Offset(b.x + sway, b.y - stalkH), strokeWidth = 2.8f, cap = StrokeCap.Round)
                    drawCircle(tipColor, 1.9f + progress * 1.1f, Offset(b.x + sway, b.y - stalkH))
                }
            }
            // Crisp diagonal mini progress bar tucked along the front-left wooden rim
            val pA = Offset(quad.left.x + 2f, quad.left.y + wallH * 0.55f)
            val pB = Offset(quad.bottom.x - 2f, quad.bottom.y + wallH * 0.55f)
            val pEnd = Offset(pA.x + (pB.x - pA.x) * progress.coerceIn(0f, 1f), pA.y + (pB.y - pA.y) * progress.coerceIn(0f, 1f))
            drawLine(Color(0xCC1E1004), pA, pB, strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawLine(Color(0xFF7CF76E), pA, pEnd, strokeWidth = 2.5f, cap = StrokeCap.Round)
        }
        WheatPlotState.READY -> {
            val stalkH = 26f
            for (v in listOf(0.26f, 0.62f)) {
                for (u in listOf(0.18f, 0.44f, 0.70f, 0.90f)) {
                    val b = soil.pointAt(u, v)
                    val sway = sin(swayTime * 3.1f + u * 4.5f + v * 3.2f) * 3.5f
                    // Soil shadow under each wheat sheaf
                    drawOval(Color(0x66221104), Offset(b.x - 3f, b.y - 1.2f), Size(6.4f, 3.0f))
                    // Volumetric upright golden wheat stalk rising vertically in 3D space!
                    drawLine(Color(0xFFC27E0C), b, Offset(b.x + sway, b.y - stalkH), strokeWidth = 3.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF6C83A), Offset(b.x - 0.5f, b.y), Offset(b.x + sway - 0.5f, b.y - stalkH), strokeWidth = 1.7f, cap = StrokeCap.Round)
                    drawOval(Color(0xFFD9910F), Offset(b.x + sway - 3.6f, b.y - stalkH - 4.5f), Size(7.2f, 10.2f))
                    drawOval(Color(0xFFFFE559), Offset(b.x + sway - 3.0f, b.y - stalkH - 5.2f), Size(6.0f, 8.8f))
                    drawCircle(Color(0xDDFFFFFF), 1.4f, Offset(b.x + sway - 1.0f, b.y - stalkH - 2.3f))
                }
            }
            // Crisp sunlit golden rim highlight on top diamond face
            drawPath(quad.toPath(), color = Color(0xFFFFE352), style = Stroke(width = 1.8f))
        }
    }
}

/** Convenience helper so hit-testing stays fast & readable. */
fun Offset.distanceTo(other: Offset): Float = abs(hypot(x - other.x, y - other.y))
