package com.hromi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Верхние табы-фильтры витрины (Все, Ввод, Навигация, Данные, Фидбек, Новые).
 */
@Composable
public fun HromiTopFilterTabs(
    tabs: List<Pair<String, Int>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 3.dp)
            .background(HromiColors.Surface, CircleShape)
            .border(1.dp, HromiColors.Outline, CircleShape)
            .horizontalScroll(scroll)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { idx, (label, count) ->
            val selected = idx == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) HromiColors.SurfaceWhite else Color.Transparent,
                animationSpec = tween(160),
                label = "topTabBg",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) HromiColors.InkDark else HromiColors.InkMuted,
                animationSpec = tween(160),
                label = "topTabFg",
            )
            Row(
                modifier = Modifier
                    .then(
                        if (selected) {
                            Modifier
                                .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                                .border(1.dp, HromiColors.Outline, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .background(bg, CircleShape)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(idx) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HromiText(
                    text = label,
                    color = fg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0x22141416) else Color(0x18FFFFFF),
                            CircleShape,
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HromiText(
                        text = count.toString(),
                        color = fg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

/**
 * Небольшая плашка «Новое» рядом с заголовком секции.
 */
@Composable
internal fun HromiNewSection(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HromiText(
                text = title.uppercase(),
                color = HromiColors.InkMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.96.sp,
            )
            Box(
                modifier = Modifier
                    .background(HromiColors.SurfaceMid, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                HromiText(
                    text = "НОВОЕ",
                    color = HromiColors.InkLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
            }
        }
        content()
    }
}

/**
 * Модальное окно подтверждения (Alert Dialog).
 */
@Composable
public fun HromiAlertDialog(
    visible: Boolean,
    title: String,
    description: String,
    confirmLabel: String = "Подтвердить",
    cancelLabel: String = "Отмена",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x9E000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                ) + fadeIn(tween(160)),
                exit = scaleOut(targetScale = 0.94f, animationSpec = tween(140)) + fadeOut(tween(120)),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .hromiHardShadow(shapeRadius = 22.dp, shadowHeight = 6.dp)
                        .background(HromiColors.Surface, RoundedCornerShape(22.dp))
                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(22.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {}
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HromiText(
                        text = title,
                        color = HromiColors.InkLight,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    HromiText(
                        text = description,
                        color = HromiColors.InkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HromiActionButton(text = cancelLabel, primary = false, onClick = onDismiss)
                        HromiActionButton(text = confirmLabel, primary = true, onClick = onConfirm)
                    }
                }
            }
        }
    }
}

/**
 * Нижняя выдвижная шторка (Bottom Sheet).
 */
@Composable
public fun HromiBottomSheet(
    visible: Boolean,
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x9E000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(200),
                ),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .background(
                            HromiColors.Surface,
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        )
                        .border(
                            1.dp,
                            HromiColors.Outline,
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {}
                        .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp)
                            .height(4.dp)
                            .background(HromiColors.SurfaceMid, CircleShape),
                    )
                    HromiText(
                        text = title,
                        color = HromiColors.InkLight,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    options.forEach { opt ->
                        val selected = opt == selectedOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 2.dp)
                                .background(
                                    if (selected) HromiColors.SurfaceLight else HromiColors.SurfaceDark,
                                    RoundedCornerShape(14.dp),
                                )
                                .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelect(opt) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiText(
                                text = opt,
                                color = if (selected) HromiColors.InkDark else HromiColors.InkLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (selected) {
                                HromiText(
                                    text = "✓",
                                    color = HromiColors.InkDark,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    ) {
                        HromiActionButton(text = "Закрыть", primary = false, onClick = onDismiss)
                        HromiActionButton(text = "Применить", primary = true, onClick = onApply)
                    }
                }
            }
        }
    }
}

/**
 * Выпадающий список (Select / Dropdown) + кнопка контекстного меню.
 */
