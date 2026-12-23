package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.AnimalType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@Immutable
private data class AnimalRigSpec(
    @DrawableRes val legBlRes: Int,
    @DrawableRes val legFlRes: Int,
    @DrawableRes val bodyRes: Int,
    @DrawableRes val legBrRes: Int,
    @DrawableRes val legFrRes: Int,
    @DrawableRes val headRes: Int,
    val legBlPivot: TransformOrigin,
    val legFlPivot: TransformOrigin,
    val legBrPivot: TransformOrigin,
    val legFrPivot: TransformOrigin,
    val headPivot: TransformOrigin,
    val strideDeg: Float,
    val grazeDeg: Float,
    val lateralAmble: Boolean = false
)

private val SheepRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_sheep_leg_bl,
    legFlRes = R.drawable.rig_sheep_leg_fl,
    bodyRes = R.drawable.rig_sheep_body,
    legBrRes = R.drawable.rig_sheep_leg_br,
    legFrRes = R.drawable.rig_sheep_leg_fr,
    headRes = R.drawable.rig_sheep_head,
    legBlPivot = TransformOrigin(0.325f, 0.74f),
    legFlPivot = TransformOrigin(0.655f, 0.74f),
    legBrPivot = TransformOrigin(0.245f, 0.75f),
    legFrPivot = TransformOrigin(0.565f, 0.76f),
    headPivot = TransformOrigin(0.665f, 0.34f),
    strideDeg = 18f,
    grazeDeg = 40f
)

private val GoatRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_goat_leg_bl,
    legFlRes = R.drawable.rig_goat_leg_fl,
    bodyRes = R.drawable.rig_goat_body,
    legBrRes = R.drawable.rig_goat_leg_br,
    legFrRes = R.drawable.rig_goat_leg_fr,
    headRes = R.drawable.rig_goat_head,
    legBlPivot = TransformOrigin(0.275f, 0.68f),
    legFlPivot = TransformOrigin(0.715f, 0.66f),
    legBrPivot = TransformOrigin(0.145f, 0.68f),
    legFrPivot = TransformOrigin(0.555f, 0.67f),
    headPivot = TransformOrigin(0.645f, 0.39f),
    strideDeg = 18f,
    grazeDeg = 42f
)

private val CowRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_cow_leg_bl,
    legFlRes = R.drawable.rig_cow_leg_fl,
    bodyRes = R.drawable.rig_cow_body,
    legBrRes = R.drawable.rig_cow_leg_br,
    legFrRes = R.drawable.rig_cow_leg_fr,
    headRes = R.drawable.rig_cow_head,
    legBlPivot = TransformOrigin(0.245f, 0.72f),
    legFlPivot = TransformOrigin(0.665f, 0.70f),
    legBrPivot = TransformOrigin(0.165f, 0.71f),
    legFrPivot = TransformOrigin(0.578f, 0.70f),
    headPivot = TransformOrigin(0.695f, 0.42f),
    strideDeg = 15f,
    grazeDeg = 38f
)

private val CamelRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_camel_leg_bl,
    legFlRes = R.drawable.rig_camel_leg_fl,
    bodyRes = R.drawable.rig_camel_body,
    legBrRes = R.drawable.rig_camel_leg_br,
    legFrRes = R.drawable.rig_camel_leg_fr,
    headRes = R.drawable.rig_camel_head,
    legBlPivot = TransformOrigin(0.285f, 0.57f),
    legFlPivot = TransformOrigin(0.625f, 0.55f),
    legBrPivot = TransformOrigin(0.145f, 0.56f),
    legFrPivot = TransformOrigin(0.505f, 0.55f),
    headPivot = TransformOrigin(0.660f, 0.43f),
    strideDeg = 15f,
    grazeDeg = 44f,
    // Real camels walk with a lateral amble (same-side legs swing together)
    lateralAmble = true
)

private fun AnimalType.rigSpec(): AnimalRigSpec? = when (this) {
    AnimalType.SHEEP -> SheepRigSpec
    AnimalType.GOAT -> GoatRigSpec
    AnimalType.COW -> CowRigSpec
    AnimalType.CAMEL -> CamelRigSpec
    AnimalType.CHICKEN, AnimalType.DUCK, AnimalType.RABBIT -> null
}

private val SickColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0.32f) }
)

