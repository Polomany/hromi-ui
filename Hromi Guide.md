[Русский](#ru) · [English](#en)

---

&lt;a id=&quot;ru&quot;&gt;&lt;/a&gt;

# Hromi UI — Полный гайд по библиотеке

**Hromi UI** (`io.github.polomany:hromi-ui`) — минималистичный монохромный тактильный UI-кит для **Compose Multiplatform** (Android и Desktop JVM), вдохновлённый тёмным Android Studio / IntelliJ New UI (`#191A1C`).

- **Зачем:** даёт готовую цельную дизайн-систему с жёсткими чёрными тенями, пружинной физикой нажатий и тёмной/светлой темой — **без `material3` и без `android.*`** в `commonMain`.
- **Зависимости:** только `compose.runtime`, `compose.foundation`, `compose.ui`.
- **Платформы:** Android (`minSdk 24`, `compileSdk 35`) и Desktop JVM (`JVM 17`).
- **Лицензия:** MIT · **Репозиторий:** https://github.com/Polomany/hromi-ui · **Сайт:** https://polomany.github.io/hromi-ui/

---

## 1. Подключение

### Maven Central (стабильные релизы, без токенов)
```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

### GitHub Packages (свежие `dev-*` сборки, включая `1.2.3`)
```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/Polomany/hromi-ui")
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("io.github.polomany:hromi-ui:1.2.3")
}
```

### Локальные `.aar` / `.jar` (из GitHub Releases)
```kotlin
dependencies {
    implementation(files("libs/hromi-ui-release.aar")) // Android
    // implementation(files("libs/hromi-ui-desktop-1.2.3.jar")) // Desktop JVM
}
```

Импорт в Kotlin-файлах:
```kotlin
import com.hromi.ui.*
```

---

## 2. Готовая витрина `HromiShowcaseScreen()`

Чтобы сразу увидеть все 32 секции библиотеки в действии (включая переключатель `Dark / Light`):
```kotlin
setContent {
    HromiShowcaseScreen()
}
```

---

## 3. Тема, цвета, типографика и базовые блоки

### `HromiTheme` / `HromiColors` / `HromiDarkColors` / `HromiLightColors` / `LocalHromiColors` / `HromiColorScheme`
Обёртка, переключающая всю библиотеку между тёмной и светлой темой (по умолчанию тёмная):
```kotlin
var isDark by remember { mutableStateOf(true) }

HromiTheme(darkTheme = isDark) {
    // Весь твой интерфейс автоматически подстроится под HromiColors
}

// Либо со своей палитрой:
HromiTheme(colors = HromiLightColors) { /* ... */ }
```

### `HromiTypography` / `HromiStyledText` / `HromiShapes`
Единые токены шрифтов (`displayLarge`, `headlineMedium`, `titleLarge`, `titleMedium`, `bodyLarge`, `bodyMedium`, `labelLarge`, `labelSmall`, `monoCode`) и скруглений (`extraSmall`, `small`, `medium`, `large`, `extraLarge`, `full`):
```kotlin
HromiStyledText(
    text = "Заголовок",
    style = HromiTypography.titleLarge,
    color = HromiColors.InkLight,
)

Box(
    modifier = Modifier
        .background(HromiColors.Surface, HromiShapes.medium)
        .border(1.dp, HromiColors.Outline, HromiShapes.medium)
)
```

### `HromiText`
Лёгкая обёртка над `BasicText` (без Material):
```kotlin
HromiText(
    text = "Привет, Hromi!",
    color = HromiColors.InkLight,
    fontSize = 16.sp,
    fontWeight = FontWeight.Bold,
)
```

### `HromiSection` / `HromiPanel` / `HromiDivider` / `HromiKeyValue`
Базовый конструктор для экранов и настроек:
```kotlin
HromiSection("Настройки") {
    HromiPanel {
        HromiKeyValue("Версия", "1.2.3")
        HromiDivider()
        HromiKeyValue("Платформа", "Android & Desktop")
    }
}
```

### `HromiDashedDivider` / `HromiLabeledDivider`
Пунктирный разделитель и разделитель с подписью:
```kotlin
HromiDashedDivider()
HromiLabeledDivider("или")
```

### `Modifier.hromiHardShadow` и `Modifier.hromiScrollSink`
Фирменная жёсткая чёрная тень и эффект проседания элементов у краёв при прокрутке:
```kotlin
Box(
    modifier = Modifier
        .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 4.dp)
        .background(HromiColors.SurfaceDark, RoundedCornerShape(16.dp))
)

