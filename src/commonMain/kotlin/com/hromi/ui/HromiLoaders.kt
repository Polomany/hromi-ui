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
internal fun HromiLoaderCard(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 3.dp)
            .background(HromiColors.SurfaceDark, RoundedCornerShape(16.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(16.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
            content()
        }
        HromiText(
            text = label.uppercase(),
            color = HromiColors.InkMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
        )
    }
}

/**
 * Круг разделяется на 3 маленькие капли, они крутятся по кругу и сливаются обратно.
 * Чистый multiplatform Canvas (плавные Bezier-перемычки без BlurMaskFilter и без WebView).
 */
@Composable
fun HromiGooeyLoader(
    modifier: Modifier = Modifier.size(52.dp),
    color: Color = HromiColors.SurfaceWhite,
) {
    val transition = rememberInfiniteTransition()
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val s = size.minDimension / 64f

        // Фаза разделения: 0 (слиты) -> 1 (разведены) -> 0 (снова слиты)
        val split = when {
            t < 0.10f -> 0f
            t < 0.30f -> CubicBezierEasing(0.45f, 0.05f, 0.55f, 0.95f).transform((t - 0.10f) / 0.20f)
            t < 0.68f -> 1f
            t < 0.90f -> 1f - CubicBezierEasing(0.45f, 0.05f, 0.55f, 0.95f).transform((t - 0.68f) / 0.22f)
            else -> 0f
        }
        val rot = when {
            t < 0.14f -> 0f
            t < 0.82f -> CubicBezierEasing(0.45f, 0.05f, 0.55f, 0.95f).transform((t - 0.14f) / 0.68f) * 360f
            else -> 360f
        }

        val dist = split * 15f * s
        val dropR = (11f - 4f * split) * s
        val centerR = (11f * (1f - split * 0.72f)).coerceAtLeast(0f) * s

        val angles = listOf(-90f, 30f, 150f)
        val centers = angles.map { a ->
            val rad = (a + rot) * (PI / 180.0)
            Offset(cx + (cos(rad) * dist).toFloat(), cy + (sin(rad) * dist).toFloat())
        }

        // Рисуем плавные «перемычки» к центру пока капли не полностью оторвались
        if (centerR > 1f && split < 0.82f) {
            drawCircle(color = color, radius = centerR, center = Offset(cx, cy))
            val bridgeAlpha = (1f - (split / 0.82f)).coerceIn(0f, 1f)
            val strokeW = (dropR * 1.15f * bridgeAlpha).coerceAtLeast(0f)
            centers.forEach { p ->
                drawLine(
                    color = color,
                    start = Offset(cx, cy),
                    end = p,
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
            }
        }
        centers.forEach { p ->
            drawCircle(color = color, radius = dropR, center = p)
        }
    }
}

/**
 * 3 маленькие точки (11dp), разнесённые на 80dp: накладываются в центре и растворяются справа.
 */
@Composable
fun HromiOverlapDots() {
    val transition = rememberInfiniteTransition()
    val raw by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    val dotColors = listOf(HromiColors.SurfaceWhite, HromiColors.SurfaceLight, HromiColors.InkMuted)
    val delays = listOf(0f, 0.51f / 2f, 1.02f / 2f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(width = 80.dp, height = 32.dp),
    ) {
        dotColors.forEachIndexed { idx, col ->
            val p = (raw - delays[idx] + 1f) % 1f
            val tx = when {
                p < 0.18f -> -28f + 14f * (p / 0.18f)
                p < 0.48f -> -14f + 14f * ((p - 0.18f) / 0.30f)
                p < 0.76f -> 0f + 14f * ((p - 0.48f) / 0.28f)
                else -> 14f + 14f * ((p - 0.76f) / 0.24f)
            }
            val sc = when {
                p < 0.18f -> 0.25f + 0.75f * (p / 0.18f)
                p < 0.48f -> 1f + 0.06f * ((p - 0.18f) / 0.30f)
                p < 0.76f -> 1.06f - 0.14f * ((p - 0.48f) / 0.28f)
                else -> 0.92f - 0.72f * ((p - 0.76f) / 0.24f)
            }
            val al = when {
                p < 0.18f -> p / 0.18f
                p < 0.76f -> 1f
                p < 0.94f -> 1f - ((p - 0.76f) / 0.18f)
                else -> 0f
            }

            Box(
                modifier = Modifier
                    .zIndex((idx + 1).toFloat())
                    .offset(x = tx.dp)
                    .size(11.dp)
                    .graphicsLayer { scaleX = sc; scaleY = sc; alpha = al }
                    .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                    .background(col, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape),
            )
        }
    }
}

@Composable
fun HromiSkeletonCard() {
    val transition = rememberInfiniteTransition()
    val shift by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    val shimmer = Brush.linearGradient(
        colors = listOf(HromiColors.SurfaceDark, Color(0xFF3E4147), HromiColors.SurfaceDark),
        start = Offset(shift * 400f, 0f),
        end = Offset((shift + 0.7f) * 400f, 0f),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
            .background(HromiColors.SurfaceDark, RoundedCornerShape(14.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(shimmer, RoundedCornerShape(12.dp))
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp)),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(11.dp)
                    .background(shimmer, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.46f)
                    .height(11.dp)
                    .background(shimmer, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape),
            )
        }
    }
}

@Composable
fun HromiLoadingButton(
    text: String,
    loadingText: String,
    loading: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(if (loading) HromiColors.SurfaceLight else HromiColors.SurfaceWhite, tween(180))
    val yPress by animateDpAsState(if (pressed) 2.dp else 0.dp, tween(100))
    val shHeight by animateDpAsState(if (pressed) 2.dp else 4.dp, tween(100))

    val spin = rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing)),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .offset(y = yPress)
            .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = shHeight)
            .background(bg, RoundedCornerShape(14.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
            .clickable(interactionSource = interaction, indication = null, enabled = !loading, onClick = onClick),
    ) {
        if (loading) {
            Canvas(
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = spin.value },
            ) {
                drawArc(
                    color = HromiColors.InkDark.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = HromiColors.InkDark,
                    startAngle = -90f,
                    sweepAngle = 95f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        HromiText(
            text = if (loading) loadingText else text,
            color = HromiColors.InkDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
