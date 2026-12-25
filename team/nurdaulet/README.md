# Нұрдаулет: общий UI, аналитика, качество и релиз

Журнал работы. Обновляется в **каждом** Pull Request. Его читают ИИ-помощники всей команды, поэтому пишем кратко и понятно.
Полное задание и шаги: [PROMPT.md](PROMPT.md). Правила команды: [TEAM.md](../../TEAM.md).

## Прогресс

- [x] Шаг 1: CurrencyConverter
- [ ] Шаг 2: Компоненты состояний и подписи
- [ ] Шаг 3: Analytics
- [ ] Шаг 4: AnalyticsViewModel
- [ ] Шаг 5: Экран аналитики
- [ ] Шаг 6: Графики
- [ ] Шаг 7: Советы
- [ ] Шаг 8: Тема и навигация
- [ ] Шаг 9: Качество, релиз, отчёт

## Что уже можно использовать другим

- `CurrencyConverter.convert(amount: Double, from: String, to: String, rates: Map<String, Double>): Double?` (`domain/CurrencyConverter.kt`): перевод через USD, `null` если курса нет.
- `CurrencyConverter.ratesMap(rates: List<CurrencyRate>): Map<String, Double>`: список из `RatesRepository` → Map для `convert`.

## Журнал

<!-- Новая запись сверху. Шаблон:
### ГГГГ-ММ-ДД · Шаг N: название (PR #...)
- Сделал: ...
- Файлы: ...
- Другим: что теперь можно использовать или что нужно от них
- Дальше: ...
-->

### 2026-12-24 · Шаг 1: CurrencyConverter
- Сделал: конвертер валют через USD и функцию `ratesMap`, 5 JUnit-тестов.
- Файлы: `domain/CurrencyConverter.kt`, `test/.../domain/CurrencyConverterTest.kt`.
- Другим: Бақытбек может считать баланс, Нұрасыл — делать конвертер (сигнатуры выше).
- Дальше: шаг 2, `StateViews` (Loading/Error/Empty) и `Labels`.

## Использование ИИ (для PDF-отчёта)

_Заполнить в конце: какой инструмент, для каких задач, что переделал сам._
