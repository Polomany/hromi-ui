# Hromi UI Kit (Compose Multiplatform)

Скопируйте папку `com/hromi/ui/` в `commonMain/kotlin/` вашего проекта (Android, Desktop, iOS, Wasm)
и вызовите `HromiShowcaseScreen()`. Зависимость: **только `compose.foundation` и `compose.ui`** (полностью без `material3`!).

## Файлы (21 компонент)
- `HromiTheme.kt` — палитра `rgb(25, 26, 28)`, обёртка `HromiText` поверх `BasicText`, жёсткие тени, панели, секции, разделители, `hromiScrollSink`
- `HromiButton.kt` — матовые живые кнопки с мультитачем, проминанием, половинным растяжением и отскоком (без свечения)
- `HromiRollingNumber.kt` — анимированные цифры как счёты (`HromiRollingNumber`, `HromiValuePill`)
- `HromiSwitch.kt` — переключатели (Toggle Switch)
- `HromiCheckbox.kt` — живые пружинные чекбоксы
- `HromiRadio.kt` — радио-кнопки
- `HromiSlider.kt` — ползунок со сжатием бегунка и счётчиком
- `HromiChipsAndInput.kt` — чипы, кнопки действий (`HromiActionButton`) и поле ввода
- `HromiTabs.kt` — табы со скользящей белой плашкой
- `HromiProgress.kt` — обычный и неопределённый прогресс-бар
- `HromiLoaders.kt` — жидкий круг (`HromiGooeyLoader`), перекрывающиеся точки (`HromiOverlapDots`), скелетон и кнопка загрузки
- `HromiIconButtons.kt` — кнопки с иконками, `HromiBadgeDot`, `HromiBadgeNumber` и набор векторных иконок `HromiIcons` на `Canvas`
- `HromiTopAppBar.kt` — верхняя панель приложения с живым бейджем колокольчика
- `HromiCards.kt` — карточки `Elevated`, `Accent`, `Outlined`
- `HromiSegmentedButtons.kt` — сегментные кнопки с пружинной белой плашкой
- `HromiSnackbarTooltip.kt` — `HromiSnackbar` с действием, `HromiTooltipBox` и плавающий `HromiFab`
- `HromiDateTimePicker.kt` — `HromiDatePicker` с анимацией смены числа и месяца + `HromiTimePicker` с цифрами-счётами
- `HromiSearchList.kt` — `HromiSearchBar`, `HromiListItem`, пунктирный и подписанный разделители
- `HromiExpansionPanel.kt` — раскрывающиеся блоки (accordion)
- `HromiNotifications.kt` — система уведомлений (`HromiNotificationController`, верхний стек со свайпом и таймером)
- `HromiShowcaseScreen.kt` — готовый демо-экран со всеми компонентами
