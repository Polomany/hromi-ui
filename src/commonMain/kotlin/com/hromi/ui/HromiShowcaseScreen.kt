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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
    val listState = rememberLazyListState()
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

    // ——— Состояние верхних табов и новых компонентов ———
    val topTabFilters = listOf("all", "input", "nav", "data", "feedback", "new")
    val topTabItems = listOf(
        "Все" to 28,
        "Ввод" to 8,
        "Навигация" to 5,
        "Данные" to 8,
        "Фидбек" to 7,
        "Новые" to 8,
    )
    var selectedTopTab by remember { mutableIntStateOf(0) }
    val activeFilter = topTabFilters[selectedTopTab]
    fun showSec(cat: String, isNew: Boolean = false): Boolean =
        activeFilter == "all" || (if (activeFilter == "new") isNew else activeFilter == cat)

    var showDialog by remember { mutableStateOf(false) }
    var dialogDeleteMode by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var sheetOption by remember { mutableStateOf("Android Release APK") }
    var dropdownVal by remember { mutableStateOf("GitHub Packages") }
    var skelLoaded by remember { mutableStateOf(false) }
    var stepperVal by remember { mutableIntStateOf(4) }
    var starRating by remember { mutableIntStateOf(4) }
    var currentPage by remember { mutableIntStateOf(1) }
    var crumbIdx by remember { mutableIntStateOf(3) }
    var wizardStep by remember { mutableIntStateOf(1) }
    var extFabExpanded by remember { mutableStateOf(true) }
    var modalStatus by remember { mutableStateOf("Нажми кнопку, чтобы открыть окно или шторку") }

    var isDark by remember { mutableStateOf(true) }

    HromiTheme(darkTheme = isDark) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HromiColors.PageBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Закреплённые верхние табы-фильтры
            HromiTopFilterTabs(
                tabs = topTabItems,
                selectedIndex = selectedTopTab,
                onSelect = { idx ->
                    selectedTopTab = idx
                    scope.launch { listState.scrollToItem(0) }
                },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            item(key = "sec_0") { // Шапка
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .hromiHardShadow(shapeRadius = 999.dp, shadowHeight = 2.dp)
                            .background(HromiColors.SurfaceDark, CircleShape)
                            .border(1.dp, HromiColors.Outline, CircleShape)
                            .clickable { isDark = !isDark }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        HromiText(
                            text = if (isDark) "Dark" else "Light",
                            color = HromiColors.InkLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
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
            }

            }
            if (showSec("input")) item(key = "sec_1") { // 1. Кнопки
            HromiSection("Кнопки") {
                val stretchScale = stretchPct / 100f
                HromiButtonRow(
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

            }
            if (showSec("input")) item(key = "sec_2") { // 2. Переключатели
            HromiSection("Переключатели") {
                HromiPanel() {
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

            }
            if (showSec("input")) item(key = "sec_3") { // 3. Чекбоксы
            HromiSection("Чекбоксы") {
                HromiPanel() {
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

            }
            if (showSec("input")) item(key = "sec_4") { // 4. Радио-кнопки
            HromiSection("Радио-кнопки") {
                HromiPanel() {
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

            }
            if (showSec("input")) item(key = "sec_5") { // 5. Ползунки
            HromiSection("Ползунки") {
                HromiPanel() {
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

            }
            if (showSec("input")) item(key = "sec_6") { // 6. Чипы и ввод
            HromiSection("Чипы и ввод") {
                HromiPanel() {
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

            }
            if (showSec("nav")) item(key = "sec_7") { // 7. Табы
            HromiSection("Табы") {
                HromiPanel() {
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

            }
            if (showSec("feedback")) item(key = "sec_8") { // 8. Прогресс-бар
            HromiSection("Прогресс-бар") {
                HromiPanel() {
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

            }
            if (showSec("feedback")) item(key = "sec_9") { // 9. Загрузка
            HromiSection("Загрузка") {
                HromiPanel() {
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

            }
            if (showSec("nav")) item(key = "sec_10") { // 10. Top App Bar
            HromiSection("Top App Bar") {
                HromiTopAppBar(
                    title = "Hromi Studio",
                    subtitle = "v2.4 · Проект открыт",
                    notificationCount = notifCtrl.history.size,
                    onBackClick = { pulse(); showToast("Назад") },
                    onBellClick = { pulse(); showToast("Уведомлений: ${notifCtrl.history.size}") },
                    onMoreClick = { pulse(); showToast("Меню открыто") },
                )
            }

            }
            if (showSec("data")) item(key = "sec_11") { // 11. Cards
            HromiSection("Cards") {
                HromiCard(
                    title = "Обычная карточка",
                    description = "Базовая поверхность для настроек, файлов и параметров сборки.",
                    footerLeft = "APK · 18.4 МБ",
                    footerRight = "Готово",
                    variant = HromiCardVariant.Elevated,
                )
                HromiCard(
                    title = "Акцентная карточка",
                    description = "Выделяет главное действие или важный статус на тёмном фоне.",
                    footerLeft = "Ключ V2 + V3",
                    footerRight = "Активен",
                    variant = HromiCardVariant.Accent,
                )
                HromiCard(
                    title = "Контурная карточка",
                    description = "Лёгкий вариант без тени — для заметок и второстепенных блоков.",
                    variant = HromiCardVariant.Outlined,
                )
            }

            }
            if (showSec("feedback")) item(key = "sec_12") { // 12. Icon Buttons & Badge
            HromiSection("Icon Buttons и Badge") {
                HromiPanel() {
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

            }
            if (showSec("nav")) item(key = "sec_13") { // 13. Segmented Buttons
            HromiSection("Segmented Buttons") {
                HromiPanel() {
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

            }
            if (showSec("feedback")) item(key = "sec_14") { // 14. Snackbar & Tooltip
            HromiSection("Snackbar и Tooltip") {
                HromiPanel() {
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

            }
            if (showSec("data")) item(key = "sec_15") { // 15. Date Picker
            HromiSection("Date Picker") {
                HromiPanel() {
                    HromiDatePicker(
                        year = calYear,
                        month = calMonth,
                        selectedDay = calDay,
                        onMonthChange = { y, m -> calYear = y; calMonth = m; pulse() },
                        onDaySelect = { d -> calDay = d; pulse(); showToast("Дата выбрана: $d") },
                    )
                }
            }

            }
            if (showSec("data")) item(key = "sec_16") { // 16. Time Picker
            HromiSection("Time Picker") {
                HromiPanel() {
                    HromiTimePicker(
                        hour = tpHour,
                        minute = tpMin,
                        onHourChange = { tpHour = it; pulse() },
                        onMinuteChange = { tpMin = it; pulse() },
                    )
                }
            }

            }
            if (showSec("data")) item(key = "sec_17") { // 17. Search Bar & List Items
            HromiSection("Search Bar и List Items") {
                HromiPanel() {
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

            }
            if (showSec("data")) item(key = "sec_18") { // 18. Divider
            HromiSection("Divider") {
                HromiPanel() {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HromiDivider()
                        HromiDashedDivider()
                        HromiLabeledDivider("или")
                    }
                }
            }

            }
            if (showSec("data")) item(key = "sec_19") { // 19. Expansion Panel
            HromiSection("Expansion Panel") {
                HromiExpansionPanel(
                    title = "Что такое Hromi?",
                    body = "Минималистичная тёмная дизайн-система с жёсткими тенями, пружинной физикой и поддержкой мультитача.",
                    expanded = exp1,
                    onToggle = { exp1 = !exp1; pulse() },
                )
                HromiExpansionPanel(
                    title = "Можно ли перенести в Android Studio?",
                    body = "Да, весь набор компонентов написан на чистом Compose Multiplatform (Android, Desktop, iOS и Wasm).",
                    expanded = exp2,
                    onToggle = { exp2 = !exp2; pulse() },
                )
            }

            }
            if (showSec("feedback")) item(key = "sec_20") { // 20. Уведомления
            HromiSection("Уведомления") {
                HromiPanel() {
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

            }
            if (showSec("feedback", isNew = true)) item(key = "sec_21") { // 21. Диалоги и Bottom Sheet
                HromiNewSection("Диалоги и Bottom Sheet") {
                    HromiPanel {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HromiActionButton("Alert Dialog", true) {
                                dialogDeleteMode = false
                                showDialog = true
                                pulse()
                            }
                            HromiActionButton("Bottom Sheet", false) {
                                showSheet = true
                                pulse()
                            }
                            HromiActionButton("Удалить файл", false) {
                                dialogDeleteMode = true
                                showDialog = true
                                pulse()
                            }
                        }
                        HromiText(modalStatus, color = HromiColors.InkMuted, fontSize = 12.sp)
                    }
                }
            }
            if (showSec("input", isNew = true)) item(key = "sec_22") { // 22. Dropdown и Меню
                HromiNewSection("Dropdown и Меню") {
                    HromiPanel {
                        HromiDropdown(
                            labelPrefix = "Репозиторий",
                            options = listOf("GitHub Packages", "Maven Central", "Local .m2 Cache", "Offline Bundle"),
                            selectedOption = dropdownVal,
                            onSelect = {
                                dropdownVal = it
                                showToast("Источник: $it")
                                pulse()
                            },
                        )
                    }
                }
            }
            if (showSec("nav", isNew = true)) item(key = "sec_23") { // 23. Bottom Nav и Drawer
                HromiNewSection("Bottom Nav и Drawer") {
                    HromiPanel {
                        HromiNavPreview(onToast = { showToast(it); pulse() })
                    }
                }
            }
            if (showSec("data", isNew = true)) item(key = "sec_24") { // 24. Аватары и Skeleton
                HromiNewSection("Аватары и Skeleton") {
                    HromiPanel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HromiAvatar("H", HromiColors.SurfaceMid, HromiColors.InkLight, size = 30.dp)
                                HromiAvatar("HR", HromiColors.SurfaceLight, HromiColors.InkDark, size = 40.dp, online = true)
                                HromiAvatar("PM", HromiColors.SurfaceWhite, HromiColors.InkDark, size = 46.dp, roundedSquare = true, online = false)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HromiAvatar("A", HromiColors.SurfaceDark, HromiColors.InkLight, size = 30.dp)
                                HromiAvatar("B", HromiColors.SurfaceMid, HromiColors.InkLight, size = 30.dp, modifier = Modifier.offset(x = (-8).dp))
                                HromiAvatar("+3", HromiColors.SurfaceWhite, HromiColors.InkDark, size = 30.dp, modifier = Modifier.offset(x = (-16).dp))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiText("Skeleton-загрузка", color = HromiColors.InkMuted, fontSize = 12.sp)
                            HromiActionButton(
                                text = if (skelLoaded) "Показать Skeleton" else "Показать контент",
                                primary = false,
                            ) {
                                skelLoaded = !skelLoaded
                                pulse()
                            }
                        }
                        HromiSkeletonCard(loaded = skelLoaded)
                    }
                }
            }
            if (showSec("input", isNew = true)) item(key = "sec_25") { // 25. Степпер, Рейтинг и Пагинация
                HromiNewSection("Степпер, Рейтинг и Пагинация") {
                    HromiPanel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiStepper(value = stepperVal, onValueChange = { stepperVal = it; pulse() })
                            HromiStarRating(rating = starRating, onRatingChange = {
                                starRating = it
                                showToast("Оценка: $it из 5")
                                pulse()
                            })
                        }
                        HromiDivider()
                        HromiPagination(
                            currentPage = currentPage,
                            totalPages = 8,
                            onPageChange = { currentPage = it; pulse() },
                        )
                    }
                }
            }
            if (showSec("nav", isNew = true)) item(key = "sec_26") { // 26. Breadcrumbs и Шаги
                val crumbs = listOf("Главная", "Hromi", "UI Kit", "Релиз")
                val steps = listOf("Код", "Подпись", "Релиз")
                val stepDescs = listOf(
                    "Шаг 1: Компиляция Kotlin Multiplatform",
                    "Шаг 2: Подпись APK и артефактов",
                    "Шаг 3: Публикация в Maven Central",
                )
                HromiNewSection("Breadcrumbs и Шаги") {
                    HromiPanel {
                        HromiBreadcrumbs(
                            items = crumbs,
                            activeIndex = crumbIdx,
                            onSelect = { crumbIdx = it; showToast("Переход: ${crumbs[it]}"); pulse() },
                        )
                        HromiStepWizard(
                            steps = steps,
                            currentStep = wizardStep,
                            onStepClick = { wizardStep = it; pulse() },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiText(
                                stepDescs[wizardStep],
                                color = HromiColors.InkMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HromiActionButton("Назад", false) {
                                    if (wizardStep > 0) wizardStep--
                                    pulse()
                                }
                                HromiActionButton("Далее", true) {
                                    if (wizardStep < 2) wizardStep++
                                    pulse()
                                }
                            }
                        }
                    }
                }
            }
            if (showSec("feedback", isNew = true)) item(key = "sec_27") { // 27. Empty State и Extended FAB
                HromiNewSection("Empty State и Extended FAB") {
                    HromiPanel {
                        HromiEmptyState(
                            title = "Пока нет релизов",
                            subtitle = "Создай тег v1.0.6, чтобы опубликовать сборку в Maven Central",
                            ctaLabel = "Создать тег v1.0.6",
                            onCtaClick = { showToast("Тег v1.0.6 создан (демо)"); pulse() },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiExtendedFab(
                                text = "Новая сборка",
                                expanded = extFabExpanded,
                                onClick = { showToast("Запущена новая сборка"); pulse() },
                            )
                            HromiActionButton(
                                text = if (extFabExpanded) "Свернуть FAB" else "Развернуть FAB",
                                primary = false,
                            ) {
                                extFabExpanded = !extFabExpanded
                                pulse()
                            }
                        }
                    }
                }
            }
            if (showSec("nav", isNew = true)) item(key = "sec_29") { // 29. Навигация и каркас (M3)
                var barIdx by remember { mutableIntStateOf(0) }
                var drawerOpen by remember { mutableStateOf(false) }
                val navItems = remember {
                    listOf(
                        HromiNavItem("Главная", icon = HromiIcons::star),
                        HromiNavItem("Поиск", icon = HromiIcons::search),
                        HromiNavItem("Уведомл.", badgeCount = 3, icon = HromiIcons::bell),
                    )
                }
                HromiSection("Навигация и каркас (M3)") {
                    HromiPanel {
                        HromiNavigationDrawer(
                            isOpen = drawerOpen,
                            onDismiss = { drawerOpen = false },
                            drawerWidth = 210.dp,
                            modifier = Modifier.height(170.dp).clip(RoundedCornerShape(14.dp)),
                            drawerContent = {
                                HromiText("Меню", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                HromiDrawerItem("Главная", selected = barIdx == 0, onClick = { barIdx = 0; drawerOpen = false }, icon = HromiIcons::star)
                                HromiDrawerItem("Поиск", selected = barIdx == 1, onClick = { barIdx = 1; drawerOpen = false }, icon = HromiIcons::search)
                                HromiDrawerItem("События", selected = barIdx == 2, onClick = { barIdx = 2; drawerOpen = false }, badge = "3", icon = HromiIcons::bell)
                            },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(HromiColors.SurfaceDark),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    HromiText("Экран: ${navItems[barIdx].label}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    HromiActionButton(text = "Drawer", primary = false, onClick = { drawerOpen = true })
                                }
                                HromiNavigationBar(
                                    items = navItems,
                                    selectedIndex = barIdx,
                                    onSelect = { barIdx = it },
                                )
                            }
                        }
                    }
                }
            }
            if (showSec("input", isNew = true)) item(key = "sec_30") { // 30. Формы и ввод (M3)
                var range by remember { mutableStateOf(20f..75f) }
                var email by remember { mutableStateOf("") }
                var pass by remember { mutableStateOf("hromi123") }
                var triState by remember { mutableStateOf(HromiToggleState.Indeterminate) }
                var selectVal by remember { mutableStateOf("Maven Central") }
                HromiSection("Формы и ввод (M3)") {
                    HromiPanel {
                        HromiRangeSlider(
                            values = range,
                            onValueChange = { range = it },
                            label = "Диапазон",
                            unit = "%",
                        )
                        HromiDivider()
                        HromiOutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email",
                            placeholder = "user@example.com",
                            supportingText = if (email.isNotEmpty() && !email.contains("@")) "Нужен символ @" else "Для уведомлений",
                            isError = email.isNotEmpty() && !email.contains("@"),
                            maxLength = 32,
                            clearable = true,
                        )
                        HromiOutlinedTextField(
                            value = pass,
                            onValueChange = { pass = it },
                            label = "Пароль",
                            isPassword = true,
                        )
                        HromiDivider()
                        HromiTriStateCheckboxRow(
                            label = "Выбрать все компоненты",
                            subtitle = "Текущее: ${triState.name}",
                            state = triState,
                            onClick = {
                                triState = when (triState) {
                                    HromiToggleState.Off -> HromiToggleState.Indeterminate
                                    HromiToggleState.Indeterminate -> HromiToggleState.On
                                    HromiToggleState.On -> HromiToggleState.Off
                                }
                            },
                        )
                        HromiDivider()
                        HromiSelectMenu(
                            label = "Репозиторий (Popup)",
                            selected = selectVal,
                            options = listOf("Maven Central", "GitHub Packages", "Локальный AAR/JAR"),
                            onSelect = { selectVal = it },
                        )
                    }
                }
            }
            if (showSec("feedback", isNew = true)) item(key = "sec_31") { // 31. Жесты и контейнеры (M3)
                var swipeStatus by remember { mutableStateOf("Свайпни карточку влево или вправо") }
                var sideOpen by remember { mutableStateOf(false) }
                val cards = remember { listOf("Hromi UI 1.2.3", "Dark & Light", "Zero Material 3", "Android + Desktop") }
                HromiSection("Жесты и контейнеры (M3)") {
                    HromiPanel {
                        HromiSwipeToDismissBox(
                            onDismiss = { dir ->
                                swipeStatus = if (dir == HromiDismissDirection.StartToEnd) "Архивировано" else "Удалено"
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HromiColors.SurfaceDark)
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HromiText(swipeStatus, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                HromiText("↔", color = HromiColors.InkMuted, fontSize = 16.sp)
                            }
                        }
                        HromiDivider()
                        HromiCarousel(items = cards, itemWidth = 170.dp) { idx, title ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .hromiHardShadow(shapeRadius = 14.dp, shadowHeight = 3.dp)
                                    .background(HromiColors.SurfaceDark, HromiShapes.medium)
                                    .border(1.dp, HromiColors.Outline, HromiShapes.medium)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                HromiStyledText("КАРТОЧКА #${idx + 1}", style = HromiTypography.labelSmall, color = HromiColors.InkMuted)
                                HromiStyledText(title, style = HromiTypography.titleMedium)
                            }
                        }
                        HromiDivider()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(HromiShapes.medium)
                                .background(HromiColors.SurfaceDark),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HromiText("Боковая панель справа", fontSize = 13.sp)
                                HromiActionButton(text = "SideSheet", primary = false, onClick = { sideOpen = true })
                            }
                            HromiSideSheet(
                                isOpen = sideOpen,
                                title = "Инспектор",
                                onDismiss = { sideOpen = false },
                                sheetWidth = 210.dp,
                            ) {
                                HromiKeyValue("Платформа", "KMP")
                                HromiKeyValue("Версия", "1.2.3")
                                HromiActionButton(text = "Закрыть", primary = false, onClick = { sideOpen = false })
                            }
                        }
                    }
                }
            }
            if (showSec("feedback", isNew = true)) item(key = "sec_32") { // 32. Фидбек, прогресс и токены (M3)
                var prog by remember { mutableIntStateOf(68) }
                var tipOpen by remember { mutableStateOf(false) }
                val sbState = rememberHromiSnackbarHostState()
                HromiSection("Фидбек, прогресс и токены (M3)") {
                    HromiPanel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HromiCircularProgressIndicator(progress = prog / 100f)
                            HromiIndeterminateCircularProgress()
                            HromiRichTooltip(
                                expanded = tipOpen,
                                title = "HromiRichTooltip",
                                text = "Подсказка поверх контента через Popup",
                                actionLabel = "Понятно",
                                onDismiss = { tipOpen = false },
                            ) {
                                HromiActionButton(text = "Tooltip", primary = false, onClick = { tipOpen = !tipOpen })
                            }
                        }
                        HromiSlider(value = prog, valueRange = 0..100, onValueChange = { prog = it })
                        HromiDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HromiActionButton(
                                text = "Показать Snackbar",
                                primary = true,
                                onClick = {
                                    sbState.show(
                                        message = "Запись архивирована",
                                        actionLabel = "Отменить",
                                        onAction = { prog = 68 },
                                    )
                                },
                            )
                        }
                        HromiSnackbarHost(hostState = sbState)
                        HromiDivider()
                        HromiStyledText("Display / Headline / Mono", style = HromiTypography.titleLarge)
                        HromiStyledText("HromiTypography + HromiShapes + a11y semantics", style = HromiTypography.monoCode, color = HromiColors.InkMuted)
                    }
                }
            }
            if (showSec("data", isNew = true)) item(key = "sec_28") { // 28. Палитра и Токены
                HromiNewSection("Палитра и Токены") {
                    HromiPanel {
                        HromiColorTokens(onTokenClick = { showToast(it); pulse() })
                    }
                }
            }
            item(key = "footer") {
            Spacer(Modifier.height(84.dp))
            }
        }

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
    
        // ——— Alert Dialog ———
        HromiAlertDialog(
            visible = showDialog,
            title = if (dialogDeleteMode) "Удалить старый APK?" else "Опубликовать v1.0.6?",
            description = if (dialogDeleteMode) {
                "Файл будет удалён из кеша HromiTestApp. Это действие нельзя отменить."
            } else {
                "Релиз будет подписан GPG-ключом и отправлен в Maven Central. Продолжить?"
            },
            confirmLabel = if (dialogDeleteMode) "Удалить" else "Подтвердить",
            onConfirm = {
                showDialog = false
                val msg = if (dialogDeleteMode) "Файл удалён" else "Релиз v1.0.6 подтверждён"
                modalStatus = "Диалог: $msg"
                showToast(msg)
                pulse(true)
            },
            onDismiss = {
                showDialog = false
                modalStatus = "Диалог: нажата «Отмена»"
            },
        )

        // ——— Bottom Sheet ———
        HromiBottomSheet(
            visible = showSheet,
            title = "Цель сборки",
            options = listOf("Android Release APK", "Android Library (.aar)", "Desktop JVM (.jar)"),
            selectedOption = sheetOption,
            onSelect = { sheetOption = it },
            onApply = {
                showSheet = false
                modalStatus = "Bottom Sheet: выбрано «$sheetOption»"
                showToast("Выбрано: $sheetOption")
                pulse(true)
            },
            onDismiss = { showSheet = false },
        )
}
    }
}