// Эффект при прокрутке (вместе с ScrollState):
val scrollState = rememberScrollState()
Box(modifier = Modifier.hromiScrollSink(viewportHeightPx = 1800f, scrollState = scrollState))
```

### `HromiColorTokens`
Интерактивная сетка всех токенов палитры с кликом-копированием:
```kotlin
HromiColorTokens(onTokenClick = { hex -> println("Скопировано: $hex") })
```

---

## 4. Каркас приложения и навигация

### `HromiScaffold`
Главный каркас экрана (автоматически измеряет `topBar` и `bottomBar` и передаёт `PaddingValues`):
```kotlin
HromiScaffold(
    topBar = { HromiTopAppBar(title = "Главная", notificationCount = 2) },
    bottomBar = { /* HromiNavigationBar(...) */ },
    floatingActionButton = { HromiFab(onClick = {}) },
    snackbarHost = { HromiSnackbarHost(hostState) },
) { padding ->
    Column(Modifier.padding(padding)) {
        HromiText("Контент экрана")
    }
}
```

### `HromiTopAppBar`
Верхняя панель с кнопкой «назад», подзаголовком и счётчиком уведомлений:
```kotlin
HromiTopAppBar(
    title = "Проекты",
    subtitle = "3 активных",
    notificationCount = 5,
    onBackClick = { /* назад */ },
)
```

### `HromiNavigationBar` / `HromiNavItem`
Нижняя панель навигации с бейджами и активной пилюлей:
```kotlin
var tab by remember { mutableIntStateOf(0) }
val items = listOf(
    HromiNavItem("Главная", icon = HromiIcons::star),
    HromiNavItem("Поиск", icon = HromiIcons::search),
    HromiNavItem("События", badgeCount = 3, icon = HromiIcons::bell),
)
HromiNavigationBar(items = items, selectedIndex = tab, onSelect = { tab = it })
```

### `HromiNavigationRail`
Вертикальная навигация для планшетов и Desktop JVM:
```kotlin
HromiNavigationRail(
    items = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    header = { HromiText("H", fontWeight = FontWeight.Bold) },
)
```

### `HromiNavigationDrawer` / `HromiDrawerItem`
Выезжающее боковое меню слева с затемнением:
```kotlin
var open by remember { mutableStateOf(false) }

HromiNavigationDrawer(
    isOpen = open,
    onDismiss = { open = false },
    drawerContent = {
        HromiDrawerItem("Главная", selected = true, onClick = { open = false }, icon = HromiIcons::star)
        HromiDrawerItem("Уведомления", selected = false, onClick = { open = false }, badge = "3")
    },
) {
    HromiActionButton("Открыть меню", primary = true, onClick = { open = true })
}
```

### `HromiTabs` / `HromiTopFilterTabs` / `HromiBreadcrumbs` / `HromiPagination` / `HromiStepWizard` / `HromiNavPreview`
```kotlin
// Обычные вкладки
HromiTabs(tabs = listOf("Все", "Код", "Файлы"), selectedIndex = 0, onSelect = {})

// Верхние фильтр-вкладки со счётчиками
HromiTopFilterTabs(
    tabs = listOf("Все" to 32, "Ввод" to 9),
    selectedIndex = 0,
    onSelect = {},
)

// Хлебные крошки
HromiBreadcrumbs(items = listOf("Home", "Projects", "Hromi"), activeIndex = 2, onSelect = {})

// Пагинация
HromiPagination(currentPage = 1, totalPages = 8, onPageChange = {})

// Пошаговый мастер (Step Wizard)
HromiStepWizard(steps = listOf("Код", "Сборка", "Релиз"), currentStep = 1, onStepClick = {})

// Демо-превью навигации (для витрины)
HromiNavPreview(onToast = { msg -> println(msg) })
```

---

## 5. Кнопки, бейджи и иконки

### `HromiButtonRow` / `HromiButtonSpec` / `HromiButtonStyle`
Фирменный ряд тактильных кнопок с пружинным нажатием (`Dark`, `Mid`, `Light`, `White`):
```kotlin
HromiButtonRow(
    items = listOf(
        HromiButtonSpec("Старт", HromiButtonStyle.Dark),
        HromiButtonSpec("Файл", HromiButtonStyle.White),
        HromiButtonSpec("Ещё", HromiButtonStyle.Light),
    ),
)
```

### `HromiActionButton`
Универсальная одиночная кнопка действия (`primary = true/false`):
```kotlin
HromiActionButton(text = "Сохранить", primary = true, onClick = { /* ... */ })
```

### `HromiLoadingButton`
Кнопка, которая сама переключается в состояние загрузки:
```kotlin
var loading by remember { mutableStateOf(false) }
HromiLoadingButton(
    text = "Собрать APK",
    loadingText = "Сборка...",
    loading = loading,
    onClick = { loading = true },
)
```

### `HromiIconButton` / `HromiIconVariant` / `HromiBadgeDot` / `HromiBadgeNumber` / `HromiIcons`
Доступные иконки в `HromiIcons`: `chevronLeft`, `chevronRight`, `chevronUp`, `chevronDown`, `plus`, `bell`, `moreVert`, `download`, `star`, `search`, `check`, `info`, `close`.
```kotlin
HromiIconButton(
    variant = HromiIconVariant.Dark,
    badgeCount = 4,
    onClick = { /* ... */ },
    icon = HromiIcons::bell,
)

