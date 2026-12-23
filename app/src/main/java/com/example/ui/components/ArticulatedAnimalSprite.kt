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
    legBlPivot = TransformOrigin(0.195f, 0.55f),
    legFlPivot = TransformOrigin(0.652f, 0.56f),
    legBrPivot = TransformOrigin(0.105f, 0.50f),
    legFrPivot = TransformOrigin(0.562f, 0.55f),
    headPivot = TransformOrigin(0.615f, 0.39f),
    strideDeg = 18f,
    grazeDeg = 46f
)

private val GoatRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_goat_leg_bl,
    legFlRes = R.drawable.rig_goat_leg_fl,
    bodyRes = R.drawable.rig_goat_body,
    legBrRes = R.drawable.rig_goat_leg_br,
    legFrRes = R.drawable.rig_goat_leg_fr,
    headRes = R.drawable.rig_goat_head,
    legBlPivot = TransformOrigin(0.245f, 0.56f),
    legFlPivot = TransformOrigin(0.662f, 0.56f),
    legBrPivot = TransformOrigin(0.142f, 0.55f),
    legFrPivot = TransformOrigin(0.570f, 0.55f),
    headPivot = TransformOrigin(0.610f, 0.41f),
    strideDeg = 18f,
    grazeDeg = 46f
)

private val CowRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_cow_leg_bl,
    legFlRes = R.drawable.rig_cow_leg_fl,
    bodyRes = R.drawable.rig_cow_body,
    legBrRes = R.drawable.rig_cow_leg_br,
    legFrRes = R.drawable.rig_cow_leg_fr,
    headRes = R.drawable.rig_cow_head,
    legBlPivot = TransformOrigin(0.175f, 0.55f),
    legFlPivot = TransformOrigin(0.628f, 0.56f),
    legBrPivot = TransformOrigin(0.115f, 0.54f),
    legFrPivot = TransformOrigin(0.576f, 0.55f),
    headPivot = TransformOrigin(0.735f, 0.37f),
    strideDeg = 15f,
    grazeDeg = 40f
)

private val CamelRigSpec = AnimalRigSpec(
    legBlRes = R.drawable.rig_camel_leg_bl,
    legFlRes = R.drawable.rig_camel_leg_fl,
    bodyRes = R.drawable.rig_camel_body,
    legBrRes = R.drawable.rig_camel_leg_br,
    legFrRes = R.drawable.rig_camel_leg_fr,
    headRes = R.drawable.rig_camel_head,
    legBlPivot = TransformOrigin(0.155f, 0.49f),
    legFlPivot = TransformOrigin(0.538f, 0.49f),
    legBrPivot = TransformOrigin(0.085f, 0.47f),
    legFrPivot = TransformOrigin(0.492f, 0.48f),
    headPivot = TransformOrigin(0.680f, 0.415f),
    strideDeg = 15f,
    grazeDeg = 44f,
    // Real camels walk with a lateral amble (same-side legs swing together)
    lateralAmble = true
)

private fun AnimalType.rigSpec(): AnimalRigSpec = when (this) {
    AnimalType.SHEEP -> SheepRigSpec
    AnimalType.GOAT -> GoatRigSpec
    AnimalType.COW -> CowRigSpec
    AnimalType.CAMEL -> CamelRigSpec
}

private val SickColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0.32f) }
)

/**
 * Renders a 6-layer articulated livestock sprite so legs stride independently
 * while walking and the neck/head bends smoothly down from the chest when grazing.
 */
@Composable
fun ArticulatedAnimalSprite(
    type: AnimalType,
    facingRight: Boolean,
    walkBlend: Float,
    grazeBlend: Float,
    stepPhase: Float,
    isSick: Boolean,
    modifier: Modifier = Modifier
) {
    val spec = type.rigSpec()
    val tint = if (isSick) SickColorFilter else null

    val swingRaw = sin(stepPhase) * walkBlend
    val oppRaw = -swingRaw

    // Diagonal quadruped walk (FR+BL vs FL+BR) or camel lateral amble (FR+BR vs FL+BL)
    val frSwing = swingRaw
    val flSwing = oppRaw
    val brSwing = if (spec.lateralAmble) swingRaw else oppRaw
    val blSwing = if (spec.lateralAmble) oppRaw else swingRaw

    // Subtle lift when each leg swings forward so hooves clear the ground naturally
    val frLift = -max(0f, -frSwing) * 4.5f
    val flLift = -max(0f, -flSwing) * 4.5f
    val brLift = -max(0f, -brSwing) * 4.5f
    val blLift = -max(0f, -blSwing) * 4.5f

    // Torso rises gently over planted legs mid-stride and breathes softly when idle/grazing
    val bodyBobY = if (isSick) {
        sin(stepPhase) * 1.2f
    } else {
        -abs(cos(stepPhase)) * 3.8f * walkBlend + sin(stepPhase * 0.9f) * 1.1f * (1f - walkBlend)
    }
    val breathScaleY = if (isSick) 1f + sin(stepPhase) * 0.008f else 1f + sin(stepPhase * 1.1f) * 0.011f

    // Neck hinges independently from the chest/withers base
    val headAngleDeg = when {
        isSick -> 22f + sin(stepPhase) * 1.6f
        grazeBlend > 0.01f -> {
            val nibble = sin(stepPhase * 3.2f) * 3.8f + sin(stepPhase * 1.2f) * 2.2f
            (spec.grazeDeg + nibble) * grazeBlend + sin(stepPhase * 0.8f) * 2.4f * (1f - grazeBlend)
        }
        else -> {
            val walkNod = sin(stepPhase * 2f) * 2.8f * walkBlend
            val idleLook = sin(stepPhase * 0.7f) * 2.6f * (1f - walkBlend)
            walkNod + idleLook
        }
    }

    // Wrap all 6 layers in one flipped container so right-facing rigs mirror cleanly left-to-right
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = if (facingRight) 1f else -1f
        }
    ) {
        // 1. Far back leg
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
        // 2. Far front leg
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
        // 3. Torso (steady during grazing with subtle breathing)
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
        // 4. Near back leg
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
        // 5. Near front leg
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
        // 6. Neck & Head hinged at the chest/withers base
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
