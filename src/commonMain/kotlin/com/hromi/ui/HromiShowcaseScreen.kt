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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HromiShowcaseScreen() {
    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var stretchPct by remember { mutableIntStateOf(100) }
    var compressPct by remember { mutableIntStateOf(65) }
    var autoSave by remember { mutableStateOf(true) }
    var signV2 by remember { mutableStateOf(false) }
    var hapticEnabled by remember { mutableStateOf(true) }

    var checkHash by remember { mutableStateOf(true) }
    var checkZip by remember { mutableStateOf(false) }
    var checkBackup by remember { mutableStateOf(true) }

    var buildMode by remember { mutableStateOf("Release") }
    val selectedChips = remember { mutableStateListOf("arm64-v8a") }
    var apkName by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    var progressPct by remember { mutableIntStateOf(68) }
    var progressRunning by remember { mutableStateOf(false) }
    var simLoading by remember { mutableStateOf(false) }

    var toastText by remember { mutableStateOf<String?>(null) }
    var toastJobId by remember { mutableIntStateOf(0) }
    var starSelected by remember { mutableStateOf(false) }
    var segIndex by remember { mutableIntStateOf(0) }
    var snackVisible by remember { mutableStateOf(false) }
    var tipOpen by remember { mutableStateOf(false) }
    var fabRotated by remember { mutableStateOf(false) }
    var calYear by remember { mutableIntStateOf(2026) }
    var calMonth by remember { mutableIntStateOf(11) }
    var calDay by remember { mutableIntStateOf(25) }
    var tpHour by remember { mutableIntStateOf(14) }
    var tpMin by remember { mutableIntStateOf(30) }
    var searchQuery by remember { mutableStateOf("") }
    var exp1 by remember { mutableStateOf(true) }
    var exp2 by remember { mutableStateOf(false) }
    val notifCtrl = remember { HromiNotificationController() }

    fun pulse(strong: Boolean = false) {
        if (hapticEnabled) {
            haptic.performHapticFeedback(
                if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }

    fun showToast(msg: String) {
        toastText = msg
        val id = ++toastJobId
        scope.launch {
            delay(1400)
            if (toastJobId == id) toastText = null
        }
    }

    LaunchedEffect(progressRunning) {
        if (!progressRunning) return@LaunchedEffect
        if (progressPct >= 100) progressPct = 0
        while (progressRunning && progressPct < 100) {
            delay(140)
            progressPct = (progressPct + Random.nextInt(4, 13)).coerceAtMost(100)
        }
        if (progressPct >= 100) {
            progressRunning = false
            pulse(strong = true)
            showToast("Готово: 100%")
        }
    }

    var viewportHeightPx by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HromiColors.PageBg)
            .onGloballyPositioned { viewportHeightPx = it.size.height.toFloat() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ——— Шапка ———
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .hromiScrollSink(viewportHeightPx, scrollState)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                HromiText(
                    text = "Hromi",
                    color = HromiColors.InkLight,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
                Box(
                    modifier = Modifier
                        .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                        .background(HromiColors.SurfaceLight, CircleShape)
                        .border(1.dp, HromiColors.Outline, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HromiText(
                            text = "UI Kit · ",
                            color = HromiColors.InkDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        HromiRollingNumber(
                            value = stretchPct,
                            suffix = "%",
                            color = HromiColors.InkDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // ——— 1. Кнопки ———
            HromiSection("Кнопки") {
                val stretchScale = stretchPct / 100f
                HromiButtonRow(
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                    items = listOf(
                        HromiButtonSpec("Старт", HromiButtonStyle.Dark),
                        HromiButtonSpec("Файл", HromiButtonStyle.White),
                        HromiButtonSpec("Ещё", HromiButtonStyle.Light),
                    ),
                    stretchScale = stretchScale,
                    onSnap = { pulse(true) },
                    onClick = { label ->
                        pulse()
                        showToast("Нажато: $label")
                    },
                )
                HromiButtonRow(
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                    items = listOf(
                        HromiButtonSpec("Назад", HromiButtonStyle.Light),
                        HromiButtonSpec("Далее", HromiButtonStyle.Mid),
                    ),
                    stretchScale = stretchScale,
                    onSnap = { pulse(true) },
                    onClick = { label ->
                        pulse()
                        showToast("Нажато: $label")
                    },
                )
                HromiButtonRow(
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                    items = listOf(
                        HromiButtonSpec("Подписать APK", HromiButtonStyle.White),
                    ),
                    stretchScale = stretchScale,
                    onSnap = { pulse(true) },
                    onClick = { label ->
                        pulse()
                        showToast("Нажато: $label")
                    },
                )
            }

            // ——— 2. Переключатели ———
            HromiSection("Переключатели") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiSwitchRow(
                        title = "Автосохранение",
                        subtitle = "Сохранять проект перед сборкой",
                        checked = autoSave,
                        onCheckedChange = {
                            autoSave = it; pulse()
                            showToast("Автосохранение: ${if (it) "вкл" else "выкл"}")
                        },
                    )
                    HromiDivider()
                    HromiSwitchRow(
                        title = "Подпись V2 / V3",
                        subtitle = "Проверка целостности всего APK",
                        checked = signV2,
                        onCheckedChange = {
                            signV2 = it; pulse()
                            showToast("Подпись V2 / V3: ${if (it) "вкл" else "выкл"}")
                        },
                    )
                    HromiDivider()
                    HromiSwitchRow(
                        title = "Виброотклик",
                        subtitle = "Короткий импульс при отщёлкивании",
                        checked = hapticEnabled,
                        onCheckedChange = {
                            hapticEnabled = it; pulse()
                            showToast("Виброотклик: ${if (it) "вкл" else "выкл"}")
                        },
                    )
                }
            }

            // ——— 3. Чекбоксы ———
            HromiSection("Чекбоксы") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiCheckboxRow(
                        title = "Проверить хеш SHA-256",
                        subtitle = "Перед упаковкой финального файла",
                        checked = checkHash,
                        onCheckedChange = {
                            checkHash = it; pulse()
                            showToast("Проверить хеш SHA-256: ${if (it) "отмечено" else "снято"}")
                        },
                    )
                    HromiDivider()
                    HromiCheckboxRow(
                        title = "Упаковать в ZIP-архив",
                        subtitle = "Добавить ключи и отчёт сборки",
                        checked = checkZip,
                        onCheckedChange = {
                            checkZip = it; pulse()
                            showToast("Упаковать в ZIP-архив: ${if (it) "отмечено" else "снято"}")
                        },
                    )
                    HromiDivider()
                    HromiCheckboxRow(
                        title = "Создать резервную копию",
                        subtitle = "Сохранить старый APK рядом",
                        checked = checkBackup,
                        onCheckedChange = {
                            checkBackup = it; pulse()
                            showToast("Создать резервную копию: ${if (it) "отмечено" else "снято"}")
                        },
                    )
                }
            }

            // ——— 4. Радио-кнопки ———
            HromiSection("Радио-кнопки") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiRadioRow(
                        title = "Release",
                        subtitle = "Оптимизированная финальная сборка",
                        selected = buildMode == "Release",
                        onClick = { buildMode = "Release"; pulse(); showToast("Режим: Release") },
                    )
                    HromiDivider()
                    HromiRadioRow(
                        title = "Debug",
                        subtitle = "С логами и символами отладки",
                        selected = buildMode == "Debug",
                        onClick = { buildMode = "Debug"; pulse(); showToast("Режим: Debug") },
                    )
                    HromiDivider()
                    HromiRadioRow(
                        title = "Profile",
                        subtitle = "Для замеров FPS и памяти",
                        selected = buildMode == "Profile",
                        onClick = { buildMode = "Profile"; pulse(); showToast("Режим: Profile") },
                    )
                }
            }

            // ——— 5. Ползунки ———
            HromiSection("Ползунки") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiSliderBlock(
                        title = "Сила растяжения кнопок",
                        value = stretchPct,
                        valueRange = 0..200,
                        onValueChange = { stretchPct = it },
                        onDragEnd = { pulse() },
                    )
                    HromiDivider()
                    HromiSliderBlock(
                        title = "Сжатие ресурсов",
                        value = compressPct,
                        valueRange = 0..100,
                        onValueChange = { compressPct = it },
                        onDragEnd = { pulse() },
                    )
                }
            }

            // ——— 6. Чипы и ввод ———
            HromiSection("Чипы и ввод") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        listOf("arm64-v8a", "armeabi-v7a", "x86_64").forEach { abi ->
                            val selected = abi in selectedChips
                            HromiChip(
                                text = abi,
                                selected = selected,
                                onClick = {
                                    if (selected) selectedChips.remove(abi) else selectedChips.add(abi)
                                    pulse()
                                    showToast("$abi: ${if (!selected) "добавлено" else "убрано"}")
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    HromiTextField(
                        label = "Имя файла",
                        value = apkName,
                        placeholder = "app-release-signed.apk",
                        onValueChange = { apkName = it },
                    )
                }
            }

            // ——— 7. Табы ———
            HromiSection("Табы") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    val tabs = listOf("Обзор", "Ключ", "Лог")
                    HromiTabs(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onSelect = {
                            selectedTab = it; pulse()
                            showToast("Вкладка: ${tabs[it]}")
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                    when (selectedTab) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HromiKeyValue("Пакет", "com.example.app")
                            HromiKeyValue("Версия", "2.4.1 (42)")
                            HromiKeyValue("Размер", "18.4 МБ")
                        }
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HromiKeyValue("Алиас", "release-key")
                            HromiKeyValue("Схема", "V2 + V3")
                            HromiKeyValue("Алгоритм", "RSA 4096")
                        }
                        else -> Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HromiColors.InputBg, RoundedCornerShape(12.dp))
                                .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            HromiText(
                                text = "[ok] zipalign выполнен\n[ok] ресурсы проверены\n[..] ожидание подписи",
                                color = Color(0xFFBCBEC4),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
            }

            // ——— 8. Прогресс-бар ———
            HromiSection("Прогресс-бар") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiText("Подписание APK", color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            HromiValuePill(progressPct, suffix = "%")
                        }
                        HromiProgressBar(progress = progressPct / 100f)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HromiActionButton(
                                text = "Запустить",
                                primary = true,
                                onClick = {
                                    progressRunning = true; pulse()
                                    showToast("Подписание запущено…")
                                },
                            )
                            HromiActionButton(
                                text = "Сбросить",
                                primary = false,
                                onClick = {
                                    progressRunning = false; progressPct = 0; pulse()
                                    showToast("Прогресс сброшен")
                                },
                            )
                        }
                    }
                    HromiDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiText("Проверка хеша", color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            HromiText("Неопределённый", color = HromiColors.InkMuted, fontSize = 12.sp)
                        }
                        HromiIndeterminateProgressBar()
                    }
                }
            }

            // ——— 9. Загрузка ———
            HromiSection("Загрузка") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HromiLoaderCard(
                            label = "Загрузка",
                            modifier = Modifier.weight(1f).height(94.dp),
                        ) {
                            HromiGooeyLoader()
                        }
                        HromiLoaderCard(
                            label = "Точки",
                            modifier = Modifier.weight(1f).height(94.dp),
                        ) {
                            HromiOverlapDots()
                        }
                    }
                    HromiSkeletonCard()
                    HromiLoadingButton(
                        text = "Проверить загрузку",
                        loadingText = "Загрузка…",
                        loading = simLoading,
                        onClick = {
                            if (simLoading) return@HromiLoadingButton
                            simLoading = true; pulse()
                            showToast("Выполняется запрос…")
                            scope.launch {
                                delay(2200)
                                simLoading = false
                                pulse(strong = true)
                                showToast("Готово!")
                            }
                        },
                    )
                }
            }

            // ——— 10. Top App Bar ———
            HromiSection("Top App Bar") {
                HromiTopAppBar(
                    title = "Hromi Studio",
                    subtitle = "v2.4 · Проект открыт",
                    notificationCount = notifCtrl.history.size,
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                    onBackClick = { pulse(); showToast("Назад") },
                    onBellClick = { pulse(); showToast("Уведомлений: ${notifCtrl.history.size}") },
                    onMoreClick = { pulse(); showToast("Меню открыто") },
                )
            }

            // ——— 11. Cards ———
            HromiSection("Cards") {
                HromiCard(
                    title = "Обычная карточка",
                    description = "Базовая поверхность для настроек, файлов и параметров сборки.",
                    footerLeft = "APK · 18.4 МБ",
                    footerRight = "Готово",
                    variant = HromiCardVariant.Elevated,
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                )
                HromiCard(
                    title = "Акцентная карточка",
                    description = "Выделяет главное действие или важный статус на тёмном фоне.",
                    footerLeft = "Ключ V2 + V3",
                    footerRight = "Активен",
                    variant = HromiCardVariant.Accent,
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                )
                HromiCard(
                    title = "Контурная карточка",
                    description = "Лёгкий вариант без тени — для заметок и второстепенных блоков.",
                    variant = HromiCardVariant.Outlined,
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                )
            }

            // ——— 12. Icon Buttons & Badge ———
            HromiSection("Icon Buttons и Badge") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HromiIconButton(onClick = { pulse(); showToast("Скачивание начато") }) {
                            HromiIcons.download(this, it)
                        }
                        HromiIconButton(square = true, onClick = { pulse(); showToast("Ссылка скопирована") }) {
                            HromiIcons.moreVert(this, it)
                        }
                        HromiIconButton(
                            variant = HromiIconVariant.Light,
                            selected = starSelected,
                            onClick = {
                                starSelected = !starSelected; pulse()
                                showToast(if (starSelected) "Добавлено в избранное" else "Убрано из избранного")
                            },
                        ) { HromiIcons.star(this, it) }
                        HromiIconButton(
                            badgeCount = 12,
                            onClick = { pulse(); showToast("Непрочитанных: 12") },
                        ) { HromiIcons.bell(this, it) }
                        HromiIconButton(
                            badgeDot = true,
                            onClick = { pulse(); showToast("Есть новое обновление") },
                        ) { HromiIcons.info(this, it) }
                    }
                }
            }

            // ——— 13. Segmented Buttons ———
            HromiSection("Segmented Buttons") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    val segLabels = listOf("День", "Неделя", "Месяц")
                    val segCounts = listOf("14 сборок", "86 сборок", "312 сборок")
                    HromiSegmentedButtons(
                        options = segLabels,
                        selectedIndex = segIndex,
                        onSelect = { segIndex = it; pulse() },
                    )
                    HromiKeyValue("Выбрано", "${segLabels[segIndex]} · ${segCounts[segIndex]}")
                }
            }

            // ——— 14. Snackbar & Tooltip ———
            HromiSection("Snackbar и Tooltip") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HromiActionButton(
                            text = "Показать Snackbar",
                            primary = true,
                            onClick = {
                                snackVisible = true; pulse()
                                scope.launch {
                                    delay(3600)
                                    snackVisible = false
                                }
                            },
                        )
                        HromiTooltipBox(
                            tip = "Удерживай кнопку, чтобы потянуть",
                            expanded = tipOpen,
                        ) {
                            HromiActionButton(
                                text = "Подсказка",
                                primary = false,
                                onClick = { tipOpen = !tipOpen; pulse() },
                            )
                        }
                    }
                }
            }

            // ——— 15. Date Picker ———
            HromiSection("Date Picker") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiDatePicker(
                        year = calYear,
                        month = calMonth,
                        selectedDay = calDay,
                        onMonthChange = { y, m -> calYear = y; calMonth = m; pulse() },
                        onDaySelect = { d -> calDay = d; pulse(); showToast("Дата выбрана: $d") },
                    )
                }
            }

            // ——— 16. Time Picker ———
            HromiSection("Time Picker") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiTimePicker(
                        hour = tpHour,
                        minute = tpMin,
                        onHourChange = { tpHour = it; pulse() },
                        onMinuteChange = { tpMin = it; pulse() },
                    )
                }
            }

            // ——— 17. Search Bar & List Items ———
            HromiSection("Search Bar и List Items") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    HromiSearchBar(
                        query = searchQuery,
                        placeholder = "Поиск файлов и ключей…",
                        onQueryChange = { searchQuery = it },
                    )
                    val allItems = listOf(
                        Triple("app-release-signed.apk", "Релиз · V2 + V3", "18.4 МБ"),
                        Triple("release-key.jks", "RSA 4096 · до 2036", "4.2 КБ"),
                        Triple("build-report.txt", "Проверено 0 ошибок", "12 КБ"),
                    )
                    val filtered = allItems.filter {
                        searchQuery.isBlank() ||
                            it.first.contains(searchQuery, ignoreCase = true) ||
                            it.second.contains(searchQuery, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        HromiText(
                            "Ничего не найдено",
                            color = HromiColors.InkMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        )
                    } else {
                        filtered.forEachIndexed { idx, item ->
                            if (idx > 0) HromiDivider()
                            HromiListItem(
                                title = item.first,
                                subtitle = item.second,
                                trailing = item.third,
                                onClick = { pulse(); showToast("Открыт: ${item.first}") },
                            )
                        }
                    }
                }
            }

            // ——— 18. Divider ———
            HromiSection("Divider") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HromiDivider()
                        HromiDashedDivider()
                        HromiLabeledDivider("или")
                    }
                }
            }

            // ——— 19. Expansion Panel ———
            HromiSection("Expansion Panel") {
                HromiExpansionPanel(
                    title = "Что такое Hromi?",
                    body = "Минималистичная тёмная дизайн-система с жёсткими тенями, пружинной физикой и поддержкой мультитача.",
                    expanded = exp1,
                    onToggle = { exp1 = !exp1; pulse() },
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                )
                HromiExpansionPanel(
                    title = "Можно ли перенести в Android Studio?",
                    body = "Да, весь набор компонентов написан на чистом Compose Multiplatform (Android, Desktop, iOS и Wasm).",
                    expanded = exp2,
                    onToggle = { exp2 = !exp2; pulse() },
                    modifier = Modifier.hromiScrollSink(viewportHeightPx, scrollState),
                )
            }

            // ——— 20. Уведомления ———
            HromiSection("Уведомления") {
                HromiPanel(Modifier.hromiScrollSink(viewportHeightPx, scrollState)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HromiActionButton("Инфо", false) { notifCtrl.push(HromiNotifType.Info); pulse() }
                        HromiActionButton("Готово", true) { notifCtrl.push(HromiNotifType.Success); pulse() }
                        HromiActionButton("Внимание", false) { notifCtrl.push(HromiNotifType.Warning); pulse() }
                        HromiActionButton("Ошибка", false) { notifCtrl.push(HromiNotifType.Error); pulse() }
                    }
                    HromiDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HromiText("История", color = HromiColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            HromiValuePill(notifCtrl.history.size, suffix = "")
                        }
                        HromiActionButton("Очистить", false) {
                            notifCtrl.clearAll(); pulse(); showToast("История очищена")
                        }
                    }
                    if (notifCtrl.history.isEmpty()) {
                        HromiText("Пока пусто — нажми кнопку выше", color = HromiColors.InkMuted, fontSize = 13.sp)
                    } else {
                        notifCtrl.history.take(6).forEach { entry ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HromiColors.SurfaceDark, RoundedCornerShape(12.dp))
                                    .border(1.dp, HromiColors.Outline, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            when (entry.type) {
                                                HromiNotifType.Success -> HromiColors.SurfaceWhite
                                                HromiNotifType.Error -> Color(0xFFFDA4AF)
                                                else -> HromiColors.SurfaceLight
                                            },
                                            CircleShape,
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    HromiText(entry.title, color = HromiColors.InkLight, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    HromiText(entry.message, color = HromiColors.InkMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(84.dp))
        }

        // ——— Верхний стек уведомлений ———
        HromiNotificationStack(
            controller = notifCtrl,
            onActionClick = { showToast("${it.actionLabel}: ${it.title}") },
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // ——— Snackbar ———
        HromiSnackbar(
            visible = snackVisible,
            message = "Файл удалён",
            actionLabel = "Отменить",
            onAction = {
                snackVisible = false; pulse(true)
                showToast("Действие отменено")
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 84.dp, bottom = 22.dp),
        )

        // ——— Плавающая кнопка FAB ———
        HromiFab(
            rotated = fabRotated,
            onClick = {
                fabRotated = !fabRotated; pulse(true)
                showToast(if (fabRotated) "Меню создания открыто" else "Меню закрыто")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 20.dp),
        )

        // ——— Тост ———
        AnimatedVisibility(
            visible = toastText != null,
            enter = fadeIn(tween(180)) + slideInVertically(
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            ) { it },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(160)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp, start = 16.dp, end = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 4.dp)
                    .background(HromiColors.SurfaceWhite, CircleShape)
                    .border(1.dp, HromiColors.Outline, CircleShape)
                    .padding(horizontal = 18.dp, vertical = 9.dp),
            ) {
                HromiText(
                    text = toastText.orEmpty(),
                    color = HromiColors.InkDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
