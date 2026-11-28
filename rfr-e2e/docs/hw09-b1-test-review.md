# test-reviewer: AllureSessionFixture (Б1)

Вопросы ДЗ и ответы ревьюера:

1. **Владелец** — Store `SessionExtension` держит корень `AllureSessionFixture`;
   декоратор владеет `origin`; `BrowserContext`/stubs — у Guest/UserSessionFixture.
2. **Падение входа** — before «Открыть сессию …» с ошибкой; тело теста не стартует;
   Store всё равно вызывает after «Закрыть сессию …» (`put` до `create()`).
3. **Чужой тест** — нет: `AllureJunitPlatform.scopeKey(uniqueId)`.

Подтверждённых замечаний нет. Прогон: `SessionExtensionTest`,
`FriendshipActionsTest`, `MainPageTest`, `RegistrationTest` — зелёные.
