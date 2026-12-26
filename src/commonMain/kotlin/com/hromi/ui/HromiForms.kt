package com.hromi.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Слайдер с двумя ползунками (аналог RangeSlider из Material 3).
 */
@Composable
fun HromiRangeSlider(
    values: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    label: String? = null,
    unit: String = "",
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val startF = ((values.start - valueRange.start) / span).coerceIn(0f, 1f)
    val endF = ((values.endInclusive - valueRange.start) / span).coerceIn(startF, 1f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (label != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HromiText(text = label, color = HromiColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                        .background(HromiColors.SurfaceLight, CircleShape)
                        .border(1.dp, HromiColors.Outline, CircleShape)
                        .padding(horizontal = 9.dp, vertical = 2.dp),
                ) {
                    HromiText(
                        text = "${values.start.roundToInt()}–${values.endInclusive.roundToInt()}$unit",
                        color = HromiColors.InkDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val density = LocalDensity.current
            val thumbSize = 24.dp
            val widthPx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }
            val thumbPx = with(density) { thumbSize.toPx() }

            fun fractionAt(x: Float): Float = ((x - thumbPx / 2f) / widthPx).coerceIn(0f, 1f)
            fun valueAt(f: Float): Float = valueRange.start + f * span

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .pointerInput(valueRange, values) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val f = fractionAt(down.position.x)
                            var draggingStart = abs(f - startF) <= abs(f - endF)
                            fun emit(curF: Float) {
                                val v = valueAt(curF)
                                if (draggingStart) {
                                    onValueChange(v.coerceIn(valueRange.start, values.endInclusive)..values.endInclusive)
                                } else {
                                    onValueChange(values.start..v.coerceIn(values.start, valueRange.endInclusive))
                                }
                            }
                            emit(f)
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                change.consume()
                                emit(fractionAt(change.position.x))
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                // Track background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = thumbSize / 2)
                        .height(8.dp)
                        .background(HromiColors.InputBg, CircleShape)
                        .border(1.dp, HromiColors.Outline, CircleShape),
                )
                // Active range bar
                val startDp = with(density) { (startF * widthPx).toDp() }
                val activeW = with(density) { ((endF - startF) * widthPx).toDp() }
                Box(
                    modifier = Modifier
                        .padding(start = thumbSize / 2 + startDp)
                        .width(activeW.coerceAtLeast(2.dp))
                        .height(8.dp)
                        .background(HromiColors.SurfaceLight, CircleShape)
                        .border(1.dp, HromiColors.Outline, CircleShape),
                )
                // Start thumb
                Box(
                    modifier = Modifier
                        .offset { IntOffset((startF * widthPx).roundToInt(), 0) }
                        .size(thumbSize)
                        .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                        .background(HromiColors.SurfaceWhite, CircleShape)
                        .border(1.5.dp, HromiColors.Outline, CircleShape),
                )
                // End thumb
                Box(
                    modifier = Modifier
                        .offset { IntOffset((endF * widthPx).roundToInt(), 0) }
                        .size(thumbSize)
                        .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                        .background(HromiColors.SurfaceWhite, CircleShape)
                        .border(1.5.dp, HromiColors.Outline, CircleShape),
                )
            }
        }
    }
}

/**
 * Продвинутое поле ввода (аналог OutlinedTextField из Material 3):
 * label, supportingText, error-состояние, счётчик символов, пароль (показать/скрыть) и кнопка очистки.
 */
