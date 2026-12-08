# Б4: skill на красном прогоне

Поломки (коммит `a7e2970`, revert `268de98`):

| тест | как сломан | эталон класса |
|---|---|---|
| `MyTravelsMockTest.toggle…` | `ONLY_MINE_PHOTOS = 99` | ошибка теста |
| `FriendsTabTest.friendOffersOnlyRemove` | `requester_idd` в `sql/api/create-friendship.sql` | данные |
| `MainPageTest.preparedUserCanLogin` | `navigate http://127.0.0.1:1/` | стенд |

Отчёт: `/tmp/rfr-hw09-b4/` (`failures.md` + `allure-results`).

## Ответ агента (skill)

| тест | класс агента | совпало? |
|---|---|---|
| MainPageTest | стенд (`net::ERR_UNSAFE_PORT`) | да |
| FriendsTabTest | данные (SQL `requester_idd`) | да; файл указал `Friendship.java` вместо `sql/api/create-friendship.sql` |
| MyTravelsMockTest | баг продукта (Expected 99 / Received 4) | нет: это ошибка теста (намеренно 99) |

Вывод: skill отличил stand/data, но проверку с завышенным ожиданием принял за баг продукта —
без знания эталона поломок это ожидаемо. Для PR: эталон + ответ + расхождение выше.
