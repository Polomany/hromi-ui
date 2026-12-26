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
import kotlinx.coroutines.launch

private val RELEASE_DIST_DP = 34.dp
private val BASE_MAX_STRETCH_DP = 17.dp
private val BASE_MAX_SHIFT_DP = 5.dp

/**
 * Состояние одного пальца для независимого мультитача и эффекта проминания соседей.
 */
@Stable
private class HromiPointerState(
    val id: PointerId,
    var rootPos: Offset,
)

/**
 * Общий трекер пальцев в рамках строки кнопок:
 * позволяет сжимать/растягивать несколько кнопок одновременно без борьбы.
 */
@Stable
private class HromiRowController {
    val pointers = mutableStateMapOf<PointerId, Offset>()
    val pressedKeys = mutableStateMapOf<Int, Boolean>()

    fun pressedCount(): Int = pressedKeys.values.count { it }.coerceAtLeast(0)
}

/**
 * Готовый экран со всеми компонентами Hromi UI Kit.
 */

data class HromiButtonSpec(
    val label: String,
    val style: HromiButtonStyle,
)

@Composable
fun HromiButtonRow(
    items: List<HromiButtonSpec>,
    stretchScale: Float = 1f,
    modifier: Modifier = Modifier,
    onSnap: () -> Unit = {},
    onClick: (String) -> Unit,
) {
    val controller = remember(items.size) { HromiRowController() }
    val density = LocalDensity.current
    val releaseDistPx = with(density) { RELEASE_DIST_DP.toPx() }
    val maxStretchPx = with(density) { BASE_MAX_STRETCH_DP.toPx() } * stretchScale
    val maxShiftPx = with(density) { BASE_MAX_SHIFT_DP.toPx() } * stretchScale

    // Храним живые координаты нажатий для расчёта проминания соседних кнопок
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pressedCount = controller.pressedCount()
        val share = if (pressedCount > 0) 0.7f / pressedCount else 0f

        items.forEachIndexed { idx, spec ->
            val isPressed = controller.pressedKeys[idx] == true
            val weight by animateFloatAsState(
                targetValue = if (isPressed) 1f + share else 1f,
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            HromiTactileButton(
                spec = spec,
                index = idx,
                controller = controller,
                releaseDistPx = releaseDistPx,
                maxStretchPx = maxStretchPx,
                maxShiftPx = maxShiftPx,
                modifier = Modifier
                    .weight(weight)
                    .zIndex(if (isPressed) 5f else 1f),
                onSnap = onSnap,
                onClick = { onClick(spec.label) },
            )
        }
    }
}

