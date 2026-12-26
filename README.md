[English](#hromi-ui) · [Русский](#hromi-ui-ru)

Site: [`Hromi`](https://polomany.github.io/hromi-ui/).

Test Design: [`Hromi - UI Kit `](https://polomany.github.io/hromi-ui/Hromi%20%E2%80%94%20UI%20Kit.html?utm_source=chatgpt.com).


# Hromi UI

Minimalist dark monochrome tactile UI kit for **Compose Multiplatform** — inspired by Android Studio / IntelliJ New UI (`#191A1C`) with hard black shadows, spring physics, and **zero `material3` / `android.*` dependencies** in `commonMain`.

- **Targets:** Android (`minSdk 24`, `compileSdk 35`) & Desktop JVM (`JVM 17`)
- **Dependencies:** `compose.runtime`, `compose.foundation`, `compose.ui` only
- **License:** MIT
- **Artifact:** `io.github.polomany:hromi-ui`

## Why Hromi UI

Built for projects that want a cohesive, tactile dark interface without pulling in Material 3, heavy theming layers, or Android-only APIs. Every component lives in `commonMain`, relies on crisp black shadows and spring animations, and keeps the dependency graph minimal.

## Installation

### Maven Central (stable releases)

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

### GitHub Packages (latest dev builds)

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
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

> In Android apps without Material 3, add `androidx.compose.foundation:foundation:1.7.6` directly to your app dependencies if Gradle reports missing foundation symbols.

## Quick Start

Display the full interactive showcase screen (with top category filter tabs):

```kotlin
import com.hromi.ui.HromiColors
import com.hromi.ui.HromiShowcaseScreen

@Composable
fun App() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HromiColors.PageBg)
    ) {
        HromiShowcaseScreen()
    }
}
```

Or pick individual components as building blocks — buttons (`HromiButton`), switches (`HromiSwitch`), checkboxes (`HromiCheckbox`), tabs (`HromiTopFilterTabs`, `HromiTabs`), dialogs (`HromiAlertDialog`), bottom sheets (`HromiBottomSheet`), and more.

Sample Android app: [`Polomany/hromi-test-app`](https://github.com/Polomany/hromi-test-app).

## Components

| Category | Components |
| --- | --- |
| **Input** | `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiRadio`, `HromiSlider`, chips & text input, `HromiActionButton`, `HromiDropdown`, `HromiStepper`, `HromiStarRating`, `HromiPagination` |
| **Navigation** | `HromiTopFilterTabs`, `HromiTabs`, `HromiTopAppBar`, `HromiSegmentedButtons`, `HromiNavPreview` (Bottom Nav + Drawer), `HromiBreadcrumbs`, `HromiStepWizard` |
| **Data & Layout** | `HromiCards` (`Elevated`, `Accent`, `Outlined`), `HromiDatePicker`, `HromiTimePicker`, `HromiSearchBar`, `HromiListItem`, dividers, `HromiExpansionPanel`, `HromiAvatar`, `HromiSkeletonCard`, `HromiColorTokens` |
| **Feedback & Overlays** | `HromiProgress`, `HromiGooeyLoader`, `HromiOverlapDots`, `HromiIconButtons`, badges, `HromiSnackbar`, `HromiTooltipBox`, `HromiFab`, `HromiExtendedFab`, `HromiEmptyState`, `HromiAlertDialog`, `HromiBottomSheet`, `HromiNotificationStack` |

## Color Palette (`HromiColors`)

| Token | HEX | RGB |
| --- | --- | --- |
| `PageBg` | `#191A1C` | `25, 26, 28` |
| `Surface` | `#212326` | `33, 35, 38` |
| `SurfaceDark` | `#2B2D30` | `43, 45, 48` |
| `SurfaceMid` | `#393B40` | `57, 59, 64` |
| `SurfaceLight` | `#C7CBD1` | `199, 203, 209` |
| `SurfaceWhite` | `#FFFFFF` | `255, 255, 255` |
| `InkLight` | `#DFE1E5` | `223, 225, 229` |
| `InkMuted` | `#8C919B` | `140, 145, 155` |
| `InkDark` | `#141416` | `20, 20, 22` |
| `InputBg` | `#141517` | `20, 21, 23` |
| `Outline` | `#000000` | `0, 0, 0` |

## Build & Publishing

Publishing is automated via GitHub Actions (Gradle `8.10.2`, JDK `17`):

- **Push to `main`** → publishes a test build to **GitHub Packages** (unsigned).
- **Push tag `v*`** (e.g., `git tag v1.0.6 && git push origin v1.0.6`) → GPG-signs and publishes a release to **Maven Central**.

## License

Released under the [MIT License](https://opensource.org/licenses/MIT).

---

<a id="hromi-ui-ru"></a>

# Hromi UI (Русский)

Минималистичный тёмный монохромный тактильный UI-кит для **Compose Multiplatform** в стиле Android Studio / IntelliJ New UI (`#191A1C`) с жёсткими чёрными тенями, пружинной физикой и **без зависимостей `material3` / `android.*`** в `commonMain`.

- **Платформы:** Android (`minSdk 24`, `compileSdk 35`) и Desktop JVM (`JVM 17`)
- **Зависимости:** только `compose.runtime`, `compose.foundation`, `compose.ui`
- **Лицензия:** MIT
- **Артефакт:** `io.github.polomany:hromi-ui`

## Зачем нужен Hromi UI

Когда нужен цельный тёмный тактильный интерфейс без тяжёлого Material 3, сложных тем и привязки к Android SDK. Все компоненты лежат в `commonMain`, работают на пружинных анимациях и держат дерево зависимостей минимальным.

## Установка

### Maven Central (стабильные релизы)

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

### GitHub Packages (свежие тестовые сборки)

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
    implementation("io.github.polomany:hromi-ui:1.1.0")
}
```

> В Android-проектах без Material 3 при необходимости добавь `androidx.compose.foundation:foundation:1.7.6` напрямую в зависимости приложения.

## Быстрый старт

Готовый интерактивный экран-витрина со всеми компонентами и верхними табами-фильтрами:

```kotlin
import com.hromi.ui.HromiColors
import com.hromi.ui.HromiShowcaseScreen

@Composable
fun App() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HromiColors.PageBg)
    ) {
        HromiShowcaseScreen()
    }
}
```

Либо используй отдельные компоненты как конструктор — кнопки (`HromiButton`), переключатели (`HromiSwitch`), чекбоксы (`HromiCheckbox`), табы (`HromiTopFilterTabs`, `HromiTabs`), диалоги (`HromiAlertDialog`), нижнюю шторку (`HromiBottomSheet`) и другие.

Тестовое Android-приложение: [`Polomany/hromi-test-app`](https://github.com/Polomany/hromi-test-app).

## Компоненты

| Категория | Компоненты |
| --- | --- |
| **Ввод** | `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiRadio`, `HromiSlider`, чипы и текстовое поле, `HromiActionButton`, `HromiDropdown`, `HromiStepper`, `HromiStarRating`, `HromiPagination` |
| **Навигация** | `HromiTopFilterTabs`, `HromiTabs`, `HromiTopAppBar`, `HromiSegmentedButtons`, `HromiNavPreview` (Bottom Nav + Drawer), `HromiBreadcrumbs`, `HromiStepWizard` |
| **Данные и макет** | `HromiCards` (`Elevated`, `Accent`, `Outlined`), `HromiDatePicker`, `HromiTimePicker`, `HromiSearchBar`, `HromiListItem`, разделители, `HromiExpansionPanel`, `HromiAvatar`, `HromiSkeletonCard`, `HromiColorTokens` |
| **Фидбек и оверлеи** | `HromiProgress`, `HromiGooeyLoader`, `HromiOverlapDots`, `HromiIconButtons`, бейджи, `HromiSnackbar`, `HromiTooltipBox`, `HromiFab`, `HromiExtendedFab`, `HromiEmptyState`, `HromiAlertDialog`, `HromiBottomSheet`, `HromiNotificationStack` |

## Сборка и публикация

Публикация автоматизирована через GitHub Actions (Gradle `8.10.2`, JDK `17`):

- **`push` в `main`** → публикует тестовую сборку в **GitHub Packages** (без GPG-подписи).
- **Тег `v*`** (например, `git tag v1.0.6 && git push origin v1.0.6`) → подписывает артефакты GPG-ключом и публикует релиз в **Maven Central**.

## Лицензия

Распространяется под лицензией [MIT](https://opensource.org/licenses/MIT).
