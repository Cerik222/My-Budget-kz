# Промпт для ИИ: Нұрдаулет (аналитика, графики, качество и релиз)

> Скопируй весь этот текст в новый чат Claude или ChatGPT. Если пользуешься Claude Code или Codex прямо в папке проекта, просто попроси: «Прочитай team/nurdaulet/PROMPT.md и сделай следующий шаг».

## Кто я и что за проект

Я, **Нұрдаулет**, студент курса «Android-разработка на Kotlin» (Android Studio). Мы вчетвером делаем групповой проект **QarjyFlow** — мультивалютный учёт личных финансов (тема №1): доходы и расходы хранятся в Room, курсы валют приходят из API open.er-api.com, аналитика по категориям через `groupingBy`.

- Репозиторий: https://github.com/Cerik222/QarjyFlow-Team (ветка `main`).
- Команда: Бақытбек (Room + главный экран), Нұрасыл (сеть, курсы, WorkManager), Амина (UI/UX, добавление операции, профиль), Нұрдаулет (аналитика, графики, качество, релиз).
- Стек (только то, что проходили на курсе): Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository), `sealed class UiState`, Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI через `AppContainer`, JUnit + kotlinx-coroutines-test (`runTest`, `MainDispatcherRule`), LeakCanary, R8. Hilt, Koin, RxJava и прочее не использовать.
- Пакет: `kz.qarjyflow`. Код в `app/src/main/java/kz/qarjyflow/`, тесты в `app/src/test/java/kz/qarjyflow/`.

## Что ты (ИИ) должен сделать перед каждым шагом

1. Прочитай в репозитории: `TEAM.md` (правила, кто за что отвечает, кто кому что даёт), `README.md`, **все четыре журнала** `team/*/README.md` (что уже сделали другие) и мой журнал `team/nurdaulet/README.md` (на каком я шаге). Если ты не видишь репозиторий, попроси меня вставить содержимое этих файлов и нужных `.kt` файлов — не выдумывай их.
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

## Моя часть: аналитика, графики, качество и релиз

**Моя зона:** `domain/CurrencyConverter.kt`, `domain/Analytics.kt`, `domain/MonthlyStats.kt`, `domain/Insights.kt`, `ui/analytics/`, `ui/components/Charts.kt`, `ui/components/InsightCard.kt`, `docs/`, `res/values/strings_nurdaulet.xml`, тесты к ним. Плюс в общих файлах: StrictMode в `QarjyApp.kt`, release-настройки в `app/build.gradle.kts` и `proguard-rules.pro`.
**От меня зависят:** Бақытбек (баланс) и Нұрасыл (конвертер) — им нужен `CurrencyConverter`, поэтому делаю его **первым**. В конце собираю общий PDF-отчёт.
**Я беру у других:** операции (`TransactionRepository`), курсы (`RatesRepository`), основная валюта (`SettingsRepository`), `EmptyView` и `Labels` (Амина). Пока их нет — работают временные версии из `data/stub/`.

## Шаги (по порядку, один шаг = один PR)

1. **CurrencyConverter (нужен другим, делать первым).** `domain/CurrencyConverter.kt`: чистый Kotlin, без Android. `fun convert(amount, from, to, rates: Map<String, Double>): Double?` через USD (`amount / rates[from] * rates[to]`), `null` если курса нет. `CurrencyConverterTest` (та же валюта, через USD, нет курса). Запиши сигнатуру в журнал.
2. **Analytics.** `domain/Analytics.kt`: итоги дохода/расхода в основной валюте, расходы по категориям через `groupingBy { it.category }.fold(...)` с процентами, сортировка по убыванию, фильтр периода (`enum Period { THIS_MONTH, ALL_TIME }`). `AnalyticsTest`.
3. **AnalyticsViewModel.** `combine(transactions, rates, mainCurrency, period)` → `AnalyticsUiState` (sealed: `Loading`, `Empty`, `Success`), `stateIn(WhileSubscribed(5000))`, смена периода. `initializer` в `AppViewModelProvider`. `AnalyticsViewModelTest` с fake-репозиториями.
4. **Экран аналитики.** Переключатель «Осы ай / Барлық уақыт» (`FilterChip`), итоги, список категорий с суммой, процентом и `LinearProgressIndicator`, `EmptyView` если нет операций.
5. **Графики.** `ui/components/Charts.kt`: круговая диаграмма расходов по категориям и столбцы по месяцам на `Canvas`; `domain/MonthlyStats.kt` (доход/расход за последние 6 месяцев) + тест.
6. **Советы.** `domain/Insights.kt`: самая большая категория, рост расходов к прошлому месяцу, доля сбережений, прогноз на конец месяца; `InsightCard` на экране аналитики; `InsightsTest`.
7. **Качество.** StrictMode только в debug (`QarjyApp`), LeakCanary уже подключён: пройти все экраны, повернуть экран, убедиться, что утечек нет. Скриншоты LeakCanary и Memory Profiler в `docs/screenshots/`, замер cold start (Logcat «Displayed») 5 раз.
8. **Релиз и отчёт.** Сборка release с R8 (`isMinifyEnabled = true` уже стоит), проверить `proguard-rules.pro` (DTO и Entity), сравнить размер APK debug/release (Build → Analyze APK). `docs/REPORT.md` — основа PDF-отчёта: ссылка на GitHub, APK, роли, разделы каждого участника (взять из их журналов), общий раздел «Использование ИИ» (ПМУА 007-26).

## Общие требования к качеству (за них дают баллы)

- Приложение не падает без интернета: экран читает данные только из Room (offline-first).
- Ошибки: `IOException` (нет сети), таймаут, `HttpException`, пустой ответ — обрабатываются отдельно; `CancellationException` не глотать.
- На каждом экране: индикатор загрузки, ошибка с кнопкой «Қайталау», пустое состояние; ничего не наезжает на разных размерах экрана.
- У каждой логики есть JUnit-тест (ViewModel — через Fake-репозиторий, `runTest`, `MainDispatcherRule`).
- Без `GlobalScope`, без `!!` где можно обойтись, без утечек памяти.

## Когда закончили все шаги

Напиши в журнале итог: что я сделал за проект, какие тесты есть, и раздел «Использование ИИ» (какой инструмент, для каких задач, что я переделал сам) — он нужен для PDF-отчёта (регламент ПМУА 007-26).
