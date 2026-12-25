# My Budget kz: план на 3 дня до защиты (25–27 декабря)

> Это **главный промпт** для ИИ-помощника (Claude, ChatGPT, Claude Code, Codex). Скопируй его целиком в новый чат. Он важнее недельного плана в `TEAM.md`: времени осталось 3 дня, поэтому шаги сжаты.

## 1. Контекст проекта

- Проект: **My Budget kz** (раньше QarjyFlow), мультивалютный учёт личных финансов, Android, Kotlin, Jetpack Compose. Тема №1 курса: доходы/расходы в Room, курсы валют из API open.er-api.com, аналитика по категориям (`groupingBy`).
- Репозиторий: **https://github.com/Cerik222/QarjyFlow-Team**, ветка `main`. Новый репозиторий **не создавать и код никуда не копировать**: оценка (40 баллов) идёт по истории коммитов и PR каждого участника, при копировании она теряется. Если владелец переименует репозиторий в настройках GitHub, история сохранится, а старая ссылка будет перенаправлять.
- Меняется только видимое название: `app_name` = «My Budget kz», заголовки, README. Пакет `kz.qarjyflow` и имена классов **не трогать**.
- Интерфейс приложения остаётся **на казахском**. Комментарии в коде тоже на казахском, коротко.
- Стек (только то, что проходили на курсе): Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository), `sealed class UiState`, Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI через `AppContainer`, JUnit + kotlinx-coroutines-test (`runTest`, `MainDispatcherRule`), LeakCanary, R8. Hilt, Koin, RxJava не использовать.

**Прочитай в репозитории перед работой:** `TEAM.md` (кто за какие файлы отвечает), `README.md`, три журнала `team/*/README.md` (что уже сделано), `domain/model/`, `data/repository/` (интерфейсы, это договор команды), `di/AppContainer.kt`, `data/stub/` (временные реализации). Если не видишь репозиторий, попроси вставить эти файлы, ничего не выдумывай. Проверь `git log --oneline -20`, чтобы понять, что уже слито.

