# Эталон набора падений для замера (п.2.2)

Поломки: коммит `20d64eb`, откат: `7265478`.
Копия для замеров A/B (вне репозитория): `/tmp/rfr-hw09-measure/`
(`allure-results/`, `allure-report/` включая `failures.md`).

| Что сломано | Как | Ожидаемый класс |
|---|---|---|
| `MyTravelsMockTest` | `ONLY_MINE_PHOTOS = 99` | ошибка теста (проверка) |
| `MyTravelsVisualTest.Light.cardMatchesBaseline` | эталон `travels-card-paris-dark` на светлой теме | ошибка теста (скриншот) |
| `MainPageTest.preparedUserCanLogin` | `page.navigate("http://127.0.0.1:1/")` | стенд |
| `UserWithRelationsFixture.create` | `IllegalStateException("hw09 fixture break")` | ошибка теста (фикстура); одна причина у всех `@User(friends/…)` |
| `PhotoDeletionTest` | без доп. поломки — честный баг мока `deletePhoto` | известная проблема (#14) |
| empty Friends / Income / Outcome | `checkThatPeople(["nobody-hw09"])` | ошибка теста; одна причина у трёх |

Прогон: 56 тестов, 26 падений. Копия для возможного замера — `/tmp/rfr-hw09-measure/`, не живой `build/`.

⭐2 **не сдаётся**: без Claude CLI нет `usage` / `total_cost_usd` для п. 2.3–2.5.
Эталон поломок и промпты (`docs/hw09-measure-prompts.md`) — заготовка, не замена эксперимента.
