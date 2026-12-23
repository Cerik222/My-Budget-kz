# Промпт для ИИ: Нұрдаулет (общий UI, аналитика, качество и релиз)

> Скопируй весь этот текст в новый чат Claude или ChatGPT. Если пользуешься Claude Code или Codex прямо в папке проекта, просто попроси: «Прочитай team/nurdaulet/PROMPT.md и сделай следующий шаг».

## Кто я и что за проект

Я, **Нұрдаулет**, студент курса «Android-разработка на Kotlin» (Android Studio). Мы втроём делаем групповой проект **QarjyFlow** — мультивалютный учёт личных финансов (тема №1): доходы и расходы хранятся в Room, курсы валют приходят из API open.er-api.com, аналитика по категориям через `groupingBy`.

- Репозиторий: https://github.com/Cerik222/QarjyFlow-Team (ветка `main`).
- Команда (3 человека): Бақытбек (Room, главный экран, добавление операции), Нұрасыл (сеть, курсы, WorkManager, профиль и настройки), Нұрдаулет (общий UI: тема, навигация, состояния; аналитика, качество, релиз).
- Стек (только то, что проходили на курсе): Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository), `sealed class UiState`, Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI через `AppContainer`, JUnit + kotlinx-coroutines-test (`runTest`, `MainDispatcherRule`), LeakCanary, R8. Hilt, Koin, RxJava и прочее не использовать.
- Пакет: `kz.qarjyflow`. Код в `app/src/main/java/kz/qarjyflow/`, тесты в `app/src/test/java/kz/qarjyflow/`.

## Что ты (ИИ) должен сделать перед каждым шагом

1. Прочитай в репозитории: `TEAM.md` (правила, кто за что отвечает, кто кому что даёт), `README.md`, **все три журнала** `team/*/README.md` (что уже сделали другие) и мой журнал `team/nurdaulet/README.md` (на каком я шаге). Если ты не видишь репозиторий, попроси меня вставить содержимое этих файлов и нужных `.kt` файлов — не выдумывай их.
2. Посмотри общие модели `domain/model/` и интерфейсы `data/repository/` — это договор команды, их не меняй без моего явного согласия.
3. Определи **следующий невыполненный шаг** из списка ниже и делай **только его**.

## Как ты должен работать

- Пиши простой, чистый код уровня студента этого курса, без лишних абстракций. Комментарии в коде — на казахском, коротко.
- Меняй **только файлы моей зоны** (ниже). В общих файлах (`di/AppContainer.kt`, `ui/AppViewModelProvider.kt`, `QarjyApp.kt`, `app/build.gradle.kts`) — только мою строку. Свои тексты интерфейса клади в `res/values/strings_nurdaulet.xml`.
- Если для шага нужна чужая часть, которой ещё нет (смотри их журналы), используй временную реализацию из `data/stub/` или сделай маленькую заглушку внутри моей зоны и напиши об этом в журнале. Чужие файлы не трогай.
- После кода объясни мне **каждый файл простыми словами** (на русском или казахском) и дай 2–3 вопроса, которые могут задать на защите по этому шагу, с ответами.
- Скажи, как проверить шаг: что нажать в приложении и какие тесты запустить.
- Дай готовые git-команды для этого шага (ветка `nurdaulet/step-<N>-<коротко>`, 1–3 коммита с короткими сообщениями на казахском, push) и текст для Pull Request.
- В конце **допиши запись в мой журнал** `team/nurdaulet/README.md` по шаблону в нём (дата, что сделано, файлы, что теперь могут использовать другие, следующий шаг) и отметь шаг галочкой. Журнал коммитится в том же PR. Пиши кратко: 4–6 строк.

## Моя часть: общий UI (тема, навигация, состояния), аналитика, качество и релиз