HromiBadgeDot()
HromiBadgeNumber(count = 12)
```

### `HromiFab` / `HromiExtendedFab`
Плавающая кнопка действия (обычная и расширенная с текстом):
```kotlin
HromiFab(rotated = false, onClick = { /* ... */ })
HromiExtendedFab(text = "Создать", expanded = true, onClick = { /* ... */ })
```

### `HromiSegmentedButtons`
Сегментированный переключатель из нескольких вариантов:
```kotlin
var idx by remember { mutableIntStateOf(0) }
HromiSegmentedButtons(
    options = listOf("День", "Неделя", "Месяц"),
    selectedIndex = idx,
    onSelect = { idx = it },
)
```

---

## 6. Формы, ввод и выбор

### `HromiTextField` (простое) и `HromiOutlinedTextField` (расширенное)
```kotlin
var name by remember { mutableStateOf("") }
HromiTextField(
    label = "Имя",
    value = name,
    placeholder = "Введи имя",
    onValueChange = { name = it },
)

var email by remember { mutableStateOf("") }
HromiOutlinedTextField(
    value = email,
    onValueChange = { email = it },
    label = "Email",
    placeholder = "user@example.com",
    supportingText = "Для уведомлений",
    isError = email.isNotEmpty() && !email.contains("@"),
    maxLength = 40,
    clearable = true,
)

// Режим пароля:
var pass by remember { mutableStateOf("") }
HromiOutlinedTextField(value = pass, onValueChange = { pass = it }, label = "Пароль", isPassword = true)
```

### `HromiSearchBar`
Строка поиска с очисткой:
```kotlin
var query by remember { mutableStateOf("") }
HromiSearchBar(query = query, placeholder = "Поиск...", onQueryChange = { query = it })
```

### `HromiSwitch` / `HromiSwitchRow`
```kotlin
var enabled by remember { mutableStateOf(true) }
HromiSwitch(checked = enabled, onCheckedChange = { enabled = it })

HromiSwitchRow(
    title = "Виброотклик",
    subtitle = "Лёгкий щелчок при нажатии",
    checked = enabled,
    onCheckedChange = { enabled = it },
)
```

### `HromiCheckboxRow` / `HromiTriStateCheckbox` / `HromiTriStateCheckboxRow` / `HromiToggleState`
```kotlin
var checked by remember { mutableStateOf(false) }
HromiCheckboxRow(
    title = "Автосохранение",
    subtitle = "Каждые 30 секунд",
    checked = checked,
    onCheckedChange = { checked = it },
)

var state by remember { mutableStateOf(HromiToggleState.Indeterminate) }
HromiTriStateCheckboxRow(
    label = "Выбрать все",
    subtitle = "Частично выбрано",
    state = state,
    onClick = {
        state = when (state) {
            HromiToggleState.Off -> HromiToggleState.Indeterminate
            HromiToggleState.Indeterminate -> HromiToggleState.On
            HromiToggleState.On -> HromiToggleState.Off
        }
    },
)
```

### `HromiRadioRow`
```kotlin
var choice by remember { mutableIntStateOf(0) }
HromiRadioRow("Тёмная тема", "Классический #191A1C", selected = choice == 0, onClick = { choice = 0 })
HromiRadioRow("Светлая тема", "Керамический светлый", selected = choice == 1, onClick = { choice = 1 })
```

### `HromiChip`
```kotlin
var selected by remember { mutableStateOf(true) }
HromiChip(text = "Kotlin", selected = selected, onClick = { selected = !selected })
```

### `HromiDropdown` (встроенный) и `HromiSelectMenu` (всплывающий `Popup`)
```kotlin
var repo by remember { mutableStateOf("Maven Central") }
HromiSelectMenu(
    label = "Репозиторий",
    selected = repo,
    options = listOf("Maven Central", "GitHub Packages", "Локальный AAR"),
    onSelect = { repo = it },
)

HromiDropdown(
    labelPrefix = "Канал: ",
    options = listOf("Stable", "Dev"),
    selectedOption = "Stable",
    onSelect = {},
)
```

### `HromiStepper` / `HromiStarRating`
```kotlin
var count by remember { mutableIntStateOf(3) }
HromiStepper(value = count, onValueChange = { count = it }, minValue = 0, maxValue = 20)

