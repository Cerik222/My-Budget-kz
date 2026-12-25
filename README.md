# My Budget kz (бұрынғы QarjyFlow)

Мультивалютный учёт личных финансов (Android, Kotlin, Jetpack Compose). Групповой проект, тема №1:
доходы и расходы хранятся в Room, курсы валют приходят из API (open.er-api.com), аналитика по категориям (`groupingBy`).

**Сейчас это базовая версия (каркас).** Приложение запускается, внизу 4 вкладки, но экраны пустые.
Команда наполняет их постепенно, маленькими шагами. Кто что делает, написано в [TEAM.md](TEAM.md).

## Команда

| Участник | Часть проекта | Промпт | Журнал работы |
|---|---|---|---|
| Бақытбек | База данных (Room), главный экран, добавление операции | [PROMPT](team/bakytbek/PROMPT.md) | [README](team/bakytbek/README.md) |
| Нұрасыл | Сеть (Retrofit), курсы валют, WorkManager, профиль и настройки | [PROMPT](team/nurasyl/PROMPT.md) | [README](team/nurasyl/README.md) |
| Нұрдаулет | Общий UI (тема, навигация, состояния), аналитика, качество и релиз | [PROMPT](team/nurdaulet/PROMPT.md) | [README](team/nurdaulet/README.md) |

## Стек

Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM (ViewModel + StateFlow + Repository),
Coroutines/Flow, Room, Retrofit + OkHttp + Gson, WorkManager, ручной DI (`AppContainer`), JUnit + kotlinx-coroutines-test, LeakCanary, R8.

## Структура

```
kz.qarjyflow
├── QarjyApp.kt, MainActivity.kt
├── di/AppContainer.kt          – общие зависимости (ручной DI)
├── domain/model/               – общие модели: Transaction, Category, CurrencyRate, AppError ...
├── data/repository/            – интерфейсы репозиториев (договорённость между участниками)
├── data/stub/                  – ВРЕМЕННЫЕ реализации, чтобы приложение работало с первого дня
└── ui/                         – home + add (Бақытбек), rates + profile (Нұрасыл), analytics + theme/navigation/components (Нұрдаулет)
```

## Запуск

1. Android Studio → File → Open → папка проекта, дождаться Gradle Sync.
2. Выбрать эмулятор или телефон, нажать ▶ Run.
3. Тесты: `./gradlew testDebugUnitTest` (или правый клик на `app/src/test` → Run Tests).
