CREATE DATABASE IF NOT EXISTS mini_business_portal;
USE mini_business_portal;

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(60) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    sale_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO products (name, category, price, stock)
SELECT 'Wireless Mouse', 'Electronics', 799.00, 25
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Wireless Mouse');

INSERT INTO products (name, category, price, stock)
SELECT 'Notebook Pack', 'Stationery', 249.00, 40
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Notebook Pack');

INSERT INTO products (name, category, price, stock)
SELECT 'Desk Lamp', 'Home Office', 1199.00, 12
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Desk Lamp');
