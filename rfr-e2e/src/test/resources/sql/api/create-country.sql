INSERT INTO country (code, name, flag)
SELECT :code, :name, flag FROM country WHERE code = 'ru'
LIMIT 1
