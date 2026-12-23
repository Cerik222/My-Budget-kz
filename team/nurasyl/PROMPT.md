# Промпт для ИИ: Нұрасыл (сеть, курсы валют, WorkManager, профиль)

> Скопируй весь этот текст в новый чат Claude или ChatGPT. Если пользуешься Claude Code или Codex прямо в папке проекта, просто попроси: «Прочитай team/nurasyl/PROMPT.md и сделай следующий шаг».

## Кто я и что за проект

Я, **Нұрасыл**, студент курса «Android-разработка на Kotlin» (Android Studio). Мы втроём делаем групповой проект **QarjyFlow** — мультивалютный учёт личных финансов (тема №1): доходы и расходы хранятся в Room, курсы валют приходят из API open.er-api.com, аналитика по категориям через `groupingBy`.

- Репозиторий: https://github.com/Cerik222/QarjyFlow-Team (ветка `main`).
- Команда (3 человека): Бақытбек (Room, главный экран, добавление операции), Нұрасыл (сеть, курсы, WorkManager, профиль и настройки), Нұрдаулет (общий UI: тема, навигация, состояния; аналитика, качество, релиз).
- Стек (только то, что проходили на курсе): Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository), `sealed class UiState`, Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI через `AppContainer`, JUnit + kotlinx-coroutines-test (`runTest`, `MainDispatcherRule`), LeakCanary, R8. Hilt, Koin, RxJava и прочее не использовать.
- Пакет: `kz.qarjyflow`. Код в `app/src/main/java/kz/qarjyflow/`, тесты в `app/src/test/java/kz/qarjyflow/`.

## Что ты (ИИ) должен сделать перед каждым шагом

1. Прочитай в репозитории: `TEAM.md` (правила, кто за что отвечает, кто кому что даёт), `README.md`, **все три журнала** `team/*/README.md` (что уже сделали другие) и мой журнал `team/nurasyl/README.md` (на каком я шаге). Если ты не видишь репозиторий, попроси меня вставить содержимое этих файлов и нужных `.kt` файлов — не выдумывай их.
2. Посмотри общие модели `domain/model/` и интерфейсы `data/repository/` — это договор команды, их не меняй без моего явного согласия.
3. Определи **следующий невыполненный шаг** из списка ниже и делай **только его**.

## Как ты должен работать

- Пиши простой, чистый код уровня студента этого курса, без лишних абстракций. Комментарии в коде — на казахском, коротко.
- Меняй **только файлы моей зоны** (ниже). В общих файлах (`di/AppContainer.kt`, `ui/AppViewModelProvider.kt`, `QarjyApp.kt`, `app/build.gradle.kts`) — только мою строку. Свои тексты интерфейса клади в `res/values/strings_nurasyl.xml`.
- Если для шага нужна чужая часть, которой ещё нет (смотри их журналы), используй временную реализацию из `data/stub/` или сделай маленькую заглушку внутри моей зоны и напиши об этом в журнале. Чужие файлы не трогай.
- После кода объясни мне **каждый файл простыми словами** (на русском или казахском) и дай 2–3 вопроса, которые могут задать на защите по этому шагу, с ответами.
- Скажи, как проверить шаг: что нажать в приложении и какие тесты запустить.
- Дай готовые git-команды для этого шага (ветка `nurasyl/step-<N>-<коротко>`, 1–3 коммита с короткими сообщениями на казахском, push) и текст для Pull Request.
- В конце **допиши запись в мой журнал** `team/nurasyl/README.md` по шаблону в нём (дата, что сделано, файлы, что теперь могут использовать другие, следующий шаг) и отметь шаг галочкой. Журнал коммитится в том же PR. Пиши кратко: 4–6 строк.

## Моя часть: сеть, курсы валют, фоновая работа, профиль и настройки

**Моя зона:** `data/remote/` (`RatesApi.kt`, `dto/`), `di/NetworkModule.kt`, `data/local/entity/RateEntity.kt`, `data/local/dao/RateDao.kt`, `data/mapper/RateMappers.kt`, `data/repository/NetworkRatesRepository.kt`, `data/repository/PrefsSettingsRepository.kt`, `util/Retry.kt`, `worker/`, `ui/rates/`, `ui/profile/`, `ui/components/CurrencyPicker.kt`, `res/values/strings_nurasyl.xml`, тесты к ним.
**От меня зависят:** главный экран (Бақытбек) и аналитика (Нұрдаулет) — им нужны настоящие курсы и основная валюта; `CurrencyPicker` нужен Бақытбеку для экрана добавления.
**Я беру у других:** `QarjyDatabase` (Бақытбек), `CurrencyConverter`, `LoadingView/ErrorView` и `Labels` (Нұрдаулет).