@Composable
fun ArticulatedAnimalSprite(
    type: AnimalType,
    facingRight: Boolean,
    walkBlend: Float,
    grazeBlend: Float,
    stepPhase: Float,
    isSick: Boolean,
    isSleeping: Boolean = false,
    modifier: Modifier = Modifier
) {
    val spec = type.rigSpec()
    val tint = if (isSick) SickColorFilter else null

    if (spec == null) {
        // Lively animated 3D glossy toy sprites for Chicken, Duck, and Rabbit!
        val isRabbit = type == AnimalType.RABBIT
        val isDuck = type == AnimalType.DUCK
        val hopY = when {
            isSleeping -> 3.5f
            isSick -> sin(stepPhase) * 0.8f
            isRabbit -> -abs(sin(stepPhase)) * 7.5f * walkBlend
            isDuck -> -abs(sin(stepPhase)) * 2.2f * walkBlend
            else -> -abs(sin(stepPhase)) * 3.0f * walkBlend
        }
        val tiltDeg = when {
            isSleeping -> 4f
            grazeBlend > 0.05f -> (12f + sin(stepPhase * 3.5f) * 8f) * grazeBlend
            isDuck -> sin(stepPhase) * 8f * walkBlend
            isRabbit -> sin(stepPhase) * 7f * walkBlend
            else -> sin(stepPhase * 1.4f) * 5f * walkBlend
        }
        val squashY = when {
            isSleeping -> 0.86f + sin(stepPhase * 0.9f) * 0.025f
            isRabbit -> 1f + abs(sin(stepPhase)) * 0.06f * walkBlend
            else -> 1f + sin(stepPhase * 1.2f) * 0.018f
        }
        val squashX = if (isSleeping) 1.07f else 1f
        Image(
            painter = painterResource(id = type.imageRes),
            contentDescription = type.titleAr,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = modifier.graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0.88f)
                scaleX = (if (facingRight) 1f else -1f) * squashX
                scaleY = squashY
                translationY = hopY
                rotationZ = tiltDeg
            }
        )
        return
    }

    val swingRaw = if (isSleeping) 0f else sin(stepPhase) * walkBlend
    val oppRaw = -swingRaw

    val frSwing = swingRaw
    val flSwing = oppRaw
    val brSwing = if (spec.lateralAmble) swingRaw else oppRaw
    val blSwing = if (spec.lateralAmble) oppRaw else swingRaw

    val frLift = -max(0f, -frSwing) * 3.0f
    val flLift = -max(0f, -flSwing) * 3.0f
    val brLift = -max(0f, -brSwing) * 3.0f
    val blLift = -max(0f, -blSwing) * 3.0f

    val bodyBobY = when {
        isSleeping -> 3.6f + sin(stepPhase * 0.8f) * 0.6f
        isSick -> sin(stepPhase) * 0.9f
        else -> -abs(cos(stepPhase)) * 2.4f * walkBlend + sin(stepPhase * 0.9f) * 0.7f * (1f - walkBlend)
    }
    val breathScaleY = when {
        isSleeping -> 0.88f + sin(stepPhase * 0.9f) * 0.02f
        isSick -> 1f + sin(stepPhase) * 0.008f
        else -> 1f + sin(stepPhase * 1.1f) * 0.011f
    }

    val headAngleDeg = when {
        isSleeping -> 26f + sin(stepPhase * 0.8f) * 1.2f
        isSick -> 20f + sin(stepPhase) * 1.5f
        grazeBlend > 0.01f -> {
            val nibble = sin(stepPhase * 3.2f) * 3.6f + sin(stepPhase * 1.2f) * 2.0f
            (spec.grazeDeg + nibble) * grazeBlend + sin(stepPhase * 0.8f) * 2.2f * (1f - grazeBlend)
        }
        else -> {
            val walkNod = sin(stepPhase * 2f) * 2.5f * walkBlend
            val idleLook = sin(stepPhase * 0.7f) * 2.4f * (1f - walkBlend)
            walkNod + idleLook
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = if (facingRight) 1f else -1f
        }
    ) {
        Image(
            painter = painterResource(id = spec.legBlRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = spec.legBlPivot
                    rotationZ = blSwing * spec.strideDeg
                    translationY = bodyBobY * 0.45f + blLift
                }
        )
        Image(
            painter = painterResource(id = spec.legFlRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = spec.legFlPivot
                    rotationZ = flSwing * spec.strideDeg
                    translationY = bodyBobY * 0.45f + flLift
                }
        )
        Image(
            painter = painterResource(id = spec.bodyRes),
            contentDescription = type.titleAr,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.85f)
                    scaleY = breathScaleY
                    translationY = bodyBobY
                }
        )
        Image(
            painter = painterResource(id = spec.legBrRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = spec.legBrPivot
                    rotationZ = brSwing * spec.strideDeg
                    translationY = bodyBobY * 0.45f + brLift
                }
        )
        Image(
            painter = painterResource(id = spec.legFrRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = spec.legFrPivot
                    rotationZ = frSwing * spec.strideDeg
                    translationY = bodyBobY * 0.45f + frLift
                }
        )
        Image(
            painter = painterResource(id = spec.headRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = tint,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = spec.headPivot
                    rotationZ = headAngleDeg
                    translationY = bodyBobY
                }
        )
    }
}