var rating by remember { mutableIntStateOf(4) }
HromiStarRating(rating = rating, onRatingChange = { rating = it })
```

### `HromiDatePicker` / `HromiTimePicker`
```kotlin
HromiDatePicker(
    year = 2026,
    month = 12,
    selectedDay = 26,
    onMonthChange = { y, m -> /* обновить год/месяц */ },
    onDaySelect = { day -> /* выбран день */ },
)

HromiTimePicker(
    hour = 14,
    minute = 30,
    onHourChange = { /* обновить час */ },
    onMinuteChange = { /* обновить минуты */ },
)
```

---

## 7. Слайдеры, числа, прогресс и лоадеры

### `HromiSlider` / `HromiSliderBlock` / `HromiRangeSlider`
```kotlin
var volume by remember { mutableIntStateOf(65) }
HromiSlider(value = volume, valueRange = 0..100, onValueChange = { volume = it })
HromiSliderBlock(title = "Громкость", value = volume, valueRange = 0..100, onValueChange = { volume = it })

var range by remember { mutableStateOf(20f..80f) }
HromiRangeSlider(values = range, onValueChange = { range = it }, label = "Диапазон", unit = "%")
```

### `HromiRollingNumber` / `HromiValuePill`
Одометр-цифры с анимацией прокрутки:
```kotlin
HromiRollingNumber(value = 100, suffix = "%", color = HromiColors.InkLight, fontSize = 20.sp)
HromiValuePill(value = 72, suffix = "%")
```

### `HromiProgressBar` / `HromiIndeterminateProgressBar` / `HromiCircularProgressIndicator` / `HromiIndeterminateCircularProgress`
```kotlin
HromiProgressBar(progress = 0.65f)
HromiIndeterminateProgressBar()

HromiCircularProgressIndicator(progress = 0.65f, showPercent = true)
HromiIndeterminateCircularProgress()
```

### `HromiGooeyLoader` / `HromiOverlapDots` / `HromiLoaderCard` / `HromiSkeletonCard`
```kotlin
HromiLoaderCard(label = "Gooey") {
    HromiGooeyLoader()
}
HromiOverlapDots()
HromiSkeletonCard(loaded = false) // версия из HromiExtras
HromiSkeletonCard()               // компактная версия из HromiLoaders
```

---

## 8. Карточки, списки и пустые состояния

### `HromiCard` / `HromiCardVariant`
```kotlin
HromiCard(
    title = "Hromi UI",
    description = "Тёмный тактильный UI-кит без Material 3",
    variant = HromiCardVariant.Elevated,
    footerLeft = "MIT",
    footerRight = "v1.2.3",
)
```

### `HromiListItem`
```kotlin
HromiListItem(
    title = "Сборка завершена",
    subtitle = "Android Release AAR · 720 KB",
    trailing = "OK",
    onClick = { /* ... */ },
    icon = HromiIcons::download,
)
```

### `HromiExpansionPanel`
```kotlin
var expanded by remember { mutableStateOf(false) }
HromiExpansionPanel(
    title = "Подробнее",
    body = "Полное описание блока раскрывается с плавной анимацией.",
    expanded = expanded,
    onToggle = { expanded = !expanded },
)
```

### `HromiAvatar` / `HromiEmptyState`
```kotlin
HromiAvatar(
    initials = "HR",
    bg = HromiColors.SurfaceLight,
    fg = HromiColors.InkDark,
    size = 44.dp,
    online = true,
)

HromiEmptyState(
    title = "Пока пусто",
    subtitle = "Создай первую запись, чтобы начать.",
    ctaLabel = "Создать",
    onCtaClick = { /* ... */ },
)
```

---

## 9. Диалоги, шторки, уведомления и подсказки

### `HromiAlertDialog`
```kotlin
var show by remember { mutableStateOf(false) }
HromiAlertDialog(
    visible = show,
    title = "Удалить элемент?",
    description = "Это действие нельзя отменить.",
    confirmLabel = "Удалить",
    cancelLabel = "Отмена",
    onConfirm = { show = false },
    onDismiss = { show = false },
)
```

### `HromiBottomSheet`
```kotlin
var showSheet by remember { mutableStateOf(false) }
var selected by remember { mutableStateOf("Release APK") }
HromiBottomSheet(
    visible = showSheet,
    title = "Формат сборки",
    options = listOf("Release APK", "Desktop JAR", "Android AAR"),
    selectedOption = selected,
    onSelect = { selected = it },
    onApply = { showSheet = false },
    onDismiss = { showSheet = false },
)
```

### `HromiSnackbar` / `HromiSnackbarHostState` / `HromiSnackbarHost`
```kotlin
val sbState = rememberHromiSnackbarHostState()
HromiActionButton(
    text = "Архивировать",
    primary = true,
    onClick = {
        sbState.show(
            message = "Запись архивирована",
            actionLabel = "Отменить",
            onAction = { /* откат */ },
        )
    },
)
HromiSnackbarHost(hostState = sbState)

