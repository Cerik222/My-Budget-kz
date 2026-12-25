# Нұрдаулет: общий UI, аналитика, качество и релиз

Журнал работы. Обновляется в **каждом** Pull Request. Его читают ИИ-помощники всей команды, поэтому пишем кратко и понятно.
Полное задание и шаги: [PROMPT.md](PROMPT.md). Правила команды: [TEAM.md](../../TEAM.md).

## Прогресс

- [x] Шаг 1: CurrencyConverter
- [x] Шаг 2: Компоненты состояний и подписи
- [x] Шаг 3: Analytics
- [x] Шаг 4: AnalyticsViewModel
- [x] Шаг 5: Экран аналитики
- [x] Шаг 6: Графики
- [x] Шаг 7: Советы
- [ ] Шаг 8: Тема и навигация
- [ ] Шаг 9: Качество, релиз, отчёт

## Что уже можно использовать другим

- `CurrencyConverter.convert(amount: Double, from: String, to: String, rates: Map<String, Double>): Double?` (`domain/CurrencyConverter.kt`): перевод через USD, `null` если курса нет.
- `CurrencyConverter.ratesMap(rates: List<CurrencyRate>): Map<String, Double>`: список из `RatesRepository` → Map для `convert`.
- `ui/components/StateViews.kt`: `LoadingView()`, `ErrorView(message: String, onRetry: () -> Unit)`, `EmptyView(title: String, text: String)`.
- `ui/components/Labels.kt`: `Category.label()`, `Category.icon()`, `AppError.message()`.
- `domain/Analytics.kt`: `Analytics.calculate(...)`, `Period.THIS_MONTH` / `Period.ALL_TIME`, `CategoryShare`, `AnalyticsSummary`.
- `domain/MonthlyStats.kt`, `domain/Insights.kt`, `ui/components/Charts.kt`, `ui/components/InsightCard.kt`.

## Журнал

<!-- Новая запись сверху. Шаблон:
### ГГГГ-ММ-ДД · Шаг N: название (PR #...)
- Сделал: ...
- Файлы: ...
- Другим: что теперь можно использовать или что нужно от них
- Дальше: ...
-->

### 2026-12-25 · Шаги 2–7: My Budget kz, StateViews/Labels, Analytics, графики и советы
- Сделал: обновил видимое название на «My Budget kz» (`strings.xml`, `README.md`); добавил `StateViews`, `Labels`, `Analytics` (`groupingBy`), `MonthlyStats`, `Insights`, `Charts` (`Canvas`), `InsightCard`, `AnalyticsViewModel` и `AnalyticsScreen`, плюс unit-тесты.
- Файлы: `res/values/strings.xml`, `res/values/strings_nurdaulet.xml`, `ui/components/{StateViews,Labels,Charts,InsightCard}.kt`, `domain/{Analytics,MonthlyStats,Insights}.kt`, `ui/analytics/{AnalyticsViewModel,AnalyticsScreen}.kt`, `ui/AppViewModelProvider.kt`, 4 тест-файла.
- Другим: `LoadingView`/`ErrorView`/`EmptyView` и `Labels` готовы для всех экранов.
- Дальше: шаги 8–9 — проверка темы/навигации, StrictMode, LeakCanary, release R8 APK и `docs/REPORT.md`.

### 2026-12-24 · Шаг 1: CurrencyConverter
- Сделал: конвертер валют через USD и функцию `ratesMap`, 5 JUnit-тестов.
- Файлы: `domain/CurrencyConverter.kt`, `test/.../domain/CurrencyConverterTest.kt`.
- Другим: Бақытбек может считать баланс, Нұрасыл — делать конвертер (сигнатуры выше).
- Дальше: шаг 2, `StateViews` (Loading/Error/Empty) и `Labels`.

## Использование ИИ (для PDF-отчёта)

_Заполнить в конце: какой инструмент, для каких задач, что переделал сам._
