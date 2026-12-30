## Неочевидное

- Настройки тестов — `TestConfig`: `-Drfr.<ключ>` → `RFR_<КЛЮЧ>` → значение по умолчанию. Ключи — в `rfr-e2e/README.md`.
- Page Objects — skill `rfr-page-objects`.
- Без комментариев и Javadoc. Вход в браузере через API: параметр `@ApiLogin @User TestUser` — `ApiLoginExtension` перед тестом входит этим пользователем в основной контекст, вторая сессия `@Session @User UserSession` входит так же. Оба используют `TokenLogin` из `session`: токены `OAuthClient` в localStorage фронта. Тест потом открывает нужную страницу (`new PeoplePage(page).open()`). Через UI входят только тесты самого входа и тесты, где основной контекст входит связанным пользователем (`alice.user().friends().getFirst()`). Page Objects и тесты токены в localStorage не подставляют.
- Проход через Playwright MCP — не запуск теста. Подтверждение — `./gradlew :rfr-e2e:e2e --tests '<Тест>'`.
- Тесты с браузером помечены `@Tag("ui")`, тесты HTTP API без браузера — `@ApiTest` (тег `api`), иначе задача `e2e` их не запустит. Только API-тесты запускает `./gradlew :rfr-e2e:apiTest`.
- Данные создаёт и удаляет `@User` → `UserExtension` → `UserFixture`. Широких `DELETE`/`TRUNCATE` нет.
- Структура пакетов — `rfr-e2e/README.md`, раздел «Архитектура». `jupiter` собирает объекты из `config`, `stand`, `data`, `session`, `network`, `visual`, `http`, `auth`.
- Второй пользователь в браузере — параметр `@Session @User UserSession` (или `@Session GuestSession` для гостя): `SessionExtension` открывает отдельный `BrowserContext`, `UserSessionFixture` входит через API (токены `OAuthClient` в localStorage фронта), контекст закрывается после теста; `@Session(useStubs = true)` даёт сессии свои `GqlStubs` в `stubs()`, а параметр `GqlStubs` теста — только стабы основного контекста, и он может быть один; пользователя создаёт `UserExtension`. Контексты в тестах не создаются.
- Тексты уведомлений и подписи, которые тест передаёт в Page Object, — значения `enum` (`Notification`, `PeopleTab`, `PeopleAction`), а не строковые литералы; уведомления проверяет `Snackbar`.
