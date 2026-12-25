# Бақытбек: база данных (Room), главный экран, добавление операции

Журнал работы. Обновляется в **каждом** Pull Request. Его читают ИИ-помощники всей команды, поэтому пишем кратко и понятно.
Полное задание и шаги: [PROMPT.md](PROMPT.md). Правила команды: [TEAM.md](../../TEAM.md).

## Прогресс

- [x] Шаг 1: Entity и DAO
- [x] Шаг 2: База и мапперы
- [x] Шаг 3: Репозиторий
- [x] Шаг 4: Extensions (как задание 2-й лекции)
- [x] Шаг 5: HomeViewModel
- [x] Шаг 6: Главный экран
- [x] Шаг 7: AddTransactionViewModel
- [x] Шаг 8: Экран добавления
- [ ] Шаг 9: Migration и отчёт

## Что уже можно использовать другим

- `QarjyDatabase.getInstance(context)` (`data/local/QarjyDatabase.kt`, также доступна как `AppContainer.database`): база Room v1 с таблицей `transactions` — Нұрасыл может передавать `RateEntity` и `RateDao` для совместной `Migration(1, 2)`.
- `OfflineTransactionRepository` подключён в `AppContainer.transactionRepository` — операции сохраняются в Room и не теряются после перезапуска.
- `util/Extensions.kt`:
  - `String.toAmountOrNull(): Double?` — парсит `"1 000,50"` → `1000.5`
  - `Double.formatMoney(currency: String): String` — форматирует `"15 000 ₸"`
  - `Double.formatSignedMoney(type: TransactionType, currency: String): String` — `"+15 000 ₸"` / `"-2 500 ₸"`
  - `Long.toDateText(zoneId: ZoneId = ZoneId.systemDefault()): String` — `"dd.MM.yyyy"`
  - `String.isValidCurrencyCode(): Boolean` — проверка по `Currencies.supported`
  - `String.currencySymbol(): String`, `String.cleanNote(maxLength: Int = 120): String`

## Журнал

<!-- Новая запись сверху. Шаблон:
### ГГГГ-ММ-ДД · Шаг N: название (PR #...)
- Сделал: ...
- Файлы: ...
- Другим: что теперь можно использовать или что нужно от них
- Дальше: ...
-->

### 2026-12-25 · Шаги 7–8: AddTransactionViewModel и экран добавления
- Сделал: `AddTransactionViewModel` (валидация суммы > 0, соответствие категории типу, событие `Saved`), экран `AddTransactionScreen` (Кіріс/Шығыс, цифровая клавиатура, выбор валюты, чипы категорий, заметка, прокрутка и `rememberSaveable`), регистрацию в `AppViewModelProvider`, `AddTransactionViewModelTest`.
- Файлы: `ui/add/AddTransactionViewModel.kt`, `ui/add/AddTransactionScreen.kt`, `ui/AppViewModelProvider.kt`, `res/values/strings_bakytbek.xml`, `test/.../ui/add/AddTransactionViewModelTest.kt`.
- Другим: временно используется локальный выпадающий список валют и `CategoryUiHelper`; когда Нұрасыл добавит `CurrencyPicker`, а Нұрдаулет — `Labels.kt`, их легко подставить.
- Дальше: шаг 9 — `Migration(1, 2)` с `RateEntity` Нұрасыла, скриншот Database Inspector и раздел «Использование ИИ».

### 2026-12-25 · Шаги 5–6: HomeViewModel и главный экран
- Сделал: `HomeViewModel` (`combine(transactions, rates, mainCurrency)` + `CurrencyConverter` + подсчёт `skippedCount`, удаление и восстановление через `SharedFlow`), `HomeScreen` (карточка баланса с `LocalMoneyColors`, `LazyColumn`, пустое состояние, `Snackbar` «Қайтару», `@Preview`), `HomeViewModelTest`.
- Файлы: `ui/home/HomeViewModel.kt`, `ui/home/HomeScreen.kt`, `ui/home/CategoryUiHelper.kt`, `ui/AppViewModelProvider.kt`, `test/.../ui/home/HomeViewModelTest.kt`.
- Другим: главный экран работает с реальной Room-базой и заглушками курсов/настроек; когда Нұрдаулет добавит `EmptyView` и `Labels.kt`, заменим временные заглушки.
- Дальше: шаги 7–8 — экран добавления операции.

### 2026-12-25 · Шаг 4: Extensions
- Сделал: `util/Extensions.kt` (`toAmountOrNull`, `formatMoney`, `formatSignedMoney`, `toDateText`, `isValidCurrencyCode`, `currencySymbol`, `cleanNote`) и `ExtensionsTest`.
- Файлы: `util/Extensions.kt`, `test/.../util/ExtensionsTest.kt`.
- Другим: все экраны (Нұрасыл, Нұрдаулет) могут использовать функции форматирования и парсинга (сигнатуры выше).
- Дальше: шаг 5 — `HomeViewModel`.

### 2026-12-25 · Шаги 2–3: QarjyDatabase, мапперы и OfflineTransactionRepository
- Сделал: singleton `QarjyDatabase` (version 1), `TransactionMappers` + `MappersTest`, `OfflineTransactionRepository`, заменил `InMemoryTransactionRepository` в `AppContainer` и удалил временную заглушку.
- Файлы: `data/local/QarjyDatabase.kt`, `data/mapper/TransactionMappers.kt`, `data/repository/OfflineTransactionRepository.kt`, `di/AppContainer.kt`, `test/.../data/mapper/MappersTest.kt`.
- Другим: база `QarjyDatabase` готова (`AppContainer.database`), операции сохраняются в SQLite. Нұрасыл может готовить `RateEntity` и `RateDao` для `Migration(1, 2)`.
- Дальше: шаг 4 — `util/Extensions.kt`.

### 2026-12-25 · Шаг 1: Entity и DAO
- Сделал: таблицу `transactions` (`TransactionEntity`), конвертеры enum (`Converters`), `TransactionDao` (`observeAll`, `insert`, `deleteById`) и тест `ConvertersTest`.
- Файлы: `data/local/entity/TransactionEntity.kt`, `data/local/Converters.kt`, `data/local/dao/TransactionDao.kt`, `test/.../data/local/ConvertersTest.kt`.
- Другим: сама база `QarjyDatabase` добавлена на следующем шаге.
- Дальше: шаг 2 — `QarjyDatabase` (version 1) и `TransactionMappers` + `MappersTest`.

## Использование ИИ (для PDF-отчёта)

_Заполнить в конце: какой инструмент, для каких задач, что переделал сам._
