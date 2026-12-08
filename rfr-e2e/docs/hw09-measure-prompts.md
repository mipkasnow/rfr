# Промпты для замера ⭐2 (цена failures.md в токенах)

Одинаковые файлы: `/tmp/rfr-hw09-measure/`. Эталон классов — `docs/hw09-failure-set.md`.

## Статус

⭐2 **не сдаётся**: для п. 2.3–2.5 нужны три запуска A и три запуска B с
`usage` / `total_cost_usd` из `claude -p … --output-format json`. Claude CLI
в окружении сдачи нет и не планируется; Cursor этот учёт не даёт. Промпты ниже
оставлены только как заготовка, эксперимент и таблица стоимости в PR не входят.

## Вариант A (skill + failures.md)

```text
Разбери падения последнего прогона. Следуй skill rfr-failure-analysis
(.claude/skills/rfr-failure-analysis/SKILL.md). Вход: /tmp/rfr-hw09-measure/allure-report/failures.md
```

## Вариант B (только allure-results)

```text
Разбери падения последнего прогона. Вход: каталог /tmp/rfr-hw09-measure/allure-results
со всеми JSON Allure. Skill не использовать.
```

Расход: `claude -p "…" --output-format json` → `usage`, `total_cost_usd`, либо `/cost`.
