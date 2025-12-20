INSERT INTO currencies (name, ratio, description, last_updated)
VALUES ('usd', 1, 'Cents of USD are the base currency', NOW()),
       ('btc', 1, 'Price of one bitcoin in cents of USD', NOW()),
       ('brl', 1, 'Cents of BRL correspondig to 1 USD', NOW())
ON CONFLICT (name) DO NOTHING;