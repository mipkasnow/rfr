# Б1. Static Page / Locator под параллельным запуском

## Таблица

| Модель | Потоки | Прогонов | Падений | Текст ошибки |
|---|---|---|---|---|
| static `Page` (`SharedPage`) | 1 | 1 | 0 | — |
| static `Page` | 4 | 15 | 5 прогонов | `TargetClosedError: Target page, context or browser has been closed` на `LandingPage.open`; `Object doesn't exist: request@…` на `navigate` |
| static `Locator` (`PeoplePage.tablePanel`) | 1 | 2 | ~7/13 тестов | `TargetClosedError`; `Inner 'has' locator must belong to the same frame` |
| static `Locator` | 4 | 5 | все 5, ~7 failed | то же |

Коммиты: `615b226` / revert `ca61389` (Page); `76b4b08` / revert `f171059` (Locator).

## Разбор

**Static Page.** Классы `FriendsTabTest`, `IncomeInvitationsTabTest`, `ProfileTest` пишут `Page` в общее поле и дальше берут только его. В 4 потока один тест перезаписывает поле или закрывает контекст, пока другой ещё навигирует — отсюда `TargetClosed` / `Object doesn't exist`. В 1 поток гонки нет: поле не делят.

**Static Locator.** `TABPANEL` кэшируется при первом `PeoplePage` и больше не обновляется. Следующий тест создаёт новый `Page`, но таблица остаётся привязанной к закрытому frame — падает уже в 1 поток. `filter(has: page.getByText…)` смешивает локаторы разных page → `Inner 'has' locator must belong to the same frame`.

## Ответы

- **Почему в 1 поток static Page зелёный?** Один поток, классы/методы не делят поле одновременно; каждый тест успевает дописать свою `Page` до чужой записи.
- **Почему `mode.default=same_thread` не спасает?** Он сериализует методы *одного* класса. Классы с `mode.classes.default=concurrent` всё равно идут параллельно и делят `static`.
- **Почему static Locator опаснее?** Живёт дольше одного теста и одного класса в JVM: ломает уже последовательный прогон People. Даже без падения можно читать чужую таблицу (ложнозелёный), пока первая page ещё открыта.

## Ложнозелёный

При static Page часть тестов в упавшем прогоне остаётся зелёной, пока соседний класс уже ходит по той же `SharedPage` или закрывает её. Прямой трейс «проверка чужого username» в этих прогонах не пойман: доминировали `TargetClosed`. Косвенно: при static Locator один тест People в прогоне зелёный (первый инициализатор `tablePanel`), остальные красные на том же static — последующие проверки идут не в свой frame.
