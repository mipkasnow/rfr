## Неочевидное

- Регистрация пишет только в `rangiffler-auth`. Профиль API появляется при первом `Query.user`.
- `POST /register` требует CSRF той же сессии: сначала `GET /register`. Успех — 201, ошибка валидации или занятый username — 400.
- `GET /login` без сохранённого OAuth-запроса уводит на фронтенд. Вход начинается с `/oauth2/authorize` или кнопки Login.
- Ключ подписи RSA, consent и сессии живут в памяти. После перезапуска все выданные токены невалидны.
- OAuth-авторизации хранятся в таблице `oauth2_authorization` (`JdbcOAuth2AuthorizationService`): in-memory хранилище не выдерживает параллельных `POST /oauth2/token`.
- Публичный клиент `client` без секрета, refresh token не выдаётся.
- Любое изменение модуля поднимает минорную версию в `build.gradle` один раз на pull request, относительно точки ответвления от `master` (`version = 'X.Y.Z'` → `'X.(Y+1).0'`). Это проверяет хук `Stop` `.claude/hooks/version-bump.sh`, подробности — раздел «Версия» в `README.md`.
