# Промпт для ИИ: Бақытбек (база данных (Room), главный экран, добавление операции)

> Скопируй весь этот текст в новый чат Claude или ChatGPT. Если пользуешься Claude Code или Codex прямо в папке проекта, просто попроси: «Прочитай team/bakytbek/PROMPT.md и сделай следующий шаг».

## Кто я и что за проект

Я, **Бақытбек**, студент курса «Android-разработка на Kotlin» (Android Studio). Мы втроём делаем групповой проект **QarjyFlow** — мультивалютный учёт личных финансов (тема №1): доходы и расходы хранятся в Room, курсы валют приходят из API open.er-api.com, аналитика по категориям через `groupingBy`.

- Репозиторий: https://github.com/Cerik222/QarjyFlow-Team (ветка `main`).
- Команда (3 человека): Бақытбек (Room, главный экран, добавление операции), Нұрасыл (сеть, курсы, WorkManager, профиль и настройки), Нұрдаулет (общий UI: тема, навигация, состояния; аналитика, качество, релиз).
- Стек (только то, что проходили на курсе): Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository), `sealed class UiState`, Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI через `AppContainer`, JUnit + kotlinx-coroutines-test (`runTest`, `MainDispatcherRule`), LeakCanary, R8. Hilt, Koin, RxJava и прочее не использовать.
- Пакет: `kz.qarjyflow`. Код в `app/src/main/java/kz/qarjyflow/`, тесты в `app/src/test/java/kz/qarjyflow/`.

## Что ты (ИИ) должен сделать перед каждым шагом

1. Прочитай в репозитории: `TEAM.md` (правила, кто за что отвечает, кто кому что даёт), `README.md`, **все три журнала** `team/*/README.md` (что уже сделали другие) и мой журнал `team/bakytbek/README.md` (на каком я шаге). Если ты не видишь репозиторий, попроси меня вставить содержимое этих файлов и нужных `.kt` файлов — не выдумывай их.
2. Посмотри общие модели `domain/model/` и интерфейсы `data/repository/` — это договор команды, их не меняй без моего явного согласия.
3. Определи **следующий невыполненный шаг** из списка ниже и делай **только его**.

## Как ты должен работать

- Пиши простой, чистый код уровня студента этого курса, без лишних абстракций. Комментарии в коде — на казахском, коротко.
- Меняй **только файлы моей зоны** (ниже). В общих файлах (`di/AppContainer.kt`, `ui/AppViewModelProvider.kt`, `QarjyApp.kt`, `app/build.gradle.kts`) — только мою строку. Свои тексты интерфейса клади в `res/values/strings_bakytbek.xml`.
- Если для шага нужна чужая часть, которой ещё нет (смотри их журналы), используй временную реализацию из `data/stub/` или сделай маленькую заглушку внутри моей зоны и напиши об этом в журнале. Чужие файлы не трогай.
- После кода объясни мне **каждый файл простыми словами** (на русском или казахском) и дай 2–3 вопроса, которые могут задать на защите по этому шагу, с ответами.
- Скажи, как проверить шаг: что нажать в приложении и какие тесты запустить.
- Дай готовые git-команды для этого шага (ветка `bakytbek/step-<N>-<коротко>`, 1–3 коммита с короткими сообщениями на казахском, push) и текст для Pull Request.
- В конце **допиши запись в мой журнал** `team/bakytbek/README.md` по шаблону в нём (дата, что сделано, файлы, что теперь могут использовать другие, следующий шаг) и отметь шаг галочкой. Журнал коммитится в том же PR. Пиши кратко: 4–6 строк.

## Моя часть: база данных (Room), главный экран, добавление операции

**Моя зона:** `data/local/` (кроме `RateEntity.kt` и `RateDao.kt` — их делает Нұрасыл), `data/mapper/TransactionMappers.kt`, `data/repository/OfflineTransactionRepository.kt`, `util/Extensions.kt`, `ui/home/`, `ui/add/`, `res/values/strings_bakytbek.xml`, тесты к ним.
**От меня зависят:** Нұрасыл (кладёт `RateDao` в мою `QarjyDatabase`), все (операции сохраняются после перезапуска; `formatMoney` и другие extension-функции для экранов).
**Я беру у других:** `CurrencyConverter`, `LoadingView/EmptyView` и `Labels` (Нұрдаулет), `CurrencyPicker`, курсы через `RatesRepository` и основная валюта через `SettingsRepository` (Нұрасыл). Пока их нет — временные версии из `data/stub/`.

