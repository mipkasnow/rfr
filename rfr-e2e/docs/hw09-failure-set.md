# Эталон набора падений для замера (п.2.2)

Поломки одним коммитом, затем `git revert`. Копия `allure-results` и отчёта —
вне репозитория: `/tmp/rfr-hw09-measure/`.

| Что сломано | Как | Ожидаемый класс |
|---|---|---|
| `MyTravelsMockTest` | `ONLY_MINE_PHOTOS = 99` | ошибка теста (проверка) |
| `MyTravelsVisualTest.Light.cardMatchesBaseline` | эталон `travels-card-paris-dark` на светлой теме | ошибка теста (скриншот) |
| `MainPageTest.preparedUserCanLogin` | `page.navigate("http://127.0.0.1:1/")` | стенд |
| `UserWithRelationsFixture.create` | `IllegalStateException("hw09 fixture break")` после `origin.create()` | ошибка теста (фикстура); одна причина у всех `@User(friends/…)` |
| `PhotoDeletionTest` | без доп. поломки — честный баг мока `deletePhoto` | известная проблема (#14) |
| `FriendsTabTest` / `IncomeInvitationsTabTest` / `OutcomeInvitationsTabTest` empty | `checkThatPeople(["nobody-hw09"])` вместо empty | ошибка теста; одна причина у трёх |

Прогон: `./gradlew e2e` затем `./gradlew :rfr-e2e:allureReport`.