// Либо одиночный ручной HromiSnackbar:
HromiSnackbar(visible = true, message = "Готово", actionLabel = "OK", onAction = {})
```

### `HromiNotificationController` / `HromiNotificationStack` / `HromiNotifType`
Стек всплывающих уведомлений с авто-скрытием и кнопкой действия:
```kotlin
val notifController = remember { HromiNotificationController() }
// Показать уведомление:
notifController.show(
    type = HromiNotifType.Success,
    title = "Готово",
    message = "Версия 1.2.3 собрана",
)
// Отобразить стек поверх экрана:
HromiNotificationStack(
    controller = notifController,
    onActionClick = { notif -> println(notif.title) },
)
```

### `HromiTooltipBox` и `HromiRichTooltip`
```kotlin
HromiTooltipBox(tip = "Кликни для справки", expanded = true) {
    HromiIconButton(onClick = {}, icon = HromiIcons::info)
}

var tipOpen by remember { mutableStateOf(false) }
HromiRichTooltip(
    expanded = tipOpen,
    title = "Подсказка",
    text = "Всплывающее окно поверх контента через Popup.",
    actionLabel = "Понятно",
    onDismiss = { tipOpen = false },
) {
    HromiActionButton("Tooltip", primary = false, onClick = { tipOpen = !tipOpen })
}
```

---

## 10. Жесты, контейнеры и доступность (a11y)

### `HromiPullToRefreshBox`
```kotlin
var refreshing by remember { mutableStateOf(false) }
HromiPullToRefreshBox(
    isRefreshing = refreshing,
    onRefresh = { refreshing = true },
) {
    LazyColumn { /* элементы списка */ }
}
```

### `HromiSwipeToDismissBox` / `HromiDismissDirection`
```kotlin
HromiSwipeToDismissBox(
    onDismiss = { dir ->
        if (dir == HromiDismissDirection.StartToEnd) { /* архив */ } else { /* удаление */ }
    },
) {
    HromiListItem(title = "Свайпни меня", subtitle = "Влево или вправо", trailing = "↔", onClick = {})
}
```

### `HromiCarousel`
```kotlin
HromiCarousel(items = listOf("Первый", "Второй", "Третий"), itemWidth = 200.dp) { idx, title ->
    HromiCard(title = title, description = "Карточка #${idx + 1}")
}
```

### `HromiSideSheet`
```kotlin
var sideOpen by remember { mutableStateOf(false) }
HromiSideSheet(
    isOpen = sideOpen,
    title = "Инспектор",
    onDismiss = { sideOpen = false },
) {
    HromiKeyValue("Версия", "1.2.3")
    HromiActionButton("Закрыть", primary = false, onClick = { sideOpen = false })
}
```

### `Modifier.hromiSemanticsButton` / `Modifier.hromiSemanticsToggle`
```kotlin
Box(modifier = Modifier.hromiSemanticsButton("Удалить запись").clickable { /* ... */ })
Box(modifier = Modifier.hromiSemanticsToggle("Тёмная тема", checked = true).clickable { /* ... */ })
```

---

&lt;a id=&quot;en&quot;&gt;&lt;/a&gt;

# Hromi UI — Complete Function Reference

**Hromi UI** (`io.github.polomany:hromi-ui`) is a minimalist monochrome tactile UI kit for **Compose Multiplatform** (Android & Desktop JVM), inspired by the dark Android Studio / IntelliJ New UI (`#191A1C`).

- **Why:** cohesive tactile design system with hard black shadows, spring press physics, and Dark/Light themes — **zero `material3` and zero `android.*`** in `commonMain`.
- **Dependencies:** `compose.runtime`, `compose.foundation`, `compose.ui` only.
- **Targets:** Android (`minSdk 24`, `compileSdk 35`) & Desktop JVM (`JVM 17`).
- **License:** MIT · **Repo:** https://github.com/Polomany/hromi-ui · **Site:** https://polomany.github.io/hromi-ui/

---

## 1. Installation

