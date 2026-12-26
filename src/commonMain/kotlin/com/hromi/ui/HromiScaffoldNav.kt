package com.hromi.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Описание пункта навигации для HromiNavigationBar и HromiNavigationRail.
 */
data class HromiNavItem(
    val label: String,
    val badgeCount: Int = 0,
    val icon: ((DrawScope, Color) -> Unit)? = null,
)

/**
 * Главный каркас экрана (аналог Scaffold из Material 3).
 * Автоматически измеряет topBar/bottomBar и передаёт точный PaddingValues в content.
 */
@Composable
fun HromiScaffold(
    modifier: Modifier = Modifier,
    backgroundColor: Color = HromiColors.PageBg,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    var topHeightPx by remember { mutableIntStateOf(0) }
    var bottomHeightPx by remember { mutableIntStateOf(0) }

    val topPadding: Dp = with(density) { topHeightPx.toDp() }
    val bottomPadding: Dp = with(density) { bottomHeightPx.toDp() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content(PaddingValues(top = topPadding, bottom = bottomPadding))
        }

        if (topBar != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .onSizeChanged { topHeightPx = it.height },
            ) {
                topBar()
            }
        }

        if (bottomBar != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { bottomHeightPx = it.height },
            ) {
                bottomBar()
            }
        }

        if (snackbarHost != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomPadding + 14.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                snackbarHost()
            }
        }

        if (floatingActionButton != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = bottomPadding + 16.dp, end = 16.dp),
            ) {
                floatingActionButton()
            }
        }
    }
}

/**
 * Нижняя панель навигации (аналог NavigationBar из Material 3).
 */
@Composable
fun HromiNavigationBar(
    items: List<HromiNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HromiColors.Surface)
            .border(1.dp, HromiColors.Outline)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val shift by animateDpAsState(
                targetValue = if (pressed) 2.dp else 0.dp,
                animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.7f),
                label = "navBarShift",
            )
            val shadowH = if (selected) (2.dp - shift).coerceAtLeast(0.dp) else 0.dp
            val fg = if (selected) HromiColors.InkDark else HromiColors.InkMuted

            Column(
                modifier = Modifier
                    .weight(1f)
                    .offset(y = shift)
                    .then(
                        if (selected) {
                            Modifier
                                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = shadowH)
                                .background(HromiColors.SurfaceLight, RoundedCornerShape(14.dp))
                                .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                        } else {
                            Modifier.clip(RoundedCornerShape(14.dp))
                        },
                    )
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onSelect(index) },
                    )
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    if (item.icon != null) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            item.icon.invoke(this, fg)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(fg, CircleShape),
                        )
                    }
                    if (item.badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .offset(x = 8.dp, y = (-5).dp)
                                .background(HromiColors.SurfaceWhite, CircleShape)
                                .border(1.dp, HromiColors.Outline, CircleShape)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            HromiText(
                                text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                color = HromiColors.InkDark,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                HromiText(
                    text = item.label,
                    color = fg,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Вертикальная боковая навигация для планшетов и Desktop JVM (аналог NavigationRail).
 */
@Composable
fun HromiNavigationRail(
    items: List<HromiNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .width(78.dp)
            .fillMaxHeight()
            .background(HromiColors.Surface)
            .border(1.dp, HromiColors.Outline)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (header != null) {
            header()
            Spacer(Modifier.height(4.dp))
        }
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val fg = if (selected) HromiColors.InkDark else HromiColors.InkMuted
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (selected) {
                            Modifier
                                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 2.dp)
                                .background(HromiColors.SurfaceLight, RoundedCornerShape(14.dp))
                                .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                        } else {
                            Modifier.clip(RoundedCornerShape(14.dp))
                        },
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    if (item.icon != null) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            item.icon.invoke(this, fg)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(fg, CircleShape),
                        )
                    }
                    if (item.badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .offset(x = 7.dp, y = (-5).dp)
                                .size(7.dp)
                                .background(HromiColors.SurfaceWhite, CircleShape)
                                .border(1.dp, HromiColors.Outline, CircleShape),
                        )
                    }
                }
                HromiText(
                    text = item.label,
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Выезжающее боковое меню (аналог ModalNavigationDrawer из Material 3).
 */
@Composable
fun HromiNavigationDrawer(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    drawerWidth: Dp = 264.dp,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()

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
                initialOffsetX = { -it },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
            ),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            Column(
                modifier = Modifier
                    .width(drawerWidth)
                    .fillMaxHeight()
                    .background(HromiColors.Surface)
                    .border(1.dp, HromiColors.Outline)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = drawerContent,
            )
        }
    }
}

/**
 * Пункт внутри HromiNavigationDrawer.
 */
@Composable
fun HromiDrawerItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    icon: ((DrawScope, Color) -> Unit)? = null,
) {
    val bg = if (selected) HromiColors.SurfaceLight else Color.Transparent
    val fg = if (selected) HromiColors.InkDark else HromiColors.InkLight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier
                        .hromiHardShadow(shapeRadius = 12.dp, shadowHeight = 2.dp)
                        .background(bg, RoundedCornerShape(12.dp))
                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp))
                } else {
                    Modifier.clip(RoundedCornerShape(12.dp))
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            Canvas(modifier = Modifier.size(16.dp)) {
                icon.invoke(this, fg)
            }
        }
        HromiText(
            text = label,
            color = fg,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .background(
                        if (selected) HromiColors.InkDark.copy(alpha = 0.14f) else HromiColors.SurfaceDark,
                        CircleShape,
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                HromiText(
                    text = badge,
                    color = fg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
