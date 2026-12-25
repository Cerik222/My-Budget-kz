# Нұрасыл: сеть, курсы валют, WorkManager, профиль

Журнал работы. Обновляется в **каждом** Pull Request. Его читают ИИ-помощники всей команды, поэтому пишем кратко и понятно.
Полное задание и шаги: [PROMPT.md](PROMPT.md). Правила команды: [TEAM.md](../../TEAM.md).

## Прогресс

- [x] Шаг 1: DTO и Retrofit
- [ ] Шаг 2: Хранение курсов
- [ ] Шаг 3: Retry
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

## Журнал

<!-- Новая запись сверху. Шаблон:
### ГГГГ-ММ-ДД · Шаг N: название (PR #...)
- Сделал: ...
- Файлы: ...
- Другим: что теперь можно использовать или что нужно от них
- Дальше: ...
-->

### 2026-12-25 · Шаг 1: DTO и Retrofit
- Сделал: добавил `RatesResponseDto` (`@SerializedName`), интерфейс `RatesApi` (`@GET("v6/latest/USD")`), `NetworkModule` (OkHttp с таймаутами 10 с, `HttpLoggingInterceptor` BODY/NONE, Retrofit + Gson) и unit-тесты `RatesNetworkTest`.
- Файлы: `data/remote/dto/RatesResponseDto.kt`, `data/remote/RatesApi.kt`, `di/NetworkModule.kt`, `test/.../data/remote/RatesNetworkTest.kt`.
- Другим: базовый сетевой слой готов (`NetworkModule.createRatesApi()`), общие файлы пока не менялись.
- Дальше: шаг 2 — `RateEntity`, `RateDao`, `RateMappers` + `RateMappersTest` (и передача списка изменений Бақытбеку для `Migration(1, 2)`).

## Использование ИИ (для PDF-отчёта)

_Заполнить в конце: какой инструмент, для каких задач, что переделал сам._
