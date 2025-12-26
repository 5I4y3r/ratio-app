INSERT INTO currencies (name, price, description, unit_description, last_updated)
VALUES ('usd', 1, 'Base currency', 'USD', NOW()),
       ('btc', 1, 'Price of one bitcoin in USD', 'bitcoins', NOW()),
       ('brl', 1, 'Price of one BRL in USD', 'BRL', NOW()),
       ('eur', 1, 'Price of one EUR in USD', 'EUR', NOW()),
       ('rub', 1, 'Price of one RUB in USD', 'RUB', NOW()),
       ('xau', 1, 'Price of one gram of 24k gold in USD', 'grams of 24k gold', NOW())
ON CONFLICT (name) DO NOTHING;