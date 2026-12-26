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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.TextUnit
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

data class HromiColorScheme(
    val isDark: Boolean,
    val PageBg: Color,
    val Surface: Color,
    val SurfaceDark: Color,
    val SurfaceMid: Color,
    val SurfaceLight: Color,
    val SurfaceWhite: Color,
    val InkLight: Color,
    val InkMuted: Color,
    val InkDark: Color,
    val InputBg: Color,
    val Outline: Color,
)

val HromiDarkColors = HromiColorScheme(
    isDark = true,
    PageBg = Color(0xFF191A1C),       // rgb(25, 26, 28) — Android Studio / IntelliJ
    Surface = Color(0xFF212326),
    SurfaceDark = Color(0xFF2B2D30),
    SurfaceMid = Color(0xFF393B40),
    SurfaceLight = Color(0xFFC7CBD1),
    SurfaceWhite = Color(0xFFFFFFFF),
    InkLight = Color(0xFFDFE1E5),
    InkMuted = Color(0xFF8C919B),
    InkDark = Color(0xFF141416),
    InputBg = Color(0xFF141517),
    Outline = Color.Black,
)

val HromiLightColors = HromiColorScheme(
    isDark = false,
    PageBg = Color(0xFFECEDF0),
    Surface = Color(0xFFF7F8FA),
    SurfaceDark = Color(0xFFE1E3E8),
    SurfaceMid = Color(0xFFCFD3DA),
    SurfaceLight = Color(0xFF2B2D30),
    SurfaceWhite = Color(0xFF141416),
    InkLight = Color(0xFF18191C),
    InkMuted = Color(0xFF5F6570),
    InkDark = Color(0xFFFFFFFF),
    InputBg = Color(0xFFFFFFFF),
    Outline = Color(0xFF141416),
)

val LocalHromiColors = compositionLocalOf { HromiDarkColors }

/**
 * Активная палитра Hromi UI. Поля обёрнуты в Snapshot-state,
 * поэтому переключение HromiTheme(darkTheme = ...) обновляет
 * все компоненты на лету (включая drawBehind и non-composable лямбды).
 */
object HromiColors {
    var isDark by mutableStateOf(HromiDarkColors.isDark)
        private set
    var PageBg by mutableStateOf(HromiDarkColors.PageBg)
        private set
    var Surface by mutableStateOf(HromiDarkColors.Surface)
        private set
    var SurfaceDark by mutableStateOf(HromiDarkColors.SurfaceDark)
        private set
    var SurfaceMid by mutableStateOf(HromiDarkColors.SurfaceMid)
        private set
    var SurfaceLight by mutableStateOf(HromiDarkColors.SurfaceLight)
        private set
    var SurfaceWhite by mutableStateOf(HromiDarkColors.SurfaceWhite)
        private set
    var InkLight by mutableStateOf(HromiDarkColors.InkLight)
        private set
    var InkMuted by mutableStateOf(HromiDarkColors.InkMuted)
        private set
    var InkDark by mutableStateOf(HromiDarkColors.InkDark)
        private set
    var InputBg by mutableStateOf(HromiDarkColors.InputBg)
        private set
    var Outline by mutableStateOf(HromiDarkColors.Outline)
        private set

    fun apply(scheme: HromiColorScheme) {
        if (isDark == scheme.isDark &&
            PageBg == scheme.PageBg &&
            Surface == scheme.Surface &&
            SurfaceDark == scheme.SurfaceDark &&
            SurfaceMid == scheme.SurfaceMid &&
            SurfaceLight == scheme.SurfaceLight &&
            SurfaceWhite == scheme.SurfaceWhite &&
            InkLight == scheme.InkLight &&
            InkMuted == scheme.InkMuted &&
            InkDark == scheme.InkDark &&
            InputBg == scheme.InputBg &&
            Outline == scheme.Outline
        ) return
        isDark = scheme.isDark
        PageBg = scheme.PageBg
        Surface = scheme.Surface
        SurfaceDark = scheme.SurfaceDark
        SurfaceMid = scheme.SurfaceMid
        SurfaceLight = scheme.SurfaceLight
        SurfaceWhite = scheme.SurfaceWhite
        InkLight = scheme.InkLight
        InkMuted = scheme.InkMuted
        InkDark = scheme.InkDark
        InputBg = scheme.InputBg
        Outline = scheme.Outline
    }
}

@Composable
fun HromiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    HromiTheme(
        colors = if (darkTheme) HromiDarkColors else HromiLightColors,
        content = content,
    )
}

