-- Default menu (same items as the MENU array in CafeFrame.java)

INSERT INTO products (name, category, description, base_price) VALUES
 ('Caramel Macchiato',     'Drinks',   'Espresso, steamed milk and a ribbon of caramel.', NULL),
 ('Iced Americano',        'Drinks',   'Two shots over cold water and ice.',              NULL),
 ('Matcha Latte',          'Drinks',   'Ceremonial matcha whisked into silky milk.',      NULL),
 ('Butter Croissant',      'Pastries', 'Flaky, golden and baked this morning.',           85),
 ('Blueberry Muffin',      'Pastries', 'Soft crumb with a jammy blueberry center.',       95),
 ('Chocolate Chip Cookie', 'Pastries', 'Crisp edges, gooey middle, sea salt on top.',     70);

INSERT INTO product_sizes (product_id, size_name, size_code, price) VALUES
 (1, 'Small',   'S', 135), (1, 'Medium', 'M', 150), (1, 'Large', 'L', 165),
 (2, 'Regular', 'R', 110), (2, 'Large',  'L', 130),
 (3, 'Small',   'S', 145), (3, 'Medium', 'M', 160), (3, 'Large', 'L', 175);

INSERT INTO product_flavors (product_id, flavor_name) VALUES
 (1, 'Caramel'), (1, 'Vanilla'), (1, 'Hazelnut');
