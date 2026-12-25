[English](#hromi-ui) · [Русский](#hromi-ui-ru)

# Hromi UI

Minimalist, dark, monochrome UI kit for **Compose Multiplatform**. Inspired by the Android Studio / IntelliJ New UI (`#191A1C`), with tactile shadows, spring animations, and **no `material3` or `android.*` dependencies in `commonMain`**.

- **Targets:** Android (`minSdk 24`, `compileSdk 35`) and Desktop JVM (`JVM 17`)
- **Dependencies:** `compose.runtime`, `compose.foundation`, `compose.ui`
- **License:** MIT
- **Maven coordinates:** `io.github.polomany:hromi-ui`

## Why Hromi UI?

Hromi UI is designed for projects that need a cohesive, tactile dark interface without Material 3, heavyweight theming layers, or Android-only APIs. Components are implemented in `commonMain`, use spring-based animations, and keep the dependency graph minimal.

## Installation

### Maven Central

Stable releases are available from Maven Central:

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.0.4")
}
```

### GitHub Packages

For development builds, add the GitHub Packages repository:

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
```

Then add the dependency:

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.0.6")
}
```

Make sure `GITHUB_ACTOR` and `GITHUB_TOKEN` are configured in your environment. GitHub Packages may require authentication even when the package is public.

> **Android note:** If your Android project does not use Material 3 and Gradle reports missing Foundation symbols, add `androidx.compose.foundation:foundation:1.7.6` to the app's dependencies.

## Quick Start

Display the interactive component showcase:

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

You can also use individual components, including `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiTopFilterTabs`, `HromiTabs`, `HromiAlertDialog`, and `HromiBottomSheet`.

**Sample Android app:** [Polomany/hromi-test-app](https://github.com/Polomany/hromi-test-app).

## Components

| Category | Components |
| --- | --- |
| **Input** | `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiRadio`, `HromiSlider`, chips, text input, `HromiActionButton`, `HromiDropdown`, `HromiStepper`, `HromiStarRating`, `HromiPagination` |
| **Navigation** | `HromiTopFilterTabs`, `HromiTabs`, `HromiTopAppBar`, `HromiSegmentedButtons`, `HromiNavPreview` (Bottom Nav + Drawer), `HromiBreadcrumbs`, `HromiStepWizard` |
| **Data & Layout** | `HromiCards` (`Elevated`, `Accent`, `Outlined`), `HromiDatePicker`, `HromiTimePicker`, `HromiSearchBar`, `HromiListItem`, dividers, `HromiExpansionPanel`, `HromiAvatar`, `HromiSkeletonCard`, `HromiColorTokens` |
| **Feedback & Overlays** | `HromiProgress`, `HromiGooeyLoader`, `HromiOverlapDots`, `HromiIconButtons`, badges, `HromiSnackbar`, `HromiTooltipBox`, `HromiFab`, `HromiExtendedFab`, `HromiEmptyState`, `HromiAlertDialog`, `HromiBottomSheet`, `HromiNotificationStack` |

## Color Palette

The colors below are exposed through `HromiColors`.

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

Publishing is automated with GitHub Actions using Gradle `8.10.2` and JDK `17`.

- **Push to `main`:** publishes an unsigned development build to GitHub Packages.
- **Push a `v*` tag:** signs the artifacts with GPG and publishes a release to Maven Central.

For example:

```bash
git tag v1.0.6
git push origin v1.0.6
```

## License

Hromi UI is distributed under the [MIT License](https://opensource.org/licenses/MIT).

---

<a id="hromi-ui-ru"></a>

# Hromi UI (Русский)

Минималистичный тёмный монохромный UI-кит для **Compose Multiplatform**. Вдохновлён Android Studio / IntelliJ New UI (`#191A1C`): тактильные тени, пружинные анимации и **отсутствие зависимостей `material3` и `android.*` в `commonMain`**.

- **Платформы:** Android (`minSdk 24`, `compileSdk 35`) и Desktop JVM (`JVM 17`)
- **Зависимости:** `compose.runtime`, `compose.foundation`, `compose.ui`
- **Лицензия:** MIT
- **Maven-координаты:** `io.github.polomany:hromi-ui`

## Зачем нужен Hromi UI?

Hromi UI подойдёт проектам, которым нужен цельный тёмный интерфейс с тактильными элементами без Material 3, тяжёлых слоёв темизации и Android-специфичных API. Компоненты находятся в `commonMain`, используют пружинные анимации и сохраняют дерево зависимостей минимальным.

## Установка

### Maven Central

Стабильные релизы доступны в Maven Central:

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.0.4")
}
```

### GitHub Packages

Для тестовых сборок добавь репозиторий GitHub Packages:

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
```

Затем добавь зависимость:

```kotlin
dependencies {
    implementation("io.github.polomany:hromi-ui:1.0.6")
}
```

Убедись, что переменные окружения `GITHUB_ACTOR` и `GITHUB_TOKEN` настроены. GitHub Packages может требовать авторизацию даже для публичного пакета.

> **Примечание для Android:** если проект не использует Material 3 и Gradle сообщает об отсутствующих символах Foundation, добавь `androidx.compose.foundation:foundation:1.7.6` в зависимости приложения.

## Быстрый старт

Покажи интерактивную витрину компонентов:

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

Также можно использовать отдельные компоненты: `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiTopFilterTabs`, `HromiTabs`, `HromiAlertDialog`, `HromiBottomSheet` и другие.

**Пример Android-приложения:** [Polomany/hromi-test-app](https://github.com/Polomany/hromi-test-app).

## Компоненты

| Категория | Компоненты |
| --- | --- |
| **Ввод** | `HromiButton`, `HromiSwitch`, `HromiCheckbox`, `HromiRadio`, `HromiSlider`, чипы, текстовое поле, `HromiActionButton`, `HromiDropdown`, `HromiStepper`, `HromiStarRating`, `HromiPagination` |
| **Навигация** | `HromiTopFilterTabs`, `HromiTabs`, `HromiTopAppBar`, `HromiSegmentedButtons`, `HromiNavPreview` (Bottom Nav + Drawer), `HromiBreadcrumbs`, `HromiStepWizard` |
| **Данные и макет** | `HromiCards` (`Elevated`, `Accent`, `Outlined`), `HromiDatePicker`, `HromiTimePicker`, `HromiSearchBar`, `HromiListItem`, разделители, `HromiExpansionPanel`, `HromiAvatar`, `HromiSkeletonCard`, `HromiColorTokens` |
| **Обратная связь и оверлеи** | `HromiProgress`, `HromiGooeyLoader`, `HromiOverlapDots`, `HromiIconButtons`, бейджи, `HromiSnackbar`, `HromiTooltipBox`, `HromiFab`, `HromiExtendedFab`, `HromiEmptyState`, `HromiAlertDialog`, `HromiBottomSheet`, `HromiNotificationStack` |

## Цветовая палитра

Цвета доступны через `HromiColors`.

| Токен | HEX | RGB |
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

## Сборка и публикация

Публикация автоматизирована через GitHub Actions с использованием Gradle `8.10.2` и JDK `17`.

- **Push в `main`:** публикует неподписанную тестовую сборку в GitHub Packages.
- **Push тега `v*`:** подписывает артефакты GPG-ключом и публикует релиз в Maven Central.

Например:

```bash
git tag v1.0.6
git push origin v1.0.6
```

## Лицензия

Hromi UI распространяется под лицензией [MIT](https://opensource.org/licenses/MIT).
