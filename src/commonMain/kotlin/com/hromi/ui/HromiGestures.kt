package com.hromi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Контейнер с обновлением списка оттягиванием сверху
 * (аналог PullToRefreshBox из Material 3).
 */
@Composable
fun HromiPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    refreshThreshold: Dp = 68.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val thresholdPx = with(density) { refreshThreshold.toPx() }
    var pullPx by remember { mutableFloatStateOf(0f) }

    val connection = remember(isRefreshing, thresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (pullPx > 0f && available.y < 0f && !isRefreshing) {
                    val consumed = available.y.coerceAtLeast(-pullPx)
                    pullPx += consumed
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!isRefreshing && source == NestedScrollSource.UserInput && available.y > 0f) {
                    pullPx = (pullPx + available.y * 0.55f).coerceIn(0f, thresholdPx * 1.4f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isRefreshing && pullPx >= thresholdPx) {
                    onRefresh()
                }
                pullPx = 0f
                return Velocity.Zero
            }
        }
    }

    val indicatorOffsetDp by animateDpAsState(
        targetValue = when {
            isRefreshing -> 12.dp
            pullPx > 0f -> with(density) { (pullPx * 0.45f).toDp() }
            else -> (-52).dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ptrOffset",
    )
    val progress = (pullPx / thresholdPx).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .nestedScroll(connection)
            .semantics { contentDescription = if (isRefreshing) "Обновление" else "Потяните для обновления" },
    ) {
        content()

        if (isRefreshing || pullPx > 4f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = indicatorOffsetDp)
                    .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 3.dp)
                    .background(HromiColors.Surface, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isRefreshing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HromiIndeterminateCircularProgress(size = 18.dp, strokeWidth = 2.5.dp)
                        HromiText("Обновляю...", color = HromiColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HromiCircularProgressIndicator(progress = progress, size = 18.dp, strokeWidth = 2.5.dp, showPercent = false)
                        HromiText(
                            text = if (progress >= 1f) "Отпустите" else "Потяните",
                            color = HromiColors.InkMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

enum class HromiDismissDirection {
    StartToEnd,
    EndToStart,
}

/**
 * Карточка со свайпом влево/вправо (аналог SwipeToDismissBox из Material 3).
 */
@Composable
fun HromiSwipeToDismissBox(
    onDismiss: (HromiDismissDirection) -> Unit,
    modifier: Modifier = Modifier,
    startLabel: String = "Архив",
    endLabel: String = "Удалить",
    enableStartToEnd: Boolean = true,
    enableEndToStart: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val threshold = widthPx * 0.36f
    val activeDir = when {
        offsetX.value > 12f -> HromiDismissDirection.StartToEnd
        offsetX.value < -12f -> HromiDismissDirection.EndToStart
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .clip(RoundedCornerShape(14.dp))
            .background(
                when (activeDir) {
                    HromiDismissDirection.StartToEnd -> HromiColors.SurfaceLight
                    HromiDismissDirection.EndToStart -> HromiColors.SurfaceMid
                    null -> HromiColors.SurfaceDark
                },
            )
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp)),
    ) {
        // Reveal background labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HromiText(
                text = if (activeDir == HromiDismissDirection.StartToEnd) startLabel else "",
                color = HromiColors.InkDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            HromiText(
                text = if (activeDir == HromiDismissDirection.EndToStart) endLabel else "",
                color = HromiColors.InkLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // Foreground draggable content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(enableStartToEnd, enableEndToStart, widthPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    enableStartToEnd && offsetX.value >= threshold -> {
                                        offsetX.animateTo(widthPx, spring(stiffness = Spring.StiffnessMedium))
                                        onDismiss(HromiDismissDirection.StartToEnd)
                                        offsetX.snapTo(0f)
                                    }
                                    enableEndToStart && offsetX.value <= -threshold -> {
                                        offsetX.animateTo(-widthPx, spring(stiffness = Spring.StiffnessMedium))
                                        onDismiss(HromiDismissDirection.EndToStart)
                                        offsetX.snapTo(0f)
                                    }
                                    else -> {
                                        offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.72f))
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val raw = offsetX.value + dragAmount
                            val clamped = raw.coerceIn(
                                if (enableEndToStart) -widthPx else 0f,
                                if (enableStartToEnd) widthPx else 0f,
                            )
                            scope.launch { offsetX.snapTo(clamped) }
                        },
                    )
                },
            content = content,
        )
    }
}

/**
 * Горизонтальная карусель карточек со снапом (аналог HorizontalCarousel / Pager).
 */
@Composable
fun <T> HromiCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemWidth: Dp = 220.dp,
    itemSpacing: Dp = 12.dp,
    showIndicators: Boolean = true,
    itemContent: @Composable (index: Int, item: T) -> Unit,
) {
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyRow(
            state = listState,
            flingBehavior = snapBehavior,
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(items) { index, item ->
                Box(modifier = Modifier.width(itemWidth)) {
                    itemContent(index, item)
                }
            }
        }

        if (showIndicators && items.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val current = listState.firstVisibleItemIndex.coerceIn(0, items.lastIndex)
                items.indices.forEach { idx ->
                    val active = idx == current
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .background(
                                if (active) HromiColors.SurfaceLight else HromiColors.SurfaceMid,
                                CircleShape,
                            )
                            .border(1.dp, HromiColors.Outline, CircleShape),
                    )
                }
            }
        }
    }
}

/**
 * Боковая выезжающая панель справа (аналог SideSheet из Material 3).
 * Особенно удобна на Desktop JVM и планшетах.
 */
@Composable
fun HromiSideSheet(
    isOpen: Boolean,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetWidth: Dp = 280.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
            ),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Column(
                modifier = Modifier
                    .width(sheetWidth)
                    .fillMaxHeight()
                    .background(HromiColors.Surface)
                    .border(1.dp, HromiColors.Outline)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HromiText(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(HromiColors.SurfaceDark, CircleShape)
                            .border(1.dp, HromiColors.Outline, CircleShape)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Закрыть панель"
                            }
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(11.dp)) {
                            HromiIcons.close(this, HromiColors.InkLight)
                        }
                    }
                }
                HromiDivider()
                content()
            }
        }
    }
}