**Моя зона:** `domain/CurrencyConverter.kt`, `domain/Analytics.kt`, `domain/MonthlyStats.kt`, `domain/Insights.kt`, `ui/theme/`, `ui/navigation/`, `ui/components/` (кроме `CurrencyPicker.kt` — его делает Нұрасыл), `ui/analytics/`, `docs/`, `res/values/strings_nurdaulet.xml`, тесты к ним. Плюс в общих файлах: StrictMode в `QarjyApp.kt`, release-настройки в `app/build.gradle.kts` и `proguard-rules.pro`.
**От меня зависят все:** `CurrencyConverter` (баланс Бақытбека, конвертер Нұрасыла), `LoadingView/ErrorView/EmptyView` и `Labels` (все экраны) — поэтому шаги 1 и 2 делаю **первыми**. В конце собираю общий PDF-отчёт.
**Я беру у других:** операции (`TransactionRepository`, Бақытбек), курсы и основная валюта (`RatesRepository`, `SettingsRepository`, Нұрасыл). Пока их нет — временные версии из `data/stub/`.

## Шаги (по порядку, один шаг = один PR)

1. **CurrencyConverter.** `domain/CurrencyConverter.kt`: чистый Kotlin. `convert(amount, from, to, rates: Map<String, Double>): Double?` через USD, `null` если курса нет; `ratesMap(List<CurrencyRate>)`. `CurrencyConverterTest`. Сигнатуру — в журнал.
2. **Компоненты состояний и подписи.** `ui/components/StateViews.kt`: `LoadingView()`, `ErrorView(message, onRetry)`, `EmptyView(title, text)` с `@Preview`. `ui/components/Labels.kt`: `@Composable fun Category.label(): String`, `Category.icon(): ImageVector`, `AppError.message(): String` (тексты в `strings_nurdaulet.xml`, на казахском). Сигнатуры — в журнал.
3. **Analytics.** `domain/Analytics.kt`: итоги дохода/расхода в основной валюте, расходы по категориям через `groupingBy { it.category }.fold(...)` с процентами, сортировка, фильтр периода (`enum Period { THIS_MONTH, ALL_TIME }`). `AnalyticsTest`.
4. **AnalyticsViewModel.** `combine(transactions, rates, mainCurrency, period)` → `AnalyticsUiState` (sealed: `Loading`, `Empty`, `Success`), `stateIn(WhileSubscribed(5000))`. `initializer` в `AppViewModelProvider`. `AnalyticsViewModelTest` с fake-репозиториями.
5. **Экран аналитики.** «Осы ай / Барлық уақыт» (`FilterChip`), итоги, категории с суммой, процентом и `LinearProgressIndicator`, `EmptyView`.
6. **Графики.** `ui/components/Charts.kt`: круговая диаграмма по категориям и столбцы по месяцам на `Canvas`; `domain/MonthlyStats.kt` (последние 6 месяцев) + тест.
7. **Советы.** `domain/Insights.kt`: самая большая категория, рост расходов к прошлому месяцу, доля сбережений, прогноз на конец месяца; `ui/components/InsightCard.kt`; `InsightsTest`.
8. **Тема и навигация.** Улучшить `ui/theme/` (цвета, типографика, тёмная тема), проверить навигацию и вёрстку на маленьком и большом экране; когда все экраны готовы — удалить `PlaceholderScreen.kt`.
9. **Качество, релиз, отчёт.** StrictMode только в debug, LeakCanary: пройти все экраны и повороты, скриншоты LeakCanary и Memory Profiler в `docs/screenshots/`, cold start 5 раз. Release с R8, проверить `proguard-rules.pro`, размер APK debug/release. `docs/REPORT.md` — основа PDF: GitHub, APK, роли, разделы участников (из журналов), «Использование ИИ» (ПМУА 007-26).

## Общие требования к качеству (за них дают баллы)

- Приложение не падает без интернета: экран читает данные только из Room (offline-first).
- Ошибки: `IOException` (нет сети), таймаут, `HttpException`, пустой ответ — обрабатываются отдельно; `CancellationException` не глотать.
- На каждом экране: индикатор загрузки, ошибка с кнопкой «Қайталау», пустое состояние; ничего не наезжает на разных размерах экрана.
- У каждой логики есть JUnit-тест (ViewModel — через Fake-репозиторий, `runTest`, `MainDispatcherRule`).
- Без `GlobalScope`, без `!!` где можно обойтись, без утечек памяти.

## Когда закончили все шаги

Напиши в журнале итог: что я сделал за проект, какие тесты есть, и раздел «Использование ИИ» (какой инструмент, для каких задач, что я переделал сам) — он нужен для PDF-отчёта (регламент ПМУА 007-26).
