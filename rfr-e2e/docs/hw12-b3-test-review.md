# Б3. Ревью test-reviewer (jupiter/data)

## Ресурсы

| Ресурс | Владелец | Получение | Хранение | Освобождение |
|---|---|---|---|---|
| временная `country` | `CountryFixture` | `CountryExtension.beforeEach`: `put` → `create()` | Store `CountryExtension`, ключ `country-{i}` | Store → `close()` → `Country.delete()` |
| имя страны в тесте | — | `resolveParameter` → `String` | параметр теста | не ресурс |

## Вопросы ДЗ

- Владелец — `CountryFixture` в Store, не тест.
- Удаление при падении до проверки: да (`put` до `create`, `delete` через `exists`).
- Чужой список: без lock — да; с `@ResourceLock("rangiffler-api.country")` write/read сериализуются.

## Замечания

| # | Вердикт | Суть |
|---|---|---|
| 1 | подтверждено кодом, исправлено | тест звал `Country.count()` из `data.db` → вынесен в `CountryCatalog.size()` |
| 2 | неверно / вне scope | SQL в `ProfilePage` — нет |

Прогон cleanup после падения EngineTestKit не делали; гонка до/после lock подтверждена руками (9/10 → 0/10).