@Composable
fun HromiTheme(
    colors: HromiColorScheme,
    content: @Composable () -> Unit,
) {
    SideEffect {
        HromiColors.apply(colors)
    }
    CompositionLocalProvider(LocalHromiColors provides colors) {
        content()
    }
}

enum class HromiButtonStyle(val bg: Color, val fg: Color) {
    Dark(HromiDarkColors.SurfaceDark, HromiDarkColors.InkLight),
    Mid(HromiDarkColors.SurfaceMid, HromiDarkColors.InkLight),
    Light(HromiDarkColors.SurfaceLight, HromiDarkColors.InkDark),
    White(HromiDarkColors.SurfaceWhite, HromiDarkColors.InkDark);

    fun bgColor(): Color = when (this) {
        Dark -> HromiColors.SurfaceDark
        Mid -> HromiColors.SurfaceMid
        Light -> HromiColors.SurfaceLight
        White -> HromiColors.SurfaceWhite
    }

    fun fgColor(): Color = when (this) {
        Dark -> HromiColors.InkLight
        Mid -> HromiColors.InkLight
        Light -> HromiColors.InkDark
        White -> HromiColors.InkDark
    }
}


fun Modifier.hromiHardShadow(
    shapeRadius: Dp,
    shadowHeight: Dp,
): Modifier = drawBehind {
    val r = shapeRadius.toPx().coerceAtMost(min(size.width, size.height) / 2f)
    drawRoundRect(
        color = HromiColors.Outline,
        topLeft = Offset(0f, shadowHeight.toPx()),
        size = size,
        cornerRadius = CornerRadius(r, r),
    )
}

/**
 * Проседание элементов у верхнего и нижнего краёв экрана при прокрутке.
 */
private class HromiSinkCoords {
    var topInRoot: Float = 0f
    var itemHeight: Float = 0f
}

@Composable
fun Modifier.hromiScrollSink(
    viewportHeightPx: Float,
    scrollState: ScrollState,
): Modifier {
    val coords = remember { HromiSinkCoords() }
    val density = LocalDensity.current
    val edgeMaxPx = remember(density) { with(density) { 110.dp.toPx() } }
    val maxShiftPx = remember(density) { with(density) { 14.dp.toPx() } }

    return this
        .onGloballyPositioned { c ->
            coords.topInRoot = c.positionInRoot().y
            coords.itemHeight = c.size.height.toFloat()
        }
        .graphicsLayer {
            // читаем value, чтобы обновлялся только GPU-слой без рекомпозиции
            @Suppress("UNUSED_EXPRESSION")
            scrollState.value
            val itemHeight = coords.itemHeight
            if (viewportHeightPx <= 0f || itemHeight <= 0f) return@graphicsLayer

            val topInRoot = coords.topInRoot
            val edge = min(edgeMaxPx, viewportHeightPx * 0.16f)
            val visBottom = viewportHeightPx - topInRoot
            val visTop = topInRoot + itemHeight

            var f = 1f
            var dir = 0f
            when {
                visBottom < edge -> {
                    f = (visBottom / edge).coerceIn(0f, 1f)
                    dir = 1f
                }
                visTop < edge -> {
                    f = (visTop / edge).coerceIn(0f, 1f)
                    dir = -1f
                }
            }
            if (f < 0.999f) {
                val e = f * f * (3f - 2f * f)
                val sc = 0.91f + 0.09f * e
                scaleX = sc
                scaleY = sc
                translationY = dir * (1f - e) * maxShiftPx
            } else {
                scaleX = 1f
                scaleY = 1f
                translationY = 0f
            }
        }
}

@Composable
fun HromiSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HromiText(
            text = title.uppercase(),
            color = HromiColors.InkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        content()
    }
}

@Composable
fun HromiPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .hromiHardShadow(shapeRadius = 20.dp, shadowHeight = 4.dp)
            .background(HromiColors.Surface, RoundedCornerShape(20.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
fun HromiDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.06f)),
    )
}

@Composable
fun HromiKeyValue(k: String, v: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        HromiText(k, color = HromiColors.InkMuted, fontSize = 14.sp)
        HromiText(v, color = HromiColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Лёгкая обёртка поверх BasicText (compose.foundation) — без зависимости от Material.
 */
@Composable
fun HromiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HromiColors.InkLight,
    fontSize: TextUnit = 15.sp,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    BasicText(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            lineHeight = lineHeight,
            textAlign = textAlign,
        ),
    )
}
