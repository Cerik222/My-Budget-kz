# Командная работа над QarjyFlow

Этот файл читают все участники и их ИИ-помощники (Claude, ChatGPT) **перед каждым шагом**.

> **До защиты 3 дня: действует сжатый план [PLAN.md](PLAN.md) (25–27 декабря).** Зоны ответственности ниже остаются те же.

## 1. Главные правила

1. **Маленькие шаги.** Один шаг = одна ветка = один Pull Request (1–3 коммита). Примерно 2 шага в неделю, 4 недели. Не заливать всё за один день: преподаватель смотрит на регулярные коммиты с вашего личного аккаунта за последние 3–4 недели.
2. **Только свои файлы.** Каждый меняет файлы своей зоны (таблица ниже). Общие файлы трогаем точечно: только свою строку.
3. **Строки (strings) раздельно.** Свои тексты пишите в свой файл: `res/values/strings_bakytbek.xml`, `strings_nurasyl.xml`, `strings_nurdaulet.xml`. Так не будет конфликтов в одном `strings.xml`.
4. **Журнал обязателен.** В каждом PR допишите короткую запись в свой `team/<имя>/README.md`: что сделал, какие файлы, что теперь могут использовать другие, что дальше. По этим журналам ИИ-помощники других участников понимают, что уже готово.
5. **Понимать свой код.** На защите спросят про ваш код (StateFlow, DAO, Retrofit) и 2 теоретических вопроса. Код, который ИИ написал и вы не переработали, оценивается ниже (максимум 34 из 40). Просите ИИ объяснять каждую строку.
6. **Интерфейсы в `data/repository/` и модели в `domain/model/` — это договор.** Менять их можно, только предупредив команду (в группе + запись в журнале).

## 2. Кто за что отвечает

Команда из трёх человек. Часть Амины (она вышла из группы) поделена между всеми: Бақытбек взял добавление операции и Extensions, Нұрасыл взял выбор валюты, настройки и профиль, Нұрдаулет взял тему, навигацию и общие компоненты состояний.

| Участник | Папки и файлы (зона) | Баллы, на которые работает |
|---|---|---|
| **Бақытбек** | `data/local/` (Room: Entity, DAO, Database, Converters, Migration; кроме `RateEntity`/`RateDao`), `data/mapper/TransactionMappers.kt`, `data/repository/OfflineTransactionRepository.kt`, `util/Extensions.kt`, `ui/home/`, `ui/add/` | Room, offline-first, главный экран, добавление операции и валидация |
| **Нұрасыл** | `data/remote/` (Retrofit, DTO), `di/NetworkModule.kt`, `data/local/entity/RateEntity.kt`, `data/local/dao/RateDao.kt`, `data/mapper/RateMappers.kt`, `data/repository/NetworkRatesRepository.kt`, `data/repository/PrefsSettingsRepository.kt`, `util/Retry.kt`, `worker/`, `ui/rates/`, `ui/profile/`, `ui/components/CurrencyPicker.kt` | Retrofit, обработка ошибок, таймауты, WorkManager, настройки |
| **Нұрдаулет** | `domain/CurrencyConverter.kt`, `domain/Analytics.kt`, `domain/MonthlyStats.kt`, `domain/Insights.kt`, `ui/theme/`, `ui/navigation/`, `ui/components/` (кроме `CurrencyPicker.kt`), `ui/analytics/`, `docs/` | Общий UI (Loading/Error/Empty, тема, навигация), аналитика (`groupingBy`), LeakCanary/Profiler, R8, PDF-отчёт |

**Общие файлы** (только своя строка): `di/AppContainer.kt`, `ui/AppViewModelProvider.kt`, `QarjyApp.kt`, `app/build.gradle.kts`, `proguard-rules.pro`.

## 3. Кто кому что даёт (взаимная связь)

