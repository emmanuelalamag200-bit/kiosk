-- Handy queries

-- Full menu with sizes and prices
SELECT p.name, p.category, COALESCE(s.size_name, '-') AS size,
       COALESCE(s.price, p.base_price) AS price
FROM products p LEFT JOIN product_sizes s ON s.product_id = p.product_id
ORDER BY p.product_id, s.price;

-- Save an order (example)
INSERT INTO orders (order_id, subtotal, tax, total) VALUES ('A-0042', 385.00, 46.20, 431.20);
INSERT INTO order_items (order_id, product_id, size_name, flavor, warm, quantity, unit_price, line_total)
VALUES ('A-0042', 1, 'Medium', 'Caramel', 0, 2, 150.00, 300.00),
       ('A-0042', 4, NULL,     NULL,      0, 1,  85.00,  85.00);

-- Receipt lines of an order
SELECT oi.quantity, p.name, oi.size_name, oi.flavor, oi.line_total
FROM order_items oi JOIN products p ON p.product_id = oi.product_id
WHERE oi.order_id = 'A-0042';

-- Best sellers
SELECT p.name, SUM(oi.quantity) AS sold, SUM(oi.line_total) AS revenue
FROM order_items oi JOIN products p ON p.product_id = oi.product_id
GROUP BY p.product_id ORDER BY sold DESC;
