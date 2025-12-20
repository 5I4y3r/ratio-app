INSERT INTO currencies (name, ratio, description, last_updated)
VALUES ('usd', 1, 'Base currency', NOW()),
       ('btc', 1, 'Price of one bitcoin in cents of USD', NOW()),
       ('brl', 1, 'Price of one dollar in cents of BRL', NOW()),
       ('eur', 1, 'Price of one dollar in cents of EUR', NOW()),
       ('rub', 1, 'Price of one dollar in kopecks of RUB', NOW())
ON CONFLICT (name) DO NOTHING;