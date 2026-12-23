package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.WheatPlot
import com.example.data.WheatPlotState
import kotlin.math.sin

/**
 * Draws a rich, raised 3D beveled wooden planter bed with furrowed dark soil,
 * soft cast shadows matching the sunny 3D diorama lighting, and swaying 3D golden wheat stalks.
 */
fun DrawScope.drawWheatPlotSquare3D(
    rect: Rect,
    plot: WheatPlot?,
    unlocked: Boolean,
    swayTime: Float
) {
    if (!unlocked) {
        // Subtle 3D sunken empty expansion slot with soft white corner frame & '+' icon
        drawRoundRect(
            color = Color(0x28355E08),
            topLeft = Offset(rect.left + 1.5f, rect.top + 2.5f),
            size = rect.size,
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRoundRect(
            color = Color(0x38FFFFFF),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRoundRect(
            color = Color(0x99FFFFFF),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(7f, 7f),
            style = Stroke(width = 1.3f)
        )
        val c = rect.center
        drawLine(Color(0xD9FFFFFF), Offset(c.x - 5.5f, c.y), Offset(c.x + 5.5f, c.y), 2.1f, cap = StrokeCap.Round)
        drawLine(Color(0xD9FFFFFF), Offset(c.x, c.y - 5.5f), Offset(c.x, c.y + 5.5f), 2.1f, cap = StrokeCap.Round)
        return
    }

    val state = plot?.state ?: WheatPlotState.EMPTY
    val progress = plot?.progress ?: 0f
    val extrudeY = (rect.height * 0.16f).coerceIn(4f, 8f)

    // 1. Soft angled sunlight drop shadow onto the green lawn (matches 3D diorama sun)
    drawRoundRect(
        color = Color(0x42263F05),
        topLeft = Offset(rect.left + 2.5f, rect.top + extrudeY + 2.5f),
        size = Size(rect.width, rect.height - extrudeY * 0.35f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // 2. Chunky 3D extruded front wooden planter box wall
    val bodyRect = Rect(rect.left, rect.top, rect.right, rect.bottom - extrudeY * 0.5f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF9C5E28), Color(0xFF633713)),
            bodyRect.bottom - 3f,
            rect.bottom + 1.5f
        ),
        topLeft = Offset(rect.left, bodyRect.top + extrudeY),
        size = Size(rect.width, bodyRect.height),
        cornerRadius = CornerRadius(7.5f, 7.5f)
    )

    // 3. Beveled wooden top rim
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFE0A461), Color(0xFFB57234)),
            bodyRect.top,
            bodyRect.bottom
        ),
        topLeft = bodyRect.topLeft,
        size = bodyRect.size,
        cornerRadius = CornerRadius(7.5f, 7.5f)
    )

    // 4. Inner recessed 3D rich brown soil slab
    val pad = 3.2f
    val soil = Rect(
        bodyRect.left + pad,
        bodyRect.top + pad,
        bodyRect.right - pad,
        bodyRect.bottom - pad
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF7D4B24), Color(0xFF5A3114)),
            soil.top,
            soil.bottom
        ),
        topLeft = soil.topLeft,
        size = soil.size,
        cornerRadius = CornerRadius(5f, 5f)
    )
    // Specular sunlit inner rim at top edge of wooden planter
    drawLine(
        color = Color(0x88FFE2B0),
        start = Offset(bodyRect.left + 6f, bodyRect.top + 1.2f),
        end = Offset(bodyRect.right - 6f, bodyRect.top + 1.2f),
        strokeWidth = 1.3f,
        cap = StrokeCap.Round
    )

    // 5. Rounded raised 3D tilled soil furrows
    val furrowYs = listOf(0.28f, 0.56f, 0.82f)
    furrowYs.forEach { fy ->
        val y = soil.top + soil.height * fy
        drawLine(Color(0xFF3F200B), Offset(soil.left + 3f, y + 1.1f), Offset(soil.right - 3f, y + 1.1f), 2.3f, cap = StrokeCap.Round)
        drawLine(Color(0xFF945D32), Offset(soil.left + 3.5f, y - 0.6f), Offset(soil.right - 3.5f, y - 0.6f), 1.4f, cap = StrokeCap.Round)
    }

    // 6. Ready-to-harvest soft golden 3D aura
    if (state == WheatPlotState.READY) {
        drawRoundRect(
            color = Color(0x99FFE95E),
            topLeft = Offset(bodyRect.left - 2f, bodyRect.top - 2f),
            size = Size(bodyRect.width + 4f, bodyRect.height + 4f),
            cornerRadius = CornerRadius(9f, 9f),
            style = Stroke(width = 2.4f)
        )
    }

    when (state) {
        WheatPlotState.EMPTY -> {
            // Subtle warm soil highlight ready for planting
            drawRoundRect(
                color = Color(0x33FFD194),
                topLeft = soil.topLeft,
                size = soil.size,
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 1.0f)
            )
        }
        WheatPlotState.GROWING -> {
            // Growing sprouts -> tall lush green -> ripening golden tips
            val baseColor = if (progress > 0.65f) Color(0xFF94B823) else Color(0xFF2EA32B)
            val tipColor = if (progress > 0.65f) Color(0xFFF0C92B) else Color(0xFF7BE858)
            val stalkH = soil.height * (0.26f + progress * 0.68f)
            for (r in 0..1) {
                for (c in 0..2) {
                    val bx = soil.left + soil.width * (0.22f + c * 0.28f)
                    val by = soil.top + soil.height * (0.48f + r * 0.34f)
                    val sway = sin(swayTime * 2.7f + c * 0.9f + r * 1.2f) * (2.6f * progress)
                    // Ground contact shadow
                    drawOval(Color(0x55221104), Offset(bx - 3f, by - 1.5f), Size(6.5f, 3f))
                    // Volumetric stalk + highlight tip
                    drawLine(baseColor, Offset(bx, by), Offset(bx + sway, by - stalkH), strokeWidth = 3.4f, cap = StrokeCap.Round)
                    drawCircle(tipColor, radius = 2.2f + progress * 1.2f, center = Offset(bx + sway, by - stalkH))
                }
            }
            // Sleek mini growth bar right on the wooden front face!
            val barW = rect.width - 8f
            val barY = bodyRect.bottom + 0.5f
            drawRoundRect(Color(0xCC241406), Offset(rect.left + 4f, barY), Size(barW, 3.8f), CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFF7CF76E), Offset(rect.left + 4f, barY), Size(barW * progress.coerceIn(0f, 1f), 3.8f), CornerRadius(2f, 2f))
        }
        WheatPlotState.READY -> {
            // Plump lush 3D swaying golden wheat sheaves with highlights & cast shadows
            val stalkH = soil.height * 0.92f
            for (r in 0..1) {
                for (c in 0..3) {
                    val bx = soil.left + soil.width * (0.16f + c * 0.225f)
                    val by = soil.top + soil.height * (0.50f + r * 0.32f)
                    val sway = sin(swayTime * 3.1f + c * 0.8f + r * 1.4f) * 3.8f
                    // Soil shadow under each wheat bunch
                    drawOval(Color(0x66221104), Offset(bx - 3.5f, by - 1.5f), Size(8f, 3.5f))
                    // Shaded lower stem + sunlit golden stem
                    drawLine(Color(0xFFC27E0C), Offset(bx, by), Offset(bx + sway, by - stalkH), strokeWidth = 4.0f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF5C431), Offset(bx - 0.6f, by), Offset(bx + sway - 0.6f, by - stalkH), strokeWidth = 2.0f, cap = StrokeCap.Round)
                    // Plump 3D golden wheat ear with bright top specular dot
                    drawOval(
                        color = Color(0xFFD9910F),
                        topLeft = Offset(bx + sway - 4.0f, by - stalkH - 4.5f),
                        size = Size(8.0f, 11.2f)
                    )
                    drawOval(
                        color = Color(0xFFFFE559),
                        topLeft = Offset(bx + sway - 3.3f, by - stalkH - 5.2f),
                        size = Size(6.6f, 9.6f)
                    )
                    drawCircle(
                        color = Color(0xCCFFFFFF),
                        radius = 1.6f,
                        center = Offset(bx + sway - 1.1f, by - stalkH - 2.2f)
                    )
                }
            }
            // Crisp golden specular highlight around the ready planter rim
            drawRoundRect(
                color = Color(0xFFFFE352),
                topLeft = bodyRect.topLeft,
                size = bodyRect.size,
                cornerRadius = CornerRadius(7.5f, 7.5f),
                style = Stroke(width = 1.8f)
            )
        }
    }
}