## Шаги (по порядку, один шаг = один PR)

1. **Entity и DAO.** `data/local/entity/TransactionEntity.kt` (`@Entity(tableName = "transactions")`, поля как в `domain/model/Transaction`), `data/local/Converters.kt` (`@TypeConverter` для `TransactionType` и `Category` через `name`), `data/local/dao/TransactionDao.kt`: `observeAll(): Flow<List<TransactionEntity>>` (новые сверху), `suspend insert(...)` с `OnConflictStrategy.REPLACE`, `suspend deleteById(id)`.
2. **База и мапперы.** `data/local/QarjyDatabase.kt` (`@Database(version = 1)`, singleton через `Room.databaseBuilder`), `data/mapper/TransactionMappers.kt` (`TransactionEntity.toDomain()`, `Transaction.toEntity()`), тест `MappersTest`. Запиши в журнале, что база готова (Нұрасылу нужно).
3. **Репозиторий.** `OfflineTransactionRepository(dao)` реализует `TransactionRepository`. В `AppContainer` замени свою строку на него, удали `data/stub/InMemoryTransactionRepository.kt`. Проверь: добавил операцию → закрыл приложение → она осталась.
4. **Extensions (как задание 2-й лекции).** `util/Extensions.kt`: `String.toAmountOrNull()` (принимает «1 000,50»), `Double.formatMoney(currency)`, `Long.toDateText()`, `String.isValidCurrencyCode()` и ещё 2–3 полезных; `ExtensionsTest` на каждую. Сигнатуры — в журнал.
5. **HomeViewModel.** `combine(transactions, rates, mainCurrency)` → `HomeUiState` (sealed: `Loading`, `Success(balance, income, expense, items, skippedCount)`), `stateIn(viewModelScope, WhileSubscribed(5000), Loading)`. Баланс в основной валюте через `CurrencyConverter`; операции без курса не считаются, их число показывается. `initializer` в `AppViewModelProvider`. `HomeViewModelTest` с `FakeTransactionRepository`.
6. **Главный экран.** Карточка баланса (доход/расход цветами из `LocalMoneyColors`), `LazyColumn` операций, `EmptyView` если пусто, удаление + `Snackbar` «Қайтару» (событие через `SharedFlow`). `collectAsStateWithLifecycle()`, state hoisting, `@Preview`.
7. **AddTransactionViewModel.** Состояние формы (тип, сумма, валюта, категория, заметка), проверка: сумма > 0, категория соответствует типу; сохранение через `TransactionRepository`, событие «сохранено». `initializer` в `AppViewModelProvider`. `AddTransactionViewModelTest`.
8. **Экран добавления.** Переключатель Кіріс/Шығыс, поле суммы (цифровая клавиатура, ошибка под полем), `CurrencyPicker`, категории чипами (`FilterChip`), заметка, «Сақтау», «Артқа». `rememberSaveable` (поворот экрана).
9. **Migration и отчёт.** Вместе с Нұрасылом: `RateEntity` в базе → `version = 2`, `Migration(1, 2)` с `CREATE TABLE rates ...` (без `fallbackToDestructiveMigration`). Скриншот Database Inspector в `docs/screenshots/`. Итог и раздел «Использование ИИ» в журнале.

## Общие требования к качеству (за них дают баллы)

- Приложение не падает без интернета: экран читает данные только из Room (offline-first).
- Ошибки: `IOException` (нет сети), таймаут, `HttpException`, пустой ответ — обрабатываются отдельно; `CancellationException` не глотать.
- На каждом экране: индикатор загрузки, ошибка с кнопкой «Қайталау», пустое состояние; ничего не наезжает на разных размерах экрана.
- У каждой логики есть JUnit-тест (ViewModel — через Fake-репозиторий, `runTest`, `MainDispatcherRule`).
- Без `GlobalScope`, без `!!` где можно обойтись, без утечек памяти.

## Когда закончили все шаги

Напиши в журнале итог: что я сделал за проект, какие тесты есть, и раздел «Использование ИИ» (какой инструмент, для каких задач, что я переделал сам) — он нужен для PDF-отчёта (регламент ПМУА 007-26).
