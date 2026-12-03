-- Syntax Bandits Cafe: database schema (SQLite; also works in MySQL with small type tweaks)

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product_flavors;
DROP TABLE IF EXISTS product_sizes;
DROP TABLE IF EXISTS products;

-- Every menu item (drink or pastry)
CREATE TABLE products (
    product_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name         TEXT NOT NULL UNIQUE,
    category     TEXT NOT NULL CHECK (category IN ('Drinks', 'Pastries')),
    description  TEXT NOT NULL,
    base_price   REAL            -- used by pastries; NULL for drinks (they use product_sizes)
);

-- Sizes and prices of drinks
CREATE TABLE product_sizes (
    size_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id   INTEGER NOT NULL REFERENCES products(product_id) ON DELETE CASCADE,
    size_name    TEXT NOT NULL,
    size_code    TEXT NOT NULL,
    price        REAL NOT NULL CHECK (price > 0),
    UNIQUE (product_id, size_name)
);

-- Flavors a drink can have
CREATE TABLE product_flavors (
    flavor_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id   INTEGER NOT NULL REFERENCES products(product_id) ON DELETE CASCADE,
    flavor_name  TEXT NOT NULL,
    UNIQUE (product_id, flavor_name)
);

-- Placed orders
CREATE TABLE orders (
    order_id     TEXT PRIMARY KEY,                       -- e.g. A-0042
    created_at   TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal     REAL NOT NULL,
    tax          REAL NOT NULL,
    total        REAL NOT NULL,
    status       TEXT NOT NULL DEFAULT 'PLACED' CHECK (status IN ('PLACED', 'READY', 'CLAIMED'))
);

-- Lines inside an order
CREATE TABLE order_items (
    item_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id     TEXT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    product_id   INTEGER NOT NULL REFERENCES products(product_id),
    size_name    TEXT,
    flavor       TEXT,
    warm         INTEGER NOT NULL DEFAULT 0 CHECK (warm IN (0, 1)),
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    unit_price   REAL NOT NULL,
    line_total   REAL NOT NULL
);
