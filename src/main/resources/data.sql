INSERT INTO currencies (name, price, description, last_updated)
VALUES ('usd', 1, 'Base currency', NOW()),
       ('btc', 1, 'Price of one bitcoin in USD', NOW()),
       ('brl', 1, 'Price of one BRL in USD', NOW()),
       ('eur', 1, 'Price of one EUR in USD', NOW()),
       ('rub', 1, 'Price of one RUB in USD', NOW()),
       ('xau', 1, 'Price of one gram of 24k gold in USD', NOW())
ON CONFLICT (name) DO NOTHING;