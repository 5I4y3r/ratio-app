INSERT INTO currencies (name, price, description, last_updated)
VALUES ('usd', 1, 'Base currency', NOW()),
       ('btc', 1, 'Price of one bitcoin in cents of USD', NOW()),
       ('brl', 1, 'Price of one dollar in cents of BRL', NOW()),
       ('eur', 1, 'Price of one dollar in cents of EUR', NOW()),
       ('rub', 1, 'Price of one dollar in kopecks of RUB', NOW()),
       ('xau', 1, 'Price of one gram of 24k gold in cents of USD', NOW())
ON CONFLICT (name) DO NOTHING;