package com.hromi.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlinx.coroutines.delay

enum class HromiIconVariant { Dark, Light, White }

@Composable
fun HromiIconButton(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    square: Boolean = false,
    variant: HromiIconVariant = HromiIconVariant.Dark,
    selected: Boolean = false,
    badgeCount: Int? = null,
    badgeDot: Boolean = false,
    onClick: () -> Unit,
    icon: DrawScope.(Color) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val radius = if (square) 12.dp else 999.dp
    val bg by animateColorAsState(
        when {
            selected || variant == HromiIconVariant.White -> HromiColors.SurfaceWhite
            variant == HromiIconVariant.Light -> HromiColors.SurfaceLight
            else -> HromiColors.SurfaceDark
        },
        tween(150),
    )
    val fg by animateColorAsState(
        if (selected || variant != HromiIconVariant.Dark) HromiColors.InkDark else HromiColors.InkLight,
        tween(150),
    )
    val yPress by animateDpAsState(if (pressed) 2.dp else 0.dp, tween(100))
    val shHeight by animateDpAsState(if (pressed) 1.dp else 3.dp, tween(100))

    Box(modifier = modifier.size(size)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .offset(y = yPress)
                .hromiHardShadow(shapeRadius = radius, shadowHeight = shHeight)
                .background(bg, RoundedCornerShape(radius))
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(radius))
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        ) {
            Canvas(modifier = Modifier.size(size * 0.46f)) {
                icon(fg)
            }
        }
        if (badgeCount != null && badgeCount > 0) {
            HromiBadgeNumber(
                count = badgeCount,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp),
            )
        } else if (badgeDot) {
            HromiBadgeDot(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
            )
        }
    }
}

@Composable
fun HromiBadgeDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(11.dp)
            .background(HromiColors.SurfaceWhite, CircleShape)
            .border(2.dp, HromiColors.Outline, CircleShape),
    )
}

@Composable
fun HromiBadgeNumber(count: Int, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
            .background(HromiColors.SurfaceWhite, CircleShape)
            .border(1.dp, HromiColors.Outline, CircleShape)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    ) {
        HromiRollingNumber(
            value = count,
            color = HromiColors.InkDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

// Набор чистых контурных иконок на Canvas (работают на Android/Desktop/iOS/Wasm)
internal object HromiIcons {
    fun chevronLeft(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.65f, size.height * 0.2f)
            lineTo(size.width * 0.35f, size.height * 0.5f)
            lineTo(size.width * 0.65f, size.height * 0.8f)
        }
        drawPath(p, c, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun chevronRight(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.35f, size.height * 0.2f)
            lineTo(size.width * 0.65f, size.height * 0.5f)
            lineTo(size.width * 0.35f, size.height * 0.8f)
        }
        drawPath(p, c, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun chevronUp(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.65f)
            lineTo(size.width * 0.5f, size.height * 0.35f)
            lineTo(size.width * 0.8f, size.height * 0.65f)
        }
        drawPath(p, c, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun chevronDown(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.65f)
            lineTo(size.width * 0.8f, size.height * 0.35f)
        }
        drawPath(p, c, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun plus(s: DrawScope, c: Color) = with(s) {
        drawLine(c, Offset(size.width * 0.5f, size.height * 0.16f), Offset(size.width * 0.5f, size.height * 0.84f), 2.6.dp.toPx(), StrokeCap.Round)
        drawLine(c, Offset(size.width * 0.16f, size.height * 0.5f), Offset(size.width * 0.84f, size.height * 0.5f), 2.6.dp.toPx(), StrokeCap.Round)
    }

    fun bell(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.72f)
            lineTo(size.width * 0.78f, size.height * 0.72f)
            lineTo(size.width * 0.70f, size.height * 0.38f)
            cubicTo(size.width * 0.70f, size.height * 0.14f, size.width * 0.30f, size.height * 0.14f, size.width * 0.30f, size.height * 0.38f)
            close()
        }
        drawPath(p, c, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(c, radius = 1.6.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.85f))
    }

    fun moreVert(s: DrawScope, c: Color) = with(s) {
        listOf(0.22f, 0.5f, 0.78f).forEach { y ->
            drawCircle(c, radius = 1.7.dp.toPx(), center = Offset(size.width * 0.5f, size.height * y))
        }
    }

    fun download(s: DrawScope, c: Color) = with(s) {
        drawLine(c, Offset(size.width * 0.5f, size.height * 0.15f), Offset(size.width * 0.5f, size.height * 0.65f), 2.dp.toPx(), StrokeCap.Round)
        val arr = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.45f)
            lineTo(size.width * 0.5f, size.height * 0.68f)
            lineTo(size.width * 0.72f, size.height * 0.45f)
        }
        drawPath(arr, c, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(c, Offset(size.width * 0.18f, size.height * 0.84f), Offset(size.width * 0.82f, size.height * 0.84f), 2.dp.toPx(), StrokeCap.Round)
    }

    fun star(s: DrawScope, c: Color) = with(s) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val p = Path().apply {
            moveTo(cx, size.height * 0.12f)
            lineTo(size.width * 0.62f, size.height * 0.38f)
            lineTo(size.width * 0.90f, size.height * 0.42f)
            lineTo(size.width * 0.70f, size.height * 0.62f)
            lineTo(size.width * 0.75f, size.height * 0.88f)
            lineTo(cx, size.height * 0.74f)
            lineTo(size.width * 0.25f, size.height * 0.88f)
            lineTo(size.width * 0.30f, size.height * 0.62f)
            lineTo(size.width * 0.10f, size.height * 0.42f)
            lineTo(size.width * 0.38f, size.height * 0.38f)
            close()
        }
        drawPath(p, c, style = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun search(s: DrawScope, c: Color) = with(s) {
        drawCircle(c, radius = size.minDimension * 0.30f, center = Offset(size.width * 0.43f, size.height * 0.43f), style = Stroke(2.dp.toPx()))
        drawLine(c, Offset(size.width * 0.66f, size.height * 0.66f), Offset(size.width * 0.86f, size.height * 0.86f), 2.2.dp.toPx(), StrokeCap.Round)
    }

    fun check(s: DrawScope, c: Color) = with(s) {
        val p = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.50f)
            lineTo(size.width * 0.38f, size.height * 0.72f)
            lineTo(size.width * 0.84f, size.height * 0.25f)
        }
        drawPath(p, c, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun info(s: DrawScope, c: Color) = with(s) {
        drawCircle(c, radius = size.minDimension * 0.42f, style = Stroke(2.dp.toPx()))
        drawCircle(c, radius = 1.2.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.30f))
        drawLine(c, Offset(size.width * 0.5f, size.height * 0.46f), Offset(size.width * 0.5f, size.height * 0.72f), 2.dp.toPx(), StrokeCap.Round)
    }

    fun close(s: DrawScope, c: Color) = with(s) {
        drawLine(c, Offset(size.width * 0.25f, size.height * 0.25f), Offset(size.width * 0.75f, size.height * 0.75f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(c, Offset(size.width * 0.75f, size.height * 0.25f), Offset(size.width * 0.25f, size.height * 0.75f), 2.2.dp.toPx(), StrokeCap.Round)
    }
}
