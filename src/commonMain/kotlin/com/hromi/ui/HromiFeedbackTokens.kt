package com.hromi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Единые типографические токены Hromi UI (аналог Typography из Material 3).
 */
object HromiTypography {
    val displayLarge = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.0).sp, lineHeight = 40.sp)
    val headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp, lineHeight = 30.sp)
    val titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.1).sp, lineHeight = 24.sp)
    val titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
    val bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp)
    val bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp)
    val labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp)
    val labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
    val monoCode = TextStyle(fontSize = 12.5.sp, fontFamily = FontFamily.Monospace, lineHeight = 18.sp)
}

/**
 * Единые токены скруглений Hromi UI (аналог Shapes из Material 3).
 */
object HromiShapes {
    val extraSmall = RoundedCornerShape(6.dp)
    val small = RoundedCornerShape(10.dp)
    val medium = RoundedCornerShape(14.dp)
    val large = RoundedCornerShape(20.dp)
    val extraLarge = RoundedCornerShape(28.dp)
    val full = CircleShape
}

/**
 * Текст с поддержкой готовых стилей из HromiTypography.
 */
@Composable
fun HromiStyledText(
    text: String,
    style: TextStyle = HromiTypography.bodyMedium,
    color: Color = HromiColors.InkLight,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    BasicText(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow,
        style = style.copy(color = color, textAlign = textAlign),
    )
}

/**
 * Модель и очередь снэкбаров (аналог SnackbarHostState из Material 3).
 */
data class HromiSnackbarData(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val durationMs: Long = 2800L,
    val onAction: (() -> Unit)? = null,
)

class HromiSnackbarHostState {
    private var nextId = 1L
    internal val queue = mutableStateListOf<HromiSnackbarData>()
    val current: HromiSnackbarData? get() = queue.firstOrNull()

    fun show(
        message: String,
        actionLabel: String? = null,
        durationMs: Long = 2800L,
        onAction: (() -> Unit)? = null,
    ) {
        queue.add(
            HromiSnackbarData(
                id = nextId++,
                message = message,
                actionLabel = actionLabel,
                durationMs = durationMs,
                onAction = onAction,
            ),
        )
    }

    fun dismissCurrent() {
        if (queue.isNotEmpty()) queue.removeAt(0)
    }
}

@Composable
fun rememberHromiSnackbarHostState(): HromiSnackbarHostState = remember { HromiSnackbarHostState() }

/**
 * Отображает очередь снэкбаров с авто-скрытием и кнопкой действия.
 */
@Composable
fun HromiSnackbarHost(
    hostState: HromiSnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val current = hostState.current

    LaunchedEffect(current?.id) {
        if (current != null) {
            delay(current.durationMs)
            if (hostState.current?.id == current.id) {
                hostState.dismissCurrent()
            }
        }
    }

    AnimatedVisibility(
        visible = current != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier,
    ) {
        if (current != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 4.dp)
                    .background(HromiColors.SurfaceWhite, HromiShapes.medium)
                    .border(1.5.dp, HromiColors.Outline, HromiShapes.medium)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HromiText(
                    text = current.message,
                    color = HromiColors.InkDark,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (current.actionLabel != null) {
                    Box(
                        modifier = Modifier
                            .background(HromiColors.InkDark.copy(alpha = 0.14f), HromiShapes.small)
                            .semantics {
                                role = Role.Button
                                contentDescription = current.actionLabel
                            }
                            .clickable {
                                current.onAction?.invoke()
                                hostState.dismissCurrent()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        HromiText(
                            text = current.actionLabel,
                            color = HromiColors.InkDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .semantics {
                            role = Role.Button
                            contentDescription = "Закрыть уведомление"
                        }
                        .clickable { hostState.dismissCurrent() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        HromiIcons.close(this, HromiColors.InkDark)
                    }
                }
            }
        }
    }
}

/**
 * Круговой индикатор прогресса с процентами (аналог CircularProgressIndicator).
 */
@Composable
fun HromiCircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 5.dp,
    showPercent: Boolean = true,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val trackColor = HromiColors.InputBg
    val activeColor = HromiColors.SurfaceLight
    val outlineColor = HromiColors.Outline

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
                contentDescription = "Прогресс ${(clamped * 100).roundToInt()} процентов"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = outlineColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx + 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (clamped > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = clamped * 360f,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        if (showPercent) {
            HromiText(
                text = "${(clamped * 100).roundToInt()}%",
                color = HromiColors.InkLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

/**
 * Бесконечный круговой индикатор загрузки (аналог indeterminate CircularProgressIndicator).
 */
@Composable
fun HromiIndeterminateCircularProgress(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    strokeWidth: Dp = 4.dp,
) {
    val transition = rememberInfiniteTransition(label = "hromiCirc")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "circAngle",
    )
    val trackColor = HromiColors.InputBg
    val activeColor = HromiColors.SurfaceLight

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Загрузка" },
    ) {
        val strokePx = strokeWidth.toPx()
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = activeColor,
            startAngle = angle,
            sweepAngle = 110f,
            useCenter = false,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}

/**
 * Расширенный тултип с заголовком, текстом и кнопкой действия (аналог RichTooltip).
 */
@Composable
fun HromiRichTooltip(
    expanded: Boolean,
    title: String,
    text: String,
    onDismiss: () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    width: Dp = 230.dp,
    content: @Composable () -> Unit,
) {
    Box {
        content()
        if (expanded) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -140),
                onDismissRequest = onDismiss,
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    modifier = Modifier
                        .width(width)
                        .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 4.dp)
                        .background(HromiColors.Surface, HromiShapes.medium)
                        .border(1.5.dp, HromiColors.Outline, HromiShapes.medium)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HromiStyledText(text = title, style = HromiTypography.titleMedium)
                    HromiStyledText(text = text, style = HromiTypography.bodyMedium, color = HromiColors.InkMuted)
                    if (actionLabel != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .background(HromiColors.SurfaceLight, HromiShapes.small)
                                .border(1.dp, HromiColors.Outline, HromiShapes.small)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = actionLabel
                                }
                                .clickable {
                                    onAction?.invoke()
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            HromiText(text = actionLabel, color = HromiColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Хелперы доступности (a11y) для сторонних экранов на Hromi UI.
 */
fun Modifier.hromiSemanticsButton(label: String): Modifier = this.semantics {
    role = Role.Button
    contentDescription = label
}

fun Modifier.hromiSemanticsToggle(label: String, checked: Boolean): Modifier = this.semantics {
    role = Role.Switch
    contentDescription = label
    stateDescription = if (checked) "Включено" else "Выключено"
}