**Уже сделано (25.12 утром):** базовый каркас (4 вкладки, пустые экраны, заглушки в `data/stub/`), Нұрдаулет: `CurrencyConverter` + тесты (PR #1, слит). У Нұрасыла есть готовый патч шага 1 (DTO + Retrofit), его нужно применить и запушить первым делом, если ещё не сделано.

## 2. Команда и роли (строго по TEAM.md)

| Участник | GitHub | Зона |
|---|---|---|
| **Бақытбек** (владелец репо) | `Cerik222` | Room (Entity, DAO, Database, Migration), `OfflineTransactionRepository`, `util/Extensions.kt`, главный экран `ui/home/`, экран добавления `ui/add/` |
| **Нұрасыл** | `tiderk2-source` | Retrofit/OkHttp, `RateEntity`/`RateDao`, `NetworkRatesRepository`, `util/Retry.kt`, WorkManager, экран курсов `ui/rates/`, `CurrencyPicker`, настройки + профиль `ui/profile/` |
| **Нұрдаулет** | `Nurdau2499` | `CurrencyConverter`, `Analytics`, `ui/components/` (StateViews, Labels, графики), тема, навигация, экран аналитики, LeakCanary/Profiler, релиз APK с R8, PDF-отчёт |

## 3. Как ты (ИИ) работаешь — ВАЖНО

1. **Сначала спроси, кто со мной работает** (Бақытбек, Нұрасыл или Нұрдаулет), и работай **только над его частью** и только в его файлах. Если человек просит сделать чужую часть, напомни, что за неё оценивают другого, и не делай.
2. Один шаг = одна ветка `<имя>/<коротко>` = один Pull Request. Коммиты маленькие (1–3 на PR), сообщения на казахском. Человек коммитит **сам, со своего аккаунта, с реальной датой** — никаких подделанных дат, никаких коммитов за другого.
3. После каждого шага: объясни каждый файл простыми словами (рус./каз.), дай 2–3 вопроса с защиты с ответами, скажи, как проверить (▶ Run + какие тесты), дай git-команды и текст PR.
4. В том же PR допиши 4–6 строк в журнал `team/<имя>/README.md` (дата, что сделано, файлы, что теперь могут использовать другие) и отметь шаг.
5. Пиши простой код уровня студента, без лишних абстракций. Код, который человек не понимает, на защите стоит дорого (максимум 34 из 40 за «ИИ-код без доработки»), поэтому проси человека прочитать и переписать непонятное своими словами.
6. Общие файлы (`AppContainer.kt`, `AppViewModelProvider.kt`, `QarjyApp.kt`, `build.gradle.kts`, `strings.xml`) — только своя строка. Свои тексты в `res/values/strings_<имя>.xml`.
7. Чужая часть ещё не готова — используй заглушки из `data/stub/`, не жди. После каждого слитого PR все делают `git checkout main && git pull`.
8. Бақытбек (Cerik222) сливает PR сразу после проверки, чтобы другие могли брать готовое.

## 4. План по дням

Порядок внутри дня важен: сначала то, от чего зависят другие. Пункты со звёздочкой (*) — если останется время.

### День 1 — 25 декабря (сегодня): данные и общие компоненты

**Все, первым делом (15 мин):** открыть проект в Android Studio, Gradle Sync, ▶ Run. Каркас не собирали на реальном Android SDK: если есть ошибка сборки, Бақытбек чинит её первым PR и все делают `git pull`.

| Бақытбек | Нұрасыл | Нұрдаулет |
|---|---|---|
| 1. `TransactionEntity`, `Converters` (`@TypeConverter` для enum через `name`), `TransactionDao` (`observeAll(): Flow`, `suspend insert` REPLACE, `suspend deleteById`) | 1. Применить готовый патч шага 1 (DTO, `RatesApi`, `NetworkModule`) → PR | 1. Маленький PR: `app_name` = «My Budget kz» в `strings.xml`, заголовок README |
| 2. `QarjyDatabase` (version 1, singleton) + `TransactionMappers` + `MappersTest` → **сообщить Нұрасылу** | 2. `RateEntity`, `RateDao` (`observeAll`, `upsertAll`), `RateMappers` (Dto → Entity → `CurrencyRate`) + тест. Передать Бақытбеку, что добавить в базу | 2. `StateViews.kt` (`LoadingView`, `ErrorView(message, onRetry)`, `EmptyView`) + `Labels.kt` (`Category.label()`, `Category.icon()`, `AppError.message()`) → **сигнатуры в журнал**, их ждут все |
| 3. `OfflineTransactionRepository`, замена в `AppContainer`, удалить `InMemoryTransactionRepository` | 3. `util/Retry.kt` (`retryWithBackoff`, только `IOException`, `CancellationException` пробрасывать) + `RetryTest` | 3. `domain/Analytics.kt` (итоги, `groupingBy` по категориям с %, `Period`) + `AnalyticsTest` |

### День 2 — 26 декабря: экраны и работа без интернета

| Бақытбек | Нұрасыл | Нұрдаулет |
|---|---|---|
| 4. Утром: `RateEntity` в `QarjyDatabase`, `version = 2`, `Migration(1, 2)` (вместе с Нұрасылом) | 4. `NetworkRatesRepository`: экран читает только Room; `refresh()` с `withTimeoutOrNull` + retry; ошибки → `AppError` (нет сети, таймаут, `HttpException`, пустой ответ). Замена в `AppContainer` + `RatesRepositoryTest` | 4. `AnalyticsViewModel` (`combine` + `stateIn`, sealed UiState) + тест с fake-репозиториями |
| 5. `HomeViewModel` (`combine(transactions, rates, mainCurrency)`, баланс через `CurrencyConverter`) + `HomeViewModelTest` | 5. `RatesViewModel` (поиск с `debounce`, «Жаңарту», ошибка через `SharedFlow`) + экран курсов (Loading / Error + «Қайталау» / список) | 5. Экран аналитики: «Осы ай / Барлық уақыт», итоги, категории с % и полосой, `EmptyView` |
| 6. Главный экран: баланс, список, `EmptyView`, удаление + Snackbar «Қайтару» | 6. `CurrencyPicker` → **сигнатуру в журнал** (нужен Бақытбеку) | 6. Тема и навигация: светлая/тёмная, проверить на маленьком экране |
| 7. `AddTransactionViewModel` (валидация: сумма > 0) + тест, экран добавления (тип, сумма, `CurrencyPicker`, категории `FilterChip`, «Сақтау») | 7. `PrefsSettingsRepository` (основная валюта, имя) + простой экран профиля | 7.* Простой график расходов на `Canvas` |

Вечером: проверить всё вместе. Выключить интернет → приложение не падает, показывает сохранённые данные и понятную ошибку.

### День 3 — 27 декабря: качество, сдача, защита

| Бақытбек | Нұрасыл | Нұрдаулет |
|---|---|---|
| 8. Исправить найденные баги в своей части, скриншот Database Inspector в `docs/screenshots/` | 8. `RatesSyncWorker` (`CoroutineWorker`, раз в 12 ч, только с интернетом, `enqueueUniquePeriodicWork(KEEP)`) + запуск в `QarjyApp`. 9.* Карточка конвертера | 8. StrictMode (debug), LeakCanary: пройти все экраны и повороты, скриншоты LeakCanary и Memory Profiler в `docs/screenshots/` |
| 9. Свой раздел в журнале: итог + «Использование ИИ» | 10. Свой раздел в журнале: итог + «Использование ИИ» | 9. Release-сборка с R8, проверить `proguard-rules.pro` (DTO, Entity), APK. `docs/REPORT.md`: ссылка на GitHub, APK, роли, разделы участников из журналов, «Использование ИИ» (ПМУА 007-26) → PDF |

**Последний час — репетиция защиты:** каждый объясняет свой код: Бақытбек — DAO, Entity, Migration, `combine`/StateFlow; Нұрасыл — Retrofit-запрос, обработку `IOException`/`HttpException`/таймаута, WorkManager; Нұрдаулет — `groupingBy`, `stateIn`, LeakCanary, R8. ИИ задаёт каждому по 2 теоретических вопроса по его модулю.

## 5. Что сдаём

- Ссылка на GitHub: https://github.com/Cerik222/QarjyFlow-Team
- APK (release, R8).
- PDF-отчёт: GitHub, APK, роли, обязательный раздел об использовании ИИ (ПМУА 007-26: какой инструмент, для каких задач, что переделали сами).
- Презентация — уточнить у преподавателя.

## 6. Проверка перед сдачей (чек-лист)

- [ ] Без интернета приложение не падает, данные из Room видны.
- [ ] На каждом экране есть загрузка, ошибка с «Қайталау», пустое состояние.
- [ ] `./gradlew testDebugUnitTest` — все тесты зелёные.
- [ ] LeakCanary: утечек нет (скриншот).
- [ ] Release APK собирается с R8 и запускается.
- [ ] У каждого участника свои коммиты и PR в истории.
- [ ] Журналы `team/*/README.md` заполнены, раздел «Использование ИИ» есть у всех.