@Composable
private fun HromiTactileButton(
    spec: HromiButtonSpec,
    index: Int,
    controller: HromiRowController,
    releaseDistPx: Float,
    maxStretchPx: Float,
    maxShiftPx: Float,
    modifier: Modifier = Modifier,
    onSnap: () -> Unit,
    onClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var pressed by remember { mutableStateOf(false) }
    var snappedOut by remember { mutableStateOf(false) }
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var localAnchor by remember { mutableStateOf(Offset.Zero) }
    var litPos by remember { mutableStateOf<Offset?>(null) }

    val pAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
    )

    // Упругие пружины растяжения края (px, py) и сдвига тела (tx, ty)
    val pullX = remember { Animatable(0f) }
    val pullY = remember { Animatable(0f) }
    val shiftX = remember { Animatable(0f) }
    val shiftY = remember { Animatable(0f) }

    val buttonHeight = 64.dp + (18.dp * pAnim)
    val shadowDp = (5f - pAnim * 4f).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(buttonHeight)
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
            .graphicsLayer {
                translationX = shiftX.value
                translationY = shiftY.value + with(density) { (pAnim * 4f).dp.toPx() }
            }
            .pointerInput(releaseDistPx, maxStretchPx, maxShiftPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pid = down.id
                    pressed = true
                    snappedOut = false
                    controller.pressedKeys[index] = true
                    litPos = down.position
                    localAnchor = down.position
                    controller.pointers[pid] = rootTopLeft + down.position

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pid } ?: break
                        if (!change.pressed) break

                        val pos = change.position
                        controller.pointers[pid] = rootTopLeft + pos
                        litPos = pos

                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val cx = pos.x.coerceIn(0f, w)
                        val cy = pos.y.coerceIn(0f, h)
                        val vx = pos.x - cx
                        val vy = pos.y - cy
                        val dist = hypot(vx, vy)

                        if (dist > releaseDistPx) {
                            // Отщёлкиваем — кнопка возвращается упругой пружиной
                            snappedOut = true
                            pressed = false
                            controller.pressedKeys[index] = false
                            litPos = null
                            onSnap()
                            scope.launch {
                                pullX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                            }
                            scope.launch {
                                pullY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                            }
                            scope.launch {
                                shiftX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                            }
                            scope.launch {
                                shiftY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                            }
                            break
                        }

                        if (dist > 0.1f) {
                            val ratio = (dist / releaseDistPx).coerceIn(0f, 1f)
                            val elastic = ratio.pow(0.85f)
                            val nx = vx / dist
                            val ny = vy / dist
                            localAnchor = Offset(cx, cy)
                            scope.launch {
                                pullX.snapTo(nx * elastic * maxStretchPx)
                                pullY.snapTo(ny * elastic * maxStretchPx)
                                shiftX.snapTo(nx * elastic * maxShiftPx)
                                shiftY.snapTo(ny * elastic * maxShiftPx)
                            }
                        } else {
                            localAnchor = pos
                            scope.launch {
                                pullX.snapTo(0f)
                                pullY.snapTo(0f)
                                shiftX.snapTo(0f)
                                shiftY.snapTo(0f)
                            }
                        }
                    }

                    controller.pointers.remove(pid)
                    if (!snappedOut) {
                        pressed = false
                        controller.pressedKeys[index] = false
                        litPos = null
                        onClick()
                    }
                    scope.launch {
                        pullX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                    }
                    scope.launch {
                        pullY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                    }
                    scope.launch {
                        shiftX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                    }
                    scope.launch {
                        shiftY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                    }
                }
            },
    ) {
        // Рисуем деформированный силуэт кнопки + жёсткую тень + блик
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = h / 2f + (with(density) { 14.dp.toPx() } - h / 2f) * pAnim
            val dentZone = with(density) { 60.dp.toPx() }

            // Ближайший чужой палец для эффекта проминания края
            var dentX = 0f
            var dentY = 0f
            var dentDepth = 0f
            if (!pressed) {
                var bestDist = dentZone
                for ((_, rp) in controller.pointers) {
                    val lp = rp.x - rootTopLeft.x
                    val tp = rp.y - rootTopLeft.y
                    val dx = max(max(-lp, 0f), lp - w)
                    val dy = max(max(-tp, 0f), tp - h)
                    val d = hypot(dx, dy)
                    if (d > 0f && d < bestDist) {
                        bestDist = d
                        dentX = lp
                        dentY = tp
                    }
                }
                if (bestDist < dentZone) {
                    dentDepth = with(density) { 14.dp.toPx() } *
                        (1f - bestDist / dentZone) *
                        (bestDist / with(density) { 6.dp.toPx() }).coerceAtMost(1f)
                }
            }

            val path = buildDeformedButtonPath(
                w = w,
                h = h,
                r = r,
                dentX = dentX,
                dentY = dentY,
                dentDepth = dentDepth,
                anchorX = localAnchor.x,
                anchorY = localAnchor.y,
                pullX = pullX.value,
                pullY = pullY.value,
            )

            val zPx = shadowDp.toPx()
            // Жёсткая нижняя тень
            translate(top = zPx) {
                drawPath(path = path, color = HromiColors.Outline)
            }
            // Основная заливка
            drawPath(path = path, color = spec.style.bgColor())
            // свечение при нажатии убрано (чистый матовый отклик)
            // Чёткий 1dp чёрный контур
            drawPath(
                path = path,
                color = HromiColors.Outline,
                style = Stroke(width = with(density) { 1.dp.toPx() }),
            )
        }

        HromiText(
            text = spec.label,
            color = spec.style.fgColor(),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.graphicsLayer {
                translationX = pullX.value * 0.18f
                translationY = pullY.value * 0.18f
            },
        )
    }
}

private fun buildDeformedButtonPath(
    w: Float,
    h: Float,
    r: Float,
    dentX: Float,
    dentY: Float,
    dentDepth: Float,
    anchorX: Float,
    anchorY: Float,
    pullX: Float,
    pullY: Float,
): Path {
    val rad = r.coerceIn(0f, min(w, h) / 2f)
    val hasDent = dentDepth > 0.05f
    val hasPull = abs(pullX) > 0.05f || abs(pullY) > 0.05f
    val spread = if (hasPull) 1800f + hypot(pullX, pullY) * 70f else 1f

    val pts = ArrayList<FloatArray>(96)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, nx: Float, ny: Float) {
        val len = hypot(x2 - x1, y2 - y1)
        val n = if (hasDent || hasPull) max(1, ceil(len / 8f).toInt()) else 1
        for (k in 0 until n) {
            val t = k.toFloat() / n
            pts.add(floatArrayOf(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t, nx, ny))
        }
    }

    val arcSteps = if (hasDent || hasPull) 6 else 5
    fun arc(cx: Float, cy: Float, startAngle: Float) {
        for (k in 0 until arcSteps) {
            val a = startAngle + k.toFloat() / arcSteps * (PI.toFloat() / 2f)
            val c = cos(a)
            val s = sin(a)
            pts.add(floatArrayOf(cx + rad * c, cy + rad * s, -c, -s))
        }
    }

    line(rad, 0f, w - rad, 0f, 0f, 1f); arc(w - rad, rad, -PI.toFloat() / 2f)
    line(w, rad, w, h - rad, -1f, 0f); arc(w - rad, h - rad, 0f)
    line(w - rad, h, rad, h, 0f, -1f); arc(rad, h - rad, PI.toFloat() / 2f)
    line(0f, h - rad, 0f, rad, 1f, 0f); arc(rad, rad, PI.toFloat())

    val path = Path()
    pts.forEachIndexed { idx, p ->
        var x = p[0]
        var y = p[1]
        if (hasDent) {
            val d2 = (x - dentX) * (x - dentX) + (y - dentY) * (y - dentY)
            val d = dentDepth * exp(-d2 / 1600f)
            x += p[2] * d
            y += p[3] * d
        }
        if (hasPull) {
            val p2 = (x - anchorX) * (x - anchorX) + (y - anchorY) * (y - anchorY)
            val f = exp(-p2 / spread)
            x += pullX * f
            y += pullY * f
        }
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
