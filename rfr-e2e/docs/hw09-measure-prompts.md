# Промпты для замера ⭐2 (цена failures.md в токенах)

Одинаковые файлы: `/tmp/rfr-hw09-measure/`. Эталон классов — `docs/hw09-failure-set.md`.

## Статус

Замеры A/B **не выполнялись**: сдача шла в Cursor, где нет удобного учёта
токенов/`total_cost_usd` как у `claude -p … --output-format json` или `/cost`.
Функционал для замера сохранён (skill, эталон поломок, копия отчёта вне
репозитория при наличии `/tmp/rfr-hw09-measure/`), таблицу стоимости в PR
не прилагаем.

Ниже — промпты, если повторять замер вне Cursor.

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