### Maven Central (stable releases, no tokens required)
```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

### GitHub Packages (latest `dev-*` builds, including `1.2.3`)
```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/Polomany/hromi-ui")
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("io.github.polomany:hromi-ui:1.2.3")
}
```

### Direct `.aar` / `.jar` (from GitHub Releases)
```kotlin
dependencies {
    implementation(files("libs/hromi-ui-release.aar")) // Android
    // implementation(files("libs/hromi-ui-desktop-1.2.3.jar")) // Desktop JVM
}
```

Import in Kotlin:
```kotlin
import com.hromi.ui.*
```

---

## 2. Full Showcase Screen `HromiShowcaseScreen()`

Preview all 32 interactive sections (including the live `Dark / Light` toggle) with a single call:
```kotlin
setContent {
    HromiShowcaseScreen()
}
```

---

## 3. Themes, Colors, Typography & Core Building Blocks

### `HromiTheme` / `HromiColors` / `HromiDarkColors` / `HromiLightColors` / `LocalHromiColors` / `HromiColorScheme`
Wrap your app to switch all Hromi components between Dark (default) and Light themes:
```kotlin
var isDark by remember { mutableStateOf(true) }

HromiTheme(darkTheme = isDark) {
    // All Hromi components react automatically to HromiColors
}

// Or supply a custom scheme:
HromiTheme(colors = HromiLightColors) { /* ... */ }
```

### `HromiTypography` / `HromiStyledText` / `HromiShapes`
Unified typography (`displayLarge`, `headlineMedium`, `titleLarge`, `titleMedium`, `bodyLarge`, `bodyMedium`, `labelLarge`, `labelSmall`, `monoCode`) and corner radii (`extraSmall`, `small`, `medium`, `large`, `extraLarge`, `full`):
```kotlin
HromiStyledText(text = "Title", style = HromiTypography.titleLarge, color = HromiColors.InkLight)

