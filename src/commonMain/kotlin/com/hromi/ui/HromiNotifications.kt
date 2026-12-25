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

enum class HromiNotifType { Info, Success, Warning, Error }

@Stable
data class HromiNotification(
    val id: Int,
    val type: HromiNotifType,
    val title: String,
    val message: String,
    val actionLabel: String = "Открыть",
    val durationMs: Long = 4200L,
)

@Stable
class HromiNotificationController {
    private var nextId = 1
    val active = mutableStateListOf<HromiNotification>()
    val history = mutableStateListOf<HromiNotification>()

    fun push(type: HromiNotifType) {
        val (title, msg, act) = when (type) {
            HromiNotifType.Info -> Triple("Обновление доступно", "Hromi UI Kit v2.5 готов к установке", "Открыть")
            HromiNotifType.Success -> Triple("APK успешно подписан", "app-release-signed.apk · схема V2 + V3", "Показать")
            HromiNotifType.Warning -> Triple("Проверьте ключ", "Срок действия сертификата истекает скоро", "Детали")
            HromiNotifType.Error -> Triple("Ошибка сборки", "Не найден keystore по указанному пути", "Повторить")
        }
        val item = HromiNotification(nextId++, type, title, msg, act)
        history.add(0, item)
        if (active.size >= 4) active.removeAt(0)
        active.add(item)
    }

    fun dismiss(id: Int) {
        active.removeAll { it.id == id }
    }

    fun clearAll() {
        active.clear()
        history.clear()
    }
}

@Composable
fun HromiNotificationStack(
    controller: HromiNotificationController,
    onActionClick: (HromiNotification) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        controller.active.forEach { item ->
            androidx.compose.runtime.key(item.id) {
                HromiNotificationCard(
                    item = item,
                    onDismiss = { controller.dismiss(item.id) },
                    onAction = {
                        onActionClick(item)
                    },
                )
            }
        }
    }
}

@Composable
private fun HromiNotificationCard(
    item: HromiNotification,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
) {
    val bg = when (item.type) {
        HromiNotifType.Success -> HromiColors.SurfaceWhite
        HromiNotifType.Warning -> HromiColors.SurfaceLight
        HromiNotifType.Error -> Color(0xFF231B1C)
        HromiNotifType.Info -> HromiColors.SurfaceDark
    }
    val fg = when (item.type) {
        HromiNotifType.Success, HromiNotifType.Warning -> HromiColors.InkDark
        HromiNotifType.Error -> Color(0xFFFFE4E6)
        HromiNotifType.Info -> HromiColors.InkLight
    }
    val icoBg = if (item.type == HromiNotifType.Success || item.type == HromiNotifType.Warning) HromiColors.SurfaceDark else HromiColors.SurfaceWhite
    val icoFg = if (icoBg == HromiColors.SurfaceDark) HromiColors.SurfaceWhite else HromiColors.InkDark

    var dragX by remember { mutableFloatStateOf(0f) }
    var exiting by remember { mutableStateOf(false) }
    var exitSwipeDir by remember { mutableFloatStateOf(0f) }
    val timer = remember { androidx.compose.animation.core.Animatable(1f) }
    val appear = remember { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(item.id) {
        appear.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
    }

    LaunchedEffect(item.id, exiting) {
        if (!exiting) {
            timer.animateTo(0f, tween(item.durationMs.toInt(), easing = LinearEasing))
            exitSwipeDir = 0f
            exiting = true
        } else {
            appear.animateTo(0f, tween(220, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)))
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = appear.value
                val swipeAlpha = (1f - abs(dragX) / 260f).coerceIn(0.2f, 1f)
                val extraX = if (exiting && exitSwipeDir != 0f) exitSwipeDir * (1f - p) * 280f else 0f
                val slideY = if (exitSwipeDir == 0f) (1f - p) * -42.dp.toPx() else 0f
                translationX = dragX + extraX
                translationY = slideY
                val sc = 0.94f + 0.06f * p
                scaleX = sc
                scaleY = sc
                alpha = (p * swipeAlpha).coerceIn(0f, 1f)
            }
            .pointerInput(item.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(dragX) > 120f) {
                            exitSwipeDir = if (dragX >= 0f) 1f else -1f
                            exiting = true
                        } else {
                            dragX = 0f
                        }
                    },
                    onDragCancel = { dragX = 0f },
                ) { _, delta -> if (!exiting) dragX += delta }
            }
            .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 5.dp)
            .background(bg, RoundedCornerShape(16.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 10.dp, top = 11.dp, bottom = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .hromiHardShadow(shapeRadius = 9.dp, shadowHeight = 2.dp)
                        .background(icoBg, RoundedCornerShape(9.dp))
                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(9.dp)),
                ) {
                    Canvas(modifier = Modifier.size(15.dp)) {
                        when (item.type) {
                            HromiNotifType.Success -> HromiIcons.check(this, icoFg)
                            HromiNotifType.Error -> HromiIcons.close(this, icoFg)
                            else -> HromiIcons.info(this, icoFg)
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    HromiText(item.title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    HromiText(item.message, color = fg.copy(alpha = 0.82f), fontSize = 12.sp)
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                            .background(icoBg, CircleShape)
                            .border(1.dp, HromiColors.Outline, CircleShape)
                            .clickable {
                                if (!exiting) {
                                    onAction()
                                    exitSwipeDir = 0f
                                    exiting = true
                                }
                            }
                            .padding(horizontal = 11.dp, vertical = 4.dp),
                    ) {
                        HromiText(item.actionLabel, color = icoFg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(24.dp).clickable {
                        if (!exiting) {
                            exitSwipeDir = 0f
                            exiting = true
                        }
                    },
                ) {
                    Canvas(modifier = Modifier.size(11.dp)) { HromiIcons.close(this, fg.copy(alpha = 0.65f)) }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(timer.value)
                    .height(3.dp)
                    .background(fg.copy(alpha = 0.28f)),
            )
        }
    }
}
