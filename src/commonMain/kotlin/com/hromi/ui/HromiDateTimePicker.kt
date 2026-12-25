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

private val HROMI_MONTHS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
)
private val HROMI_MONTHS_GEN = listOf(
    "января", "февраля", "марта", "апреля", "мая", "июня",
    "июля", "августа", "сентября", "октября", "ноября", "декабря",
)
private val HROMI_WEEKDAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun daysInMonth(year: Int, monthZeroBased: Int): Int = when (monthZeroBased) {
    1 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
    3, 5, 8, 10 -> 30
    else -> 31
}

// Алгоритм Сакамото для дня недели (0 = Пн .. 6 = Вс) без платформенных Calendar/LocalDate
private fun firstWeekdayOffset(year: Int, monthZeroBased: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (monthZeroBased < 2) year - 1 else year
    val sunBased = (y + y / 4 - y / 100 + y / 400 + t[monthZeroBased] + 1) % 7
    return (sunBased + 6) % 7
}

@Composable
fun HromiDatePicker(
    year: Int,
    month: Int,
    selectedDay: Int,
    onMonthChange: (year: Int, month: Int) -> Unit,
    onDaySelect: (day: Int) -> Unit,
) {
    var slideDir by remember { mutableIntStateOf(1) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HromiIconButton(size = 38.dp, onClick = {
                slideDir = -1
                if (month == 0) onMonthChange(year - 1, 11) else onMonthChange(year, month - 1)
            }) { HromiIcons.chevronLeft(this, it) }

            AnimatedContent(
                targetState = Pair(year, month),
                transitionSpec = {
                    (slideInHorizontally(tween(220)) { if (slideDir > 0) it / 3 else -it / 3 } + fadeIn(tween(180)))
                        .togetherWith(
                            slideOutHorizontally(tween(220)) { if (slideDir > 0) -it / 3 else it / 3 } + fadeOut(tween(140))
                        )
                },
            ) { (y, m) ->
                HromiText("${HROMI_MONTHS[m]} $y", color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            HromiIconButton(size = 38.dp, onClick = {
                slideDir = 1
                if (month == 11) onMonthChange(year + 1, 0) else onMonthChange(year, month + 1)
            }) { HromiIcons.chevronRight(this, it) }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            HROMI_WEEKDAYS.forEach { d ->
                HromiText(
                    text = d,
                    color = HromiColors.InkMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        AnimatedContent(
            targetState = Pair(year, month),
            transitionSpec = {
                (slideInHorizontally(tween(240)) { if (slideDir > 0) it / 5 else -it / 5 } + fadeIn(tween(200)))
                    .togetherWith(
                        slideOutHorizontally(tween(200)) { if (slideDir > 0) -it / 5 else it / 5 } + fadeOut(tween(140))
                    )
            },
        ) { (y, m) ->
            val offset = firstWeekdayOffset(y, m)
            val total = daysInMonth(y, m)
            val rows = (offset + total + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 7) {
                            val d = r * 7 + c - offset + 1
                            if (d < 1 || d > total) {
                                Spacer(Modifier.weight(1f).height(36.dp))
                            } else {
                                val sel = d == selectedDay
                                val pop by animateFloatAsState(
                                    if (sel) 1f else 0.96f,
                                    spring(dampingRatio = 0.52f, stiffness = 480f),
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .graphicsLayer { scaleX = pop; scaleY = pop }
                                        .then(if (sel) Modifier.hromiHardShadow(10.dp, 3.dp) else Modifier)
                                        .background(
                                            if (sel) HromiColors.SurfaceWhite else Color.Transparent,
                                            RoundedCornerShape(10.dp),
                                        )
                                        .border(
                                            1.dp,
                                            if (sel) HromiColors.Outline else Color.Transparent,
                                            RoundedCornerShape(10.dp),
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) { onDaySelect(d) },
                                ) {
                                    HromiText(
                                        text = d.toString(),
                                        color = if (sel) HromiColors.InkDark else HromiColors.InkLight,
                                        fontSize = 13.sp,
                                        fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HromiDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HromiText("Выбрано", color = HromiColors.InkMuted, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HromiValuePill(value = selectedDay, suffix = "")
                HromiText("${HROMI_MONTHS_GEN[month]} $year", color = HromiColors.InkLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HromiTimePicker(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        HromiTimeColumn(
            value = hour,
            onPlus = { onHourChange((hour + 1) % 24) },
            onMinus = { onHourChange((hour + 23) % 24) },
        )
        HromiText(
            text = ":",
            color = HromiColors.InkMuted,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        HromiTimeColumn(
            value = minute,
            onPlus = { onMinuteChange((minute + 5) % 60) },
            onMinus = { onMinuteChange((minute + 55) % 60) },
        )
    }
}

@Composable
private fun HromiTimeColumn(
    value: Int,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HromiIconButton(size = 42.dp, square = true, onClick = onPlus) { HromiIcons.chevronUp(this, it) }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 72.dp, height = 56.dp)
                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
                .background(HromiColors.InputBg, RoundedCornerShape(14.dp))
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HromiRollingNumber(
                    value = value / 10,
                    color = HromiColors.InkLight,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                HromiRollingNumber(
                    value = value % 10,
                    color = HromiColors.InkLight,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        HromiIconButton(size = 42.dp, square = true, onClick = onMinus) { HromiIcons.chevronDown(this, it) }
    }
}