@Composable
fun HromiOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    isPassword: Boolean = false,
    maxLength: Int? = null,
    singleLine: Boolean = true,
    clearable: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> HromiColors.SurfaceWhite
        focused -> HromiColors.SurfaceLight
        else -> HromiColors.Outline
    }
    val borderWidth = if (focused || isError) 1.5.dp else 1.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (label != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HromiText(
                    text = if (isError) "$label *" else label,
                    color = if (focused || isError) HromiColors.InkLight else HromiColors.InkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (maxLength != null) {
                    HromiText(
                        text = "${value.length}/$maxLength",
                        color = if (value.length >= maxLength) HromiColors.InkLight else HromiColors.InkMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
                .background(HromiColors.InputBg, RoundedCornerShape(14.dp))
                .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leadingContent != null) leadingContent()

            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    HromiText(
                        text = placeholder,
                        color = HromiColors.InkMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = { next ->
                        if (maxLength == null || next.length <= maxLength) {
                            onValueChange(next)
                        }
                    },
                    singleLine = singleLine,
                    interactionSource = interaction,
                    cursorBrush = SolidColor(HromiColors.InkLight),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    textStyle = TextStyle(
                        color = HromiColors.InkLight,
                        fontSize = 14.sp,
                        fontFamily = if (isPassword && !passwordVisible) FontFamily.Monospace else FontFamily.Default,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (isPassword) {
                Box(
                    modifier = Modifier
                        .background(HromiColors.SurfaceDark, RoundedCornerShape(8.dp))
                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(8.dp))
                        .clickable { passwordVisible = !passwordVisible }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    HromiText(
                        text = if (passwordVisible) "Скрыть" else "Показать",
                        color = HromiColors.InkLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (clearable && value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(HromiColors.SurfaceMid, CircleShape)
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        HromiIcons.close(this, HromiColors.InkLight)
                    }
                }
            }

            if (trailingContent != null) trailingContent()
        }

        if (supportingText != null) {
            HromiText(
                text = if (isError) "! $supportingText" else supportingText,
                color = if (isError) HromiColors.InkLight else HromiColors.InkMuted,
                fontSize = 12.sp,
                fontWeight = if (isError) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * Состояния чекбокса с тройной логикой (аналог ToggleableState из Compose).
 */
enum class HromiToggleState {
    Off,
    On,
    Indeterminate,
}

/**
 * Чекбокс с тремя состояниями (Off / On / Indeterminate).
 */
@Composable
fun HromiTriStateCheckbox(
    state: HromiToggleState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = state != HromiToggleState.Off
    val shadowShift by animateDpAsState(
        targetValue = if (active) 2.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "triCheck",
    )

    Box(
        modifier = modifier
            .size(24.dp)
            .hromiHardShadow(shapeRadius = 7.dp, shadowHeight = shadowShift)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) HromiColors.SurfaceLight else HromiColors.SurfaceDark, RoundedCornerShape(7.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            HromiToggleState.Off -> Unit
            HromiToggleState.On -> Canvas(modifier = Modifier.size(14.dp)) {
                HromiIcons.check(this, HromiColors.InkDark)
            }
            HromiToggleState.Indeterminate -> Canvas(modifier = Modifier.size(14.dp)) {
                drawLine(
                    color = HromiColors.InkDark,
                    start = Offset(size.width * 0.18f, size.height / 2f),
                    end = Offset(size.width * 0.82f, size.height / 2f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * Строка с заголовком и HromiTriStateCheckbox.
 */
@Composable
fun HromiTriStateCheckboxRow(
    label: String,
    state: HromiToggleState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HromiTriStateCheckbox(state = state, onClick = onClick)
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            HromiText(text = label, color = HromiColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                HromiText(text = subtitle, color = HromiColors.InkMuted, fontSize = 12.sp)
            }
        }
    }
}

/**
 * Выпадающий список поверх остальных элементов через Popup
 * (аналог ExposedDropdownMenu из Material 3).
 */
@Composable
fun HromiSelectMenu(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableStateOf(0) }
    var triggerHeightPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (label != null) {
            HromiText(
                text = label,
                color = if (expanded) HromiColors.InkLight else HromiColors.InkMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged {
                        triggerWidthPx = it.width
                        triggerHeightPx = it.height
                    }
                    .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
                    .background(HromiColors.SurfaceDark, RoundedCornerShape(14.dp))
                    .border(if (expanded) 1.5.dp else 1.dp, if (expanded) HromiColors.SurfaceLight else HromiColors.Outline, RoundedCornerShape(14.dp))
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                HromiText(
                    text = selected,
                    color = HromiColors.InkLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Canvas(modifier = Modifier.size(16.dp)) {
                    if (expanded) HromiIcons.chevronUp(this, HromiColors.InkMuted)
                    else HromiIcons.chevronDown(this, HromiColors.InkMuted)
                }
            }

            if (expanded) {
                val widthDp = with(density) { triggerWidthPx.toDp() }
                val gapPx = with(density) { 6.dp.roundToPx() }
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, triggerHeightPx + gapPx),
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    Column(
                        modifier = Modifier
                            .width(widthDp.coerceAtLeast(180.dp))
                            .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 4.dp)
                            .background(HromiColors.Surface, RoundedCornerShape(14.dp))
                            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        options.forEach { option ->
                            val isSel = option == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) HromiColors.SurfaceLight else Color.Transparent)
                                    .clickable {
                                        onSelect(option)
                                        expanded = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                HromiText(
                                    text = option,
                                    color = if (isSel) HromiColors.InkDark else HromiColors.InkLight,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                )
                                if (isSel) {
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        HromiIcons.check(this, HromiColors.InkDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