@Composable
public fun HromiDropdown(
    labelPrefix: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
                .background(HromiColors.SurfaceDark, RoundedCornerShape(14.dp))
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HromiText(
                text = "$labelPrefix: $selectedOption",
                color = HromiColors.InkLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            HromiText(
                text = if (expanded) "▲" else "▼",
                color = HromiColors.InkMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(spring(stiffness = 420f)) + fadeIn(tween(120)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(100)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 4.dp)
                    .background(HromiColors.Surface, RoundedCornerShape(16.dp))
                    .border(1.dp, HromiColors.Outline, RoundedCornerShape(16.dp))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                options.forEach { opt ->
                    val selected = opt == selectedOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) HromiColors.SurfaceLight else Color.Transparent,
                                RoundedCornerShape(10.dp),
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onSelect(opt)
                                expanded = false
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HromiText(
                            text = opt,
                            color = if (selected) HromiColors.InkDark else HromiColors.InkLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (selected) {
                            HromiText(
                                text = "✓",
                                color = HromiColors.InkDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Превью навигации: Bottom Nav Bar + выдвижной Drawer.
 */
@Composable
public fun HromiNavPreview(
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navItems = listOf(
        "Главная" to "Последние сборки: 1.0.6 (GitHub Packages)",
        "Поиск" to "Поиск по 28 компонентам Hromi UI",
        "Логи" to "2 новых уведомления из Actions",
        "Профиль" to "Polomany · Pavlodar",
    )
    val drawerItems = listOf("Обзор", "Компоненты", "Токены", "Релизы")
    var activeNav by remember { mutableStateOf(0) }
    var activeDrawer by remember { mutableStateOf(0) }
    var drawerOpen by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(HromiColors.PageBg)
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(16.dp))
            .clipToBounds(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HromiColors.SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .hromiHardShadow(shapeRadius = 9.dp, shadowHeight = 2.dp)
                        .background(HromiColors.SurfaceMid, RoundedCornerShape(9.dp))
                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { drawerOpen = !drawerOpen },
                    contentAlignment = Alignment.Center,
                ) {
                    HromiText("≡", color = HromiColors.InkLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                HromiText(
                    text = "${drawerItems[activeDrawer]} · ${navItems[activeNav].first}",
                    color = HromiColors.InkLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(HromiColors.Outline),
            )

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                HromiText(
                    text = navItems[activeNav].first,
                    color = HromiColors.InkLight,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(3.dp))
                HromiText(
                    text = navItems[activeNav].second,
                    color = HromiColors.InkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            // Bottom Nav Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(HromiColors.Outline),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HromiColors.Surface)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                navItems.forEachIndexed { idx, (label, _) ->
                    val selected = idx == activeNav
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (selected) {
                                    Modifier
                                        .hromiHardShadow(shapeRadius = 12.dp, shadowHeight = 2.dp)
                                        .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp))
                                } else Modifier
                            )
                            .background(
                                if (selected) HromiColors.SurfaceLight else Color.Transparent,
                                RoundedCornerShape(12.dp),
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeNav = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        HromiText(
                            text = label,
                            color = if (selected) HromiColors.InkDark else HromiColors.InkMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        if (idx == 2) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-6).dp, y = (-3).dp)
                                    .size(7.dp)
                                    .background(HromiColors.SurfaceWhite, CircleShape)
                                    .border(1.dp, HromiColors.Outline, CircleShape),
                            )
                        }
                    }
                }
            }
        }

        // Slide-out Drawer scrim
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(150)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { drawerOpen = false },
            )
        }

        // Slide-out Drawer
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f),
            ),
            exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(180)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(190.dp)
                    .background(HromiColors.Surface)
                    .border(1.dp, HromiColors.Outline)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HromiText(
                    text = "Hromi Studio",
                    color = HromiColors.InkLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                )
                HromiDivider()
                drawerItems.forEachIndexed { idx, label ->
                    val selected = idx == activeDrawer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) HromiColors.SurfaceWhite else Color.Transparent,
                                RoundedCornerShape(10.dp),
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                activeDrawer = idx
                                drawerOpen = false
                                onToast("Открыто: $label")
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        HromiText(
                            text = label,
                            color = if (selected) HromiColors.InkDark else HromiColors.InkLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Круглый или квадратный аватар с опциональной точкой статуса.
 */
@Composable
public fun HromiAvatar(
    initials: String,
    bg: Color,
    fg: Color,
    size: Dp = 40.dp,
    roundedSquare: Boolean = false,
    online: Boolean? = null,
    modifier: Modifier = Modifier,
) {
    val shape = if (roundedSquare) RoundedCornerShape(12.dp) else CircleShape
    val radius = if (roundedSquare) 12.dp else 999.dp
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hromiHardShadow(shapeRadius = radius, shadowHeight = 2.dp)
                .background(bg, shape)
                .border(1.dp, HromiColors.Outline, shape),
            contentAlignment = Alignment.Center,
        ) {
            HromiText(
                text = initials,
                color = fg,
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        if (online != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .background(
                        if (online) HromiColors.SurfaceWhite else HromiColors.SurfaceMid,
                        CircleShape,
                    )
                    .border(1.5.dp, HromiColors.Outline, CircleShape),
            )
        }
    }
}

