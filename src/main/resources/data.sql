INSERT INTO currencies (name, price, description, last_updated)
VALUES ('usd', 1, 'Base currency', NOW()),
       ('btc', 1, 'Price of one bitcoin in USD', NOW()),
       ('brl', 1, 'Price of one dollar in BRL', NOW()),
       ('eur', 1, 'Price of one dollar in EUR', NOW()),
       ('rub', 1, 'Price of one dollar in RUB', NOW()),
       ('xau', 1, 'Price of one gram of 24k gold in USD', NOW())
ON CONFLICT (name) DO NOTHING;