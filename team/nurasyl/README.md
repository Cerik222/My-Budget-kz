# Нұрасыл: сеть, курсы валют, WorkManager, профиль

Журнал работы. Обновляется в **каждом** Pull Request. Его читают ИИ-помощники всей команды, поэтому пишем кратко и понятно.
Полное задание и шаги: [PROMPT.md](PROMPT.md). Правила команды: [TEAM.md](../../TEAM.md).

## Прогресс

- [x] Шаг 1: DTO и Retrofit
- [x] Шаг 2: Хранение курсов
- [x] Шаг 3: Retry
- [ ] Шаг 4: Репозиторий
- [ ] Шаг 5: RatesViewModel
- [ ] Шаг 6: Экран курсов
- [ ] Шаг 7: CurrencyPicker и конвертер
- [ ] Шаг 8: Настройки и профиль
- [ ] Шаг 9: WorkManager

## Что уже можно использовать другим

- `data/remote/dto/RatesResponseDto.kt` — JSON-модель ответа `open.er-api.com` (`result`, `baseCode`, `timeLastUpdateUnix`, `rates`).
- `data/remote/RatesApi.kt` — `suspend fun getLatest(): RatesResponseDto` (`@GET("v6/latest/USD")`).
- `di/NetworkModule.kt` — `createOkHttpClient(isDebug)`, `createRetrofit(...)`, `createRatesApi(...)` (таймаут 10 с, logging `BODY` в debug / `NONE` в release).
- `data/local/entity/RateEntity.kt` — таблица Room `rates` (`@PrimaryKey code: String`, `perUsd: Double`, `updatedAtMillis: Long`).
- `data/local/dao/RateDao.kt` — `observeAll(): Flow<List<RateEntity>>`, `suspend fun upsertAll(rates: List<RateEntity>)`.
- `data/mapper/RateMappers.kt` — `RatesResponseDto.toEntities(...)`, `RateEntity.toDomain()`, `CurrencyRate.toEntity()`, `List<RateEntity>.toDomain()`.
- `util/Retry.kt` — `suspend fun <T> retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0, block): T` (повтор только при `IOException`, `CancellationException` пробрасывается).

## Журнал

<!-- Новая запись сверху. Шаблон:
### ГГГГ-ММ-ДД · Шаг N: название (PR #...)
- Сделал: ...
- Файлы: ...
- Другим: что теперь можно использовать или что нужно от них
- Дальше: ...
-->

### 2026-12-25 · Шаг 3: Retry (`retryWithBackoff`)
- Сделал: добавил `retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0)` в `util/Retry.kt` (повторяет только при `IOException`, `CancellationException` сразу пробрасывается) и 5 unit-тестов в `RetryTest` с виртуальным временем `runTest`.
- Файлы: `util/Retry.kt`, `test/.../util/RetryTest.kt`.
- Другим: `retryWithBackoff` можно переиспользовать для любых сетевых запросов; в шаге 4 использую его внутри `NetworkRatesRepository`.
- Дальше: шаг 4 — `NetworkRatesRepository` (offline-first, `withTimeoutOrNull` + `retryWithBackoff`, обработка ошибок `AppError`) + `RatesRepositoryTest` (после того как Бақытбек добавит `Migration(1, 2)` в `QarjyDatabase`).

### 2026-12-25 · Шаг 2: Хранение курсов (`RateEntity`, `RateDao`, `RateMappers`) (PR #3)
- Сделал: добавил `RateEntity` (таблица `rates`), `RateDao` (`observeAll`, `upsertAll` с `REPLACE`), `RateMappers` (DTO → Entity с переводом секунд в миллисекунды и фильтрацией некорректных значений → `CurrencyRate`) и 5 unit-тестов в `RateMappersTest`.
- Файлы: `data/local/entity/RateEntity.kt`, `data/local/dao/RateDao.kt`, `data/mapper/RateMappers.kt`, `test/.../data/mapper/RateMappersTest.kt`.
- Другим (Бақытбеку для `QarjyDatabase` v2): добавить `RateEntity::class` в `@Database(entities = [TransactionEntity::class, RateEntity::class], version = 2)`, метод `abstract fun rateDao(): RateDao` и `MIGRATION_1_2` с SQL `CREATE TABLE IF NOT EXISTS \`rates\` (\`code\` TEXT NOT NULL, \`perUsd\` REAL NOT NULL, \`updatedAtMillis\` INTEGER NOT NULL, PRIMARY KEY(\`code\`))` через `.addMigrations(MIGRATION_1_2)`.
- Дальше: шаг 3 — `util/Retry.kt` (`retryWithBackoff`) + `RetryTest`.

### 2026-12-25 · Шаг 1: DTO и Retrofit (PR #2)
- Сделал: добавил `RatesResponseDto` (`@SerializedName`), интерфейс `RatesApi` (`@GET("v6/latest/USD")`), `NetworkModule` (OkHttp с таймаутами 10 с, `HttpLoggingInterceptor` BODY/NONE, Retrofit + Gson) и unit-тесты `RatesNetworkTest`.
- Файлы: `data/remote/dto/RatesResponseDto.kt`, `data/remote/RatesApi.kt`, `di/NetworkModule.kt`, `test/.../data/remote/RatesNetworkTest.kt`.
- Другим: базовый сетевой слой готов (`NetworkModule.createRatesApi()`), общие файлы пока не менялись.
- Дальше: шаг 2 — `RateEntity`, `RateDao`, `RateMappers` + `RateMappersTest` (и передача списка изменений Бақытбеку для `Migration(1, 2)`).

## Использование ИИ (для PDF-отчёта)

_Заполнить в конце: какой инструмент, для каких задач, что переделал сам._