```
Нұрдаулет ── CurrencyConverter ──────────────────────▶ Бақытбек (баланс), Нұрасыл (конвертер), аналитика
Нұрдаулет ── LoadingView / ErrorView / EmptyView, Labels ──▶ все экраны
Нұрасыл ──── CurrencyPicker ─────────────────────────▶ Бақытбек (добавление операции), профиль, конвертер
Бақытбек ─── Extensions (formatMoney, toAmountOrNull) ─▶ все экраны
Бақытбек ─── QarjyDatabase ──▶ Нұрасыл кладёт туда RateDao (Migration 1→2 делают вместе)
Нұрасыл ──── NetworkRatesRepository (настоящие курсы) ──▶ баланс и аналитика пересчитываются сами
Нұрасыл ──── PrefsSettingsRepository (основная валюта, имя) ──▶ главный экран и аналитика
Бақытбек ─── OfflineTransactionRepository (Room) ──▶ операции сохраняются после перезапуска
```

Пока чужая часть не готова, работайте с временными реализациями из `data/stub/`: приложение уже работает на них. Поэтому никто никого не ждёт: интерфейс один, реализацию просто меняют в `AppContainer`.

**Первыми делаем то, что нужно другим:** Нұрдаулет — `CurrencyConverter` и `StateViews`, Бақытбек — `QarjyDatabase`, Нұрасыл — DTO и `RatesApi`.

## 4. План по неделям

| Неделя | Бақытбек | Нұрасыл | Нұрдаулет |
|---|---|---|---|
| 1 | Шаги 1–2: Entity, DAO, Database, мапперы | Шаги 1–2: DTO, Retrofit, RateEntity/RateDao | Шаги 1–2: CurrencyConverter, StateViews + Labels |
| 2 | Шаги 3–4: OfflineTransactionRepository, Extensions | Шаги 3–4: retry, NetworkRatesRepository | Шаги 3–4: Analytics, AnalyticsViewModel |
| 3 | Шаги 5–7: HomeViewModel, главный экран, AddTransactionViewModel | Шаги 5–7: RatesViewModel, экран курсов, CurrencyPicker + конвертер | Шаги 5–7: экран аналитики, графики, советы |
| 4 | Шаги 8–9: экран добавления, Migration, отчёт | Шаги 8–9: настройки + профиль, WorkManager | Шаги 8–9: тема и навигация, качество + R8 + PDF-отчёт |

## 5. Как работать с Git (одинаково для всех)

Один раз:
```bash
git clone https://github.com/Cerik222/QarjyFlow-Team.git
cd QarjyFlow-Team
git config user.name "Имя Фамилия"
git config user.email "почта-от-вашего-GitHub"
```

На каждый шаг:
```bash
git checkout main
git pull                                   # забрать то, что сделали другие
git checkout -b <имя>/step-<N>-<коротко>   # пример: nurasyl/step-1-retrofit
# ... работаете, проверяете в Android Studio (▶ Run и тесты) ...
git add .
git commit -m "Бағам: Retrofit API және DTO"   # коротко, по делу
git push -u origin <имя>/step-<N>-<коротко>
```
Потом на GitHub: **Compare & pull request** → описание (что сделано, как проверить) → Create. Владелец репозитория (Cerik222) проверяет и сливает в `main`.
Если в PR конфликт — `git pull origin main` в своей ветке, исправить конфликт только в своих строках, снова `push`.

## 6. Обработка ошибок и состояния (общий стиль)

- Экран получает `StateFlow<UiState>`; `UiState` — `sealed class` (Loading / Success / Error или похожее).
- Ошибки сети превращаются в `AppError` (`NO_INTERNET`, `TIMEOUT`, `SERVER`, `EMPTY_RESPONSE`), а текст для пользователя берётся из `Labels.kt` (Нұрдаулет).
- На каждом экране: индикатор загрузки, сообщение об ошибке с кнопкой «Қайталау», состояние пустого списка.
- `CancellationException` не глотать. `GlobalScope` не использовать — только `viewModelScope`.
- Комментарии в коде — на казахском, коротко и по делу.