Box(
    modifier = Modifier
        .background(HromiColors.Surface, HromiShapes.medium)
        .border(1.dp, HromiColors.Outline, HromiShapes.medium)
)
```

### `HromiText`
Lightweight wrapper around `BasicText` (no Material dependency):
```kotlin
HromiText(text = "Hello, Hromi!", color = HromiColors.InkLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
```

### `HromiSection` / `HromiPanel` / `HromiDivider` / `HromiKeyValue`
```kotlin
HromiSection("Settings") {
    HromiPanel {
        HromiKeyValue("Version", "1.2.3")
        HromiDivider()
        HromiKeyValue("Targets", "Android & Desktop")
    }
}
```

### `HromiDashedDivider` / `HromiLabeledDivider`
```kotlin
HromiDashedDivider()
HromiLabeledDivider("or")
```

### `Modifier.hromiHardShadow` & `Modifier.hromiScrollSink`
```kotlin
Box(
    modifier = Modifier
        .hromiHardShadow(shapeRadius = 16.dp, shadowHeight = 4.dp)
        .background(HromiColors.SurfaceDark, RoundedCornerShape(16.dp))
)

val scrollState = rememberScrollState()
Box(modifier = Modifier.hromiScrollSink(viewportHeightPx = 1800f, scrollState = scrollState))
```

### `HromiColorTokens`
```kotlin
HromiColorTokens(onTokenClick = { hex -> println("Copied: $hex") })
```

---

## 4. App Scaffold & Navigation

### `HromiScaffold`
Automatically measures `topBar` & `bottomBar` and passes exact `PaddingValues` to `content`:
```kotlin
HromiScaffold(
    topBar = { HromiTopAppBar(title = "Home", notificationCount = 2) },
    bottomBar = { /* HromiNavigationBar(...) */ },
    floatingActionButton = { HromiFab(onClick = {}) },
    snackbarHost = { HromiSnackbarHost(hostState) },
) { padding ->
    Column(Modifier.padding(padding)) {
        HromiText("Screen content")
    }
}
```

### `HromiTopAppBar`
```kotlin
HromiTopAppBar(title = "Projects", subtitle = "3 active", notificationCount = 5, onBackClick = {})
```

### `HromiNavigationBar` / `HromiNavItem` / `HromiNavigationRail`
```kotlin
var tab by remember { mutableIntStateOf(0) }
val items = listOf(
    HromiNavItem("Home", icon = HromiIcons::star),
    HromiNavItem("Search", icon = HromiIcons::search),
    HromiNavItem("Alerts", badgeCount = 3, icon = HromiIcons::bell),
)
HromiNavigationBar(items = items, selectedIndex = tab, onSelect = { tab = it })
HromiNavigationRail(items = items, selectedIndex = tab, onSelect = { tab = it })
```

### `HromiNavigationDrawer` / `HromiDrawerItem`
```kotlin
var open by remember { mutableStateOf(false) }
HromiNavigationDrawer(
    isOpen = open,
    onDismiss = { open = false },
    drawerContent = {
        HromiDrawerItem("Home", selected = true, onClick = { open = false }, icon = HromiIcons::star)
        HromiDrawerItem("Alerts", selected = false, onClick = { open = false }, badge = "3")
    },
) {
    HromiActionButton("Open Drawer", primary = true, onClick = { open = true })
}
```

### `HromiTabs` / `HromiTopFilterTabs` / `HromiBreadcrumbs` / `HromiPagination` / `HromiStepWizard` / `HromiNavPreview`
```kotlin
HromiTabs(tabs = listOf("All", "Code", "Files"), selectedIndex = 0, onSelect = {})
HromiTopFilterTabs(tabs = listOf("All" to 32, "Input" to 9), selectedIndex = 0, onSelect = {})
HromiBreadcrumbs(items = listOf("Home", "Projects", "Hromi"), activeIndex = 2, onSelect = {})
HromiPagination(currentPage = 1, totalPages = 8, onPageChange = {})
HromiStepWizard(steps = listOf("Code", "Build", "Release"), currentStep = 1, onStepClick = {})
HromiNavPreview(onToast = { msg -> println(msg) })
```

---

## 5. Buttons, Badges & Icons

### `HromiButtonRow` / `HromiButtonSpec` / `HromiButtonStyle`
```kotlin
HromiButtonRow(
    items = listOf(
        HromiButtonSpec("Start", HromiButtonStyle.Dark),
        HromiButtonSpec("File", HromiButtonStyle.White),
        HromiButtonSpec("More", HromiButtonStyle.Light),
    ),
)
```

### `HromiActionButton` / `HromiLoadingButton` / `HromiSegmentedButtons`
```kotlin
HromiActionButton(text = "Save", primary = true, onClick = {})
HromiLoadingButton(text = "Build APK", loadingText = "Building...", loading = false, onClick = {})
HromiSegmentedButtons(options = listOf("Day", "Week", "Month"), selectedIndex = 0, onSelect = {})
```

### `HromiIconButton` / `HromiIconVariant` / `HromiBadgeDot` / `HromiBadgeNumber` / `HromiIcons`
Available icons in `HromiIcons`: `chevronLeft`, `chevronRight`, `chevronUp`, `chevronDown`, `plus`, `bell`, `moreVert`, `download`, `star`, `search`, `check`, `info`, `close`.
```kotlin
HromiIconButton(variant = HromiIconVariant.Dark, badgeCount = 4, onClick = {}, icon = HromiIcons::bell)
HromiBadgeDot()
HromiBadgeNumber(count = 12)
```

### `HromiFab` / `HromiExtendedFab`
```kotlin
HromiFab(rotated = false, onClick = {})
HromiExtendedFab(text = "Create", expanded = true, onClick = {})
```

---

## 6. Forms, Input & Selection

### `HromiTextField` / `HromiOutlinedTextField` / `HromiSearchBar`
```kotlin
var text by remember { mutableStateOf("") }
HromiTextField(label = "Name", value = text, placeholder = "Enter name", onValueChange = { text = it })

HromiOutlinedTextField(
    value = text,
    onValueChange = { text = it },
    label = "Email",
    placeholder = "user@example.com",
    supportingText = "For notifications",
    isError = false,
    maxLength = 40,
    clearable = true,
)

HromiOutlinedTextField(value = text, onValueChange = { text = it }, label = "Password", isPassword = true)
HromiSearchBar(query = text, placeholder = "Search...", onQueryChange = { text = it })
```

### `HromiSwitch` / `HromiSwitchRow` / `HromiCheckboxRow` / `HromiTriStateCheckbox` / `HromiTriStateCheckboxRow` / `HromiRadioRow`
```kotlin
HromiSwitch(checked = true, onCheckedChange = {})
HromiSwitchRow(title = "Haptics", subtitle = "Subtle click feedback", checked = true, onCheckedChange = {})
HromiCheckboxRow(title = "Autosave", subtitle = "Every 30 seconds", checked = false, onCheckedChange = {})
HromiTriStateCheckbox(state = HromiToggleState.Indeterminate, onClick = {})
HromiTriStateCheckboxRow(label = "Select all", state = HromiToggleState.Indeterminate, onClick = {})
HromiRadioRow(title = "Dark theme", subtitle = "Classic #191A1C", selected = true, onClick = {})
```

### `HromiChip` / `HromiDropdown` / `HromiSelectMenu` / `HromiStepper` / `HromiStarRating` / `HromiDatePicker` / `HromiTimePicker`
```kotlin
HromiChip(text = "Kotlin", selected = true, onClick = {})
HromiDropdown(labelPrefix = "Channel: ", options = listOf("Stable", "Dev"), selectedOption = "Stable", onSelect = {})
HromiSelectMenu(label = "Repository", selected = "Maven Central", options = listOf("Maven Central", "GitHub Packages"), onSelect = {})
HromiStepper(value = 3, onValueChange = {}, minValue = 0, maxValue = 20)
HromiStarRating(rating = 4, onRatingChange = {})
HromiDatePicker(year = 2026, month = 12, selectedDay = 26, onMonthChange = { _, _ -> }, onDaySelect = {})
HromiTimePicker(hour = 14, minute = 30, onHourChange = {}, onMinuteChange = {})
```

---

## 7. Sliders, Numbers, Progress & Loaders

### `HromiSlider` / `HromiSliderBlock` / `HromiRangeSlider`
```kotlin
HromiSlider(value = 65, valueRange = 0..100, onValueChange = {})
HromiSliderBlock(title = "Volume", value = 65, valueRange = 0..100, onValueChange = {})
HromiRangeSlider(values = 20f..80f, onValueChange = {}, label = "Range", unit = "%")
```

### `HromiRollingNumber` / `HromiValuePill`
```kotlin
HromiRollingNumber(value = 100, suffix = "%", color = HromiColors.InkLight, fontSize = 20.sp)
HromiValuePill(value = 72, suffix = "%")
```

### `HromiProgressBar` / `HromiIndeterminateProgressBar` / `HromiCircularProgressIndicator` / `HromiIndeterminateCircularProgress`
```kotlin
HromiProgressBar(progress = 0.65f)
HromiIndeterminateProgressBar()
HromiCircularProgressIndicator(progress = 0.65f, showPercent = true)
HromiIndeterminateCircularProgress()
```

### `HromiGooeyLoader` / `HromiOverlapDots` / `HromiLoaderCard` / `HromiSkeletonCard`
```kotlin
HromiLoaderCard(label = "Gooey") { HromiGooeyLoader() }
HromiOverlapDots()
HromiSkeletonCard(loaded = false) // HromiExtras overload
HromiSkeletonCard()               // HromiLoaders compact overload
```

---

## 8. Cards, Lists & Empty States

```kotlin
HromiCard(
    title = "Hromi UI",
    description = "Dark tactile UI kit without Material 3",
    variant = HromiCardVariant.Elevated,
    footerLeft = "MIT",
    footerRight = "v1.2.3",
)

HromiListItem(title = "Build complete", subtitle = "AAR · 720 KB", trailing = "OK", onClick = {}, icon = HromiIcons::download)
HromiExpansionPanel(title = "Details", body = "Expandable body content.", expanded = false, onToggle = {})
HromiAvatar(initials = "HR", bg = HromiColors.SurfaceLight, fg = HromiColors.InkDark, online = true)
HromiEmptyState(title = "Nothing here", subtitle = "Create your first item.", ctaLabel = "Create", onCtaClick = {})
```

---

## 9. Dialogs, Sheets, Notifications & Tooltips

```kotlin
HromiAlertDialog(
    visible = true,
    title = "Delete item?",
    description = "This action cannot be undone.",
    confirmLabel = "Delete",
    cancelLabel = "Cancel",
    onConfirm = {},
    onDismiss = {},
)

HromiBottomSheet(
    visible = true,
    title = "Build target",
    options = listOf("Release APK", "Desktop JAR", "Android AAR"),
    selectedOption = "Release APK",
    onSelect = {},
    onApply = {},
    onDismiss = {},
)

val sbState = rememberHromiSnackbarHostState()
HromiSnackbarHost(hostState = sbState)
HromiSnackbar(visible = true, message = "Done", actionLabel = "OK", onAction = {})

val notifController = remember { HromiNotificationController() }
HromiNotificationStack(controller = notifController, onActionClick = {})

HromiTooltipBox(tip = "Click for help", expanded = true) {
    HromiIconButton(onClick = {}, icon = HromiIcons::info)
}
HromiRichTooltip(expanded = false, title = "Hint", text = "Popup overlay tooltip.", actionLabel = "Got it", onDismiss = {}) {
    HromiActionButton("Tooltip", primary = false, onClick = {})
}
```

---

## 10. Gestures, Containers & Accessibility (a11y)

```kotlin
HromiPullToRefreshBox(isRefreshing = false, onRefresh = {}) {
    LazyColumn { /* items */ }
}

HromiSwipeToDismissBox(onDismiss = { dir -> /* StartToEnd / EndToStart */ }) {
    HromiListItem(title = "Swipe me", subtitle = "Left or right", trailing = "↔", onClick = {})
}

HromiCarousel(items = listOf("One", "Two", "Three"), itemWidth = 200.dp) { idx, title ->
    HromiCard(title = title, description = "Card #${idx + 1}")
}

HromiSideSheet(isOpen = false, title = "Inspector", onDismiss = {}) {
    HromiKeyValue("Version", "1.2.3")
}

// Accessibility helpers
Box(modifier = Modifier.hromiSemanticsButton("Delete item").clickable {})
Box(modifier = Modifier.hromiSemanticsToggle("Dark theme", checked = true).clickable {})
```