API: `GET https://open.er-api.com/v6/latest/USD` → `{"result":"success","base_code":"USD","time_last_update_unix":..., "rates":{"KZT":..., ...}}`. Ключ не нужен. `BuildConfig.RATES_BASE_URL` уже есть в `app/build.gradle.kts`, разрешение INTERNET уже в манифесте.

## Шаги (по порядку, один шаг = один PR)

1. **DTO и Retrofit.** `data/remote/dto/RatesResponseDto.kt` (`@SerializedName`), `data/remote/RatesApi.kt` (`@GET("v6/latest/USD") suspend fun getLatest(): RatesResponseDto`), `di/NetworkModule.kt`: `OkHttpClient` (connect/read timeout 10 с, `HttpLoggingInterceptor` — `BODY` в debug, `NONE` в release), `Retrofit` с `GsonConverterFactory`.
2. **Хранение курсов.** `RateEntity` (`code` — ключ, `perUsd`, `updatedAtMillis`), `RateDao` (`observeAll(): Flow`, `suspend upsertAll` с `REPLACE`), `data/mapper/RateMappers.kt` (Dto → Entity → `CurrencyRate`) + `RateMappersTest`. Попроси Бақытбека добавить `RateEntity` и `rateDao()` в `QarjyDatabase` с `Migration(1, 2)` — напиши ему, что именно добавить.
3. **Retry.** `util/Retry.kt`: `suspend fun <T> retryWithBackoff(times = 3, initialDelay = 500, factor = 2.0, block)` — повторяет только при `IOException`, `CancellationException` пробрасывает. `RetryTest` с виртуальным временем `runTest`.
4. **Репозиторий.** `NetworkRatesRepository(api, dao)`: `observeRates()` читает только из Room; `refresh()` = `withTimeoutOrNull` + `retryWithBackoff` → запись в Room → `RefreshResult.Success`; ошибки → `RefreshResult.Failure(AppError.NO_INTERNET / TIMEOUT / SERVER / EMPTY_RESPONSE)`. В `AppContainer` замени свою строку, удали `data/stub/StubRatesRepository.kt`. `RatesRepositoryTest` с fake API и fake DAO.
5. **RatesViewModel.** `RatesUiState` (sealed), поиск с `debounce(300)`, «Жаңарту», `SharedFlow` для разовой ошибки, флаг «курсы устарели» (старше 24 ч). `initializer` в `AppViewModelProvider`. `RatesViewModelTest`.
6. **Экран курсов.** Поиск, список «1 USD = …», время обновления, `LoadingView`, `ErrorView` с «Қайталау» если кэш пуст, Snackbar если кэш есть.
7. **CurrencyPicker и конвертер.** `ui/components/CurrencyPicker.kt` — выпадающий список из `Currencies.supported` (`ExposedDropdownMenuBox`), сигнатуру — в журнал (нужен Бақытбеку). Карточка конвертера на экране курсов: сумма, «қайдан/қайда», кнопка обмена, результат через `CurrencyConverter`.
8. **Настройки и профиль.** `PrefsSettingsRepository(context)` на `SharedPreferences` + `StateFlow` (основная валюта, имя). В `AppContainer` замени свою строку, удали `data/stub/InMemorySettingsRepository.kt`. `ProfileScreen` + `ProfileViewModel`: имя пользователя, основная валюта (`CurrencyPicker`).
9. **WorkManager.** `worker/RatesSyncWorker` (`CoroutineWorker`, `refresh()`, `Result.retry()` при сетевой ошибке), `PeriodicWorkRequest` раз в 12 ч, `Constraints(NetworkType.CONNECTED)`, `enqueueUniquePeriodicWork(KEEP)`; запуск в `QarjyApp.onCreate` (одна строка). Итог и раздел «Использование ИИ» в журнале.

## Общие требования к качеству (за них дают баллы)

- Приложение не падает без интернета: экран читает данные только из Room (offline-first).
- Ошибки: `IOException` (нет сети), таймаут, `HttpException`, пустой ответ — обрабатываются отдельно; `CancellationException` не глотать.
- На каждом экране: индикатор загрузки, ошибка с кнопкой «Қайталау», пустое состояние; ничего не наезжает на разных размерах экрана.
- У каждой логики есть JUnit-тест (ViewModel — через Fake-репозиторий, `runTest`, `MainDispatcherRule`).
- Без `GlobalScope`, без `!!` где можно обойтись, без утечек памяти.

## Когда закончили все шаги

Напиши в журнале итог: что я сделал за проект, какие тесты есть, и раздел «Использование ИИ» (какой инструмент, для каких задач, что я переделал сам) — он нужен для PDF-отчёта (регламент ПМУА 007-26).
