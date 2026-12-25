package com.hromi.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun HromiSliderBlock(
    title: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    onDragEnd: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HromiText(title, color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            HromiValuePill(value = value, suffix = "%")
        }
        HromiSlider(
            value = value,
            valueRange = valueRange,
            onValueChange = onValueChange,
            onDragEnd = onDragEnd,
        )
    }
}

@Composable
fun HromiSlider(
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    onDragEnd: () -> Unit = {},
) {
    var dragging by remember { mutableStateOf(false) }
    val fraction = ((value - valueRange.first).toFloat() / (valueRange.last - valueRange.first)).coerceIn(0f, 1f)
    val thumbScaleX by animateFloatAsState(if (dragging) 1.14f else 1f, spring(0.6f, 400f))
    val thumbScaleY by animateFloatAsState(if (dragging) 0.92f else 1f, spring(0.6f, 400f))
    val thumbRadius by animateDpAsState(if (dragging) 10.dp else 14.dp, tween(140))
    val thumbShadow by animateDpAsState(if (dragging) 1.dp else 4.dp, tween(120))
    val thumbY by animateDpAsState(if (dragging) 2.dp else 0.dp, tween(120))

    BoxWithConstraints(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val r = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange((valueRange.first + r * (valueRange.last - valueRange.first)).roundToInt())
                    onDragEnd()
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false; onDragEnd() },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    change.consume()
                    val r = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange((valueRange.first + r * (valueRange.last - valueRange.first)).roundToInt())
                }
            },
    ) {
        val totalWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        // Трек
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                .background(HromiColors.SurfaceDark, CircleShape)
                .border(1.dp, HromiColors.Outline, CircleShape)
                .clip(CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(HromiColors.SurfaceWhite, CircleShape),
            )
        }
        // Бегунок
        Box(
            modifier = Modifier
                .offset { IntOffset((fraction * totalWidthPx - 14.dp.toPx()).roundToInt(), thumbY.roundToPx()) }
                .size(28.dp)
                .graphicsLayer { scaleX = thumbScaleX; scaleY = thumbScaleY }
                .hromiHardShadow(shapeRadius = thumbRadius, shadowHeight = thumbShadow)
                .background(HromiColors.SurfaceWhite, RoundedCornerShape(thumbRadius))
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(thumbRadius)),
        )
    }
}