/**
 * Карточка Skeleton-загрузки с плавной пульсацией.
 */
@Composable
public fun HromiSkeletonCard(
    loaded: Boolean,
    modifier: Modifier = Modifier,
) {
    val inf = rememberInfiniteTransition(label = "skel")
    val pulseAlpha by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skelAlpha",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HromiColors.PageBg, RoundedCornerShape(14.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!loaded) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .alpha(pulseAlpha)
                    .background(HromiColors.SurfaceMid, RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(12.dp)
                        .alpha(pulseAlpha)
                        .background(HromiColors.SurfaceMid, RoundedCornerShape(6.dp)),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(10.dp)
                        .alpha(pulseAlpha)
                        .background(HromiColors.SurfaceDark, RoundedCornerShape(6.dp)),
                )
            }
        } else {
            HromiAvatar(
                initials = "1.0",
                bg = HromiColors.SurfaceWhite,
                fg = HromiColors.InkDark,
                size = 42.dp,
                roundedSquare = true,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                HromiText("hromi-ui 1.0.6", color = HromiColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                HromiText("Сборка успешна · 2m 50s · без лагов", color = HromiColors.InkMuted, fontSize = 12.sp)
            }
        }
    }
}

/**
 * Числовой степпер `− N +`.
 */
@Composable
public fun HromiStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = 99,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 2.dp)
            .background(HromiColors.PageBg, RoundedCornerShape(14.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HromiMiniSquareBtn("−", enabled = value > minValue) {
            onValueChange((value - 1).coerceAtLeast(minValue))
        }
        Box(modifier = Modifier.widthIn(min = 28.dp), contentAlignment = Alignment.Center) {
            HromiRollingNumber(
                value = value,
                color = HromiColors.InkLight,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        HromiMiniSquareBtn("+", enabled = value < maxValue) {
            onValueChange((value + 1).coerceAtMost(maxValue))
        }
    }
}

@Composable
private fun HromiMiniSquareBtn(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .hromiHardShadow(shapeRadius = 10.dp, shadowHeight = 2.dp)
            .background(HromiColors.SurfaceDark, RoundedCornerShape(10.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HromiText(symbol, color = HromiColors.InkLight, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/**
 * Рейтинг (5 звёзд).
 */
@Composable
public fun HromiStarRating(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (i in 1..5) {
            val on = i <= rating
            HromiText(
                text = "★",
                color = if (on) HromiColors.SurfaceWhite else HromiColors.SurfaceMid,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onRatingChange(i) }
                    .padding(horizontal = 2.dp),
            )
        }
        Spacer(Modifier.width(4.dp))
        HromiText("$rating / 5", color = HromiColors.InkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Пагинация `< 1 2 3 … 8 >`.
 */
@Composable
public fun HromiPagination(
    currentPage: Int,
    totalPages: Int = 8,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = listOf(1, 2, 3)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        HromiPageBtn("‹", active = false, enabled = currentPage > 1) { onPageChange(currentPage - 1) }
        pages.forEach { p ->
            HromiPageBtn(p.toString(), active = currentPage == p, enabled = true) { onPageChange(p) }
        }
        HromiText("…", color = HromiColors.InkMuted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 2.dp))
        HromiPageBtn(totalPages.toString(), active = currentPage == totalPages, enabled = true) { onPageChange(totalPages) }
        HromiPageBtn("›", active = false, enabled = currentPage < totalPages) { onPageChange(currentPage + 1) }
    }
}

@Composable
private fun HromiPageBtn(
    text: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .widthIn(min = 34.dp)
            .height(34.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .hromiHardShadow(shapeRadius = 10.dp, shadowHeight = 2.dp)
            .background(
                if (active) HromiColors.SurfaceWhite else HromiColors.SurfaceDark,
                RoundedCornerShape(10.dp),
            )
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        HromiText(
            text = text,
            color = if (active) HromiColors.InkDark else HromiColors.InkLight,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * Хлебные крошки (Breadcrumbs).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun HromiBreadcrumbs(
    items: List<String>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEachIndexed { idx, label ->
            val active = idx == activeIndex
            Box(
                modifier = Modifier
                    .background(
                        if (active) HromiColors.SurfaceDark else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .then(
                        if (active) Modifier.border(1.dp, HromiColors.Outline, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
            ) {
                HromiText(
                    text = label,
                    color = if (active) HromiColors.InkLight else HromiColors.InkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (idx < items.lastIndex) {
                HromiText(
                    text = "/",
                    color = HromiColors.InkMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/**
 * Пошаговый мастер (Step Wizard).
 */
@Composable
public fun HromiStepWizard(
    steps: List<String>,
    currentStep: Int,
    onStepClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        steps.forEachIndexed { idx, label ->
            val active = idx == currentStep
            val done = idx < currentStep
            val bg = when {
                active -> HromiColors.SurfaceWhite
                done -> HromiColors.SurfaceMid
                else -> HromiColors.PageBg
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (active) Modifier.hromiHardShadow(shapeRadius = 12.dp, shadowHeight = 2.dp)
                        else Modifier
                    )
                    .background(bg, RoundedCornerShape(12.dp))
                    .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onStepClick(idx) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(
                            when {
                                active -> HromiColors.InkDark
                                done -> HromiColors.SurfaceLight
                                else -> HromiColors.SurfaceDark
                            },
                            CircleShape,
                        )
                        .border(1.dp, HromiColors.Outline, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    HromiText(
                        text = if (done) "✓" else (idx + 1).toString(),
                        color = when {
                            active -> HromiColors.SurfaceWhite
                            done -> HromiColors.InkDark
                            else -> HromiColors.InkMuted
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                HromiText(
                    text = label,
                    color = when {
                        active -> HromiColors.InkDark
                        done -> HromiColors.InkLight
                        else -> HromiColors.InkMuted
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Пустое состояние с мини-логотипом Hromi (4 диагональные полосы).
 */
@Composable
public fun HromiEmptyState(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HromiColors.PageBg, RoundedCornerShape(16.dp))
            .border(1.dp, HromiColors.SurfaceMid, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .hromiHardShadow(shapeRadius = 13.dp, shadowHeight = 3.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(HromiColors.PageBg)
                .border(1.dp, HromiColors.Outline, RoundedCornerShape(13.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                rotate(degrees = -45f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                    drawRoundRect(
                        color = Color(0xFF393B40),
                        topLeft = Offset(-w * 0.25f, h * 0.14f),
                        size = Size(w * 0.9f, h * 0.24f),
                        cornerRadius = CornerRadius(h * 0.12f),
                    )
                    drawRoundRect(
                        color = Color(0xFFC7CBD1),
                        topLeft = Offset(-w * 0.2f, h * 0.34f),
                        size = Size(w * 1.0f, h * 0.27f),
                        cornerRadius = CornerRadius(h * 0.135f),
                    )
                    drawRoundRect(
                        color = Color(0xFFFFFFFF),
                        topLeft = Offset(-w * 0.15f, h * 0.56f),
                        size = Size(w * 1.05f, h * 0.30f),
                        cornerRadius = CornerRadius(h * 0.15f),
                    )
                    drawRoundRect(
                        color = Color(0xFF777A80),
                        topLeft = Offset(w * 0.05f, h * 0.78f),
                        size = Size(w * 0.75f, h * 0.22f),
                        cornerRadius = CornerRadius(h * 0.11f),
                    )
                }
            }
        }
        HromiText(title, color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        HromiText(
            text = subtitle,
            color = HromiColors.InkMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 260.dp),
        )
        HromiActionButton(text = ctaLabel, primary = true, onClick = onCtaClick)
    }
}

/**
 * Расширяемая кнопка Extended FAB.
 */
@Composable
public fun HromiExtendedFab(
    text: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizPad by animateDpAsState(
        targetValue = if (expanded) 18.dp else 14.dp,
        animationSpec = spring(stiffness = 420f),
        label = "extFabPad",
    )
    Row(
        modifier = modifier
            .height(48.dp)
            .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 4.dp)
            .background(HromiColors.SurfaceWhite, RoundedCornerShape(16.dp))
            .border(1.dp, HromiColors.Outline, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = horizPad),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (expanded) 8.dp else 0.dp),
    ) {
        HromiText("+", color = HromiColors.InkDark, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        AnimatedVisibility(visible = expanded) {
            HromiText(
                text = text,
                color = HromiColors.InkDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Сетка цветовых токенов и типографической шкалы Hromi.
 */
@Composable
public fun HromiColorTokens(
    onTokenClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = listOf(
        Triple("PageBg", "#191A1C", HromiColors.PageBg),
        Triple("Surface", "#212326", HromiColors.Surface),
        Triple("SurfaceDark", "#2B2D30", HromiColors.SurfaceDark),
        Triple("SurfaceMid", "#393B40", HromiColors.SurfaceMid),
        Triple("SurfaceLight", "#C7CBD1", HromiColors.SurfaceLight),
        Triple("SurfaceWhite", "#FFFFFF", HromiColors.SurfaceWhite),
        Triple("InkMuted", "#8C919B", HromiColors.InkMuted),
        Triple("Outline", "#000000", HromiColors.Outline),
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tokens.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { (name, hex, color) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 2.dp)
                            .background(HromiColors.PageBg, RoundedCornerShape(14.dp))
                            .border(1.dp, HromiColors.Outline, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTokenClick("$name $hex") }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(color, RoundedCornerShape(10.dp))
                                .border(1.dp, HromiColors.Outline, RoundedCornerShape(10.dp)),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            HromiText(name, color = HromiColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            HromiText(hex, color = HromiColors.InkMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
        HromiDivider()
        HromiTypeScaleRow("Display Hromi", "28 / 700", 22.sp, FontWeight.Bold, HromiColors.InkLight)
        HromiTypeScaleRow("Title Компонент", "16 / 700", 16.sp, FontWeight.Bold, HromiColors.InkLight)
        HromiTypeScaleRow("Body Описание состояния", "14 / 500", 14.sp, FontWeight.Medium, HromiColors.InkLight)
        HromiTypeScaleRow("CAPTION СЕКЦИЯ", "12 / 700", 12.sp, FontWeight.Bold, HromiColors.InkMuted)
    }
}

@Composable
private fun HromiTypeScaleRow(
    sample: String,
    meta: String,
    size: androidx.compose.ui.unit.TextUnit,
    weight: FontWeight,
    color: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        HromiText(sample, color = color, fontSize = size, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        HromiText(meta, color = HromiColors.InkMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}
