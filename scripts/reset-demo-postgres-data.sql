-- Reset and seed demo data for the B2B Order Automation System.
-- The script intentionally preserves auth_db.users and auth_db.roles.
-- Run with psql against the local PostgreSQL container.

\connect auth_db

SELECT id AS sales_user_id FROM users WHERE username = 'sales'
\gset

SELECT id AS approver_user_id FROM users WHERE username = 'director'
\gset

\connect catalog_db

TRUNCATE TABLE products RESTART IDENTITY CASCADE;
TRUNCATE TABLE categories RESTART IDENTITY CASCADE;

INSERT INTO categories (id, name, description, is_active, created_at, updated_at)
VALUES
    (1, 'Office Equipment', 'Equipment for office automation and everyday business work.', true, now(), now()),
    (2, 'Software Licenses', 'Subscription-based software products for small companies.', true, now(), now()),
    (3, 'Implementation Services', 'Configuration, onboarding and support services.', true, now(), now());

INSERT INTO products (id, sku, name, description, category_id, unit_price, currency, is_active, created_at, updated_at)
VALUES
    (1, 'OFF-PRN-001', 'Business Laser Printer', 'Network-ready office printer for small teams.', 1, 249.99, 'EUR', true, now(), now()),
    (2, 'SW-CRM-010', 'CRM Starter License', 'Annual CRM license for sales teams.', 2, 39.00, 'EUR', true, now(), now()),
    (3, 'SRV-ONB-100', 'Implementation Package', 'Initial system configuration and onboarding package.', 3, 750.00, 'EUR', true, now(), now());

SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT max(id) FROM categories));
SELECT setval(pg_get_serial_sequence('products', 'id'), (SELECT max(id) FROM products));

\connect quote_db

TRUNCATE TABLE quote_status_history RESTART IDENTITY CASCADE;
TRUNCATE TABLE quote_items RESTART IDENTITY CASCADE;
TRUNCATE TABLE quotes RESTART IDENTITY CASCADE;

INSERT INTO quotes (
    id, quote_number, customer_company_name, contact_person, contact_email, contact_phone,
    address, comment, status, subtotal_amount, discount_type, discount_value, total_amount,
    valid_until, created_by, approver_comment, created_at, updated_at
)
VALUES
    (
        1, 'Q-0001', 'Baltic Office Supplies Ltd', 'Anna Berzina', 'anna@balticoffice.example', '+371 20000001',
        'Riga, Brivibas Street 10', 'Initial office equipment offer.', 'DRAFT', 499.98, 'NONE', 0.00, 499.98,
        current_date + 14, :'sales_user_id', null, now(), now()
    ),
    (
        2, 'Q-0002', 'Riga Growth Partners', 'Martins Kalnins', 'martins@growth.example', '+371 20000002',
        'Riga, Elizabetes Street 25', 'CRM subscription and onboarding proposal.', 'SUBMITTED', 1218.00, 'PERCENT', 10.00, 1096.20,
        current_date + 21, :'sales_user_id', null, now(), now()
    ),
    (
        3, 'Q-0003', 'Nordic Retail Group', 'Laura Ozolina', 'laura@nordicretail.example', '+371 20000003',
        'Riga, Dzirnavu Street 40', 'Approved CRM rollout proposal.', 'APPROVED', 1530.00, 'FIXED', 100.00, 1430.00,
        current_date + 30, :'sales_user_id', 'Approved for order creation.', now(), now()
    );

INSERT INTO quote_items (
    quote_id, product_id, product_name_snapshot, product_sku_snapshot, unit_price_snapshot,
    quantity, discount_type, discount_value, line_total_before_discount, line_total
)
VALUES
    (1, 1, 'Business Laser Printer', 'OFF-PRN-001', 249.99, 2, 'NONE', 0.00, 499.98, 499.98),
    (2, 2, 'CRM Starter License', 'SW-CRM-010', 39.00, 12, 'NONE', 0.00, 468.00, 468.00),
    (2, 3, 'Implementation Package', 'SRV-ONB-100', 750.00, 1, 'NONE', 0.00, 750.00, 750.00),
    (3, 2, 'CRM Starter License', 'SW-CRM-010', 39.00, 20, 'NONE', 0.00, 780.00, 780.00),
    (3, 3, 'Implementation Package', 'SRV-ONB-100', 750.00, 1, 'NONE', 0.00, 750.00, 750.00);

INSERT INTO quote_status_history (quote_id, old_status, new_status, changed_by, comment, changed_at)
VALUES
    (1, null, 'DRAFT', :'sales_user_id', 'Demo quote created', now()),
    (2, null, 'DRAFT', :'sales_user_id', 'Demo quote created', now() - interval '2 hours'),
    (2, 'DRAFT', 'SUBMITTED', :'sales_user_id', 'Submitted for approval', now() - interval '1 hour'),
    (3, null, 'DRAFT', :'sales_user_id', 'Demo quote created', now() - interval '3 hours'),
    (3, 'DRAFT', 'SUBMITTED', :'sales_user_id', 'Submitted for approval', now() - interval '2 hours'),
    (3, 'SUBMITTED', 'APPROVED', :'approver_user_id', 'Approved for order creation.', now() - interval '1 hour');

SELECT setval(pg_get_serial_sequence('quotes', 'id'), (SELECT max(id) FROM quotes));
SELECT setval(pg_get_serial_sequence('quote_items', 'id'), (SELECT max(id) FROM quote_items));
SELECT setval(pg_get_serial_sequence('quote_status_history', 'id'), (SELECT max(id) FROM quote_status_history));

\connect order_db

TRUNCATE TABLE order_status_history RESTART IDENTITY CASCADE;
TRUNCATE TABLE order_items RESTART IDENTITY CASCADE;
TRUNCATE TABLE orders RESTART IDENTITY CASCADE;

INSERT INTO orders (
    id, order_number, quote_id, customer_company_name, contact_person, contact_email, contact_phone,
    address, comment, status, total_amount, created_by, created_at, updated_at
)
VALUES (
    1, 'O-0001', 3, 'Nordic Retail Group', 'Laura Ozolina', 'laura@nordicretail.example', '+371 20000003',
    'Riga, Dzirnavu Street 40', 'Created from approved demo quote.', 'CREATED', 1430.00, :'sales_user_id', now(), now()
);

INSERT INTO order_items (
    order_id, product_id, product_name_snapshot, product_sku_snapshot, unit_price_snapshot,
    quantity, line_total
)
VALUES
    (1, 2, 'CRM Starter License', 'SW-CRM-010', 39.00, 20, 780.00),
    (1, 3, 'Implementation Package', 'SRV-ONB-100', 750.00, 1, 750.00);

INSERT INTO order_status_history (order_id, old_status, new_status, changed_by, comment, changed_at)
VALUES (1, null, 'CREATED', :'sales_user_id', 'Demo order created from approved quote', now());

SELECT setval(pg_get_serial_sequence('orders', 'id'), (SELECT max(id) FROM orders));
SELECT setval(pg_get_serial_sequence('order_items', 'id'), (SELECT max(id) FROM order_items));
SELECT setval(pg_get_serial_sequence('order_status_history', 'id'), (SELECT max(id) FROM order_status_history));
