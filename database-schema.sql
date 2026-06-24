-- Database Schema for Inventory Product Service

-- Create database (if not exists)
CREATE DATABASE IF NOT EXISTS inventory_service;
USE inventory_service;

-- Products Table
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL,
    low_stock_threshold INT NOT NULL,
    category VARCHAR(50),
    sku VARCHAR(100) UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_sku (sku),
    INDEX idx_active (active),
    INDEX idx_stock (stock_quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample Data
INSERT INTO products (name, description, price, stock_quantity, low_stock_threshold, category, sku) VALUES
('Laptop Pro 15', 'High-performance laptop with 16GB RAM', 1299.99, 50, 10, 'Electronics', 'LAP-001'),
('Wireless Mouse', 'Ergonomic wireless mouse', 29.99, 200, 20, 'Accessories', 'MOU-001'),
('USB-C Cable', '2m USB-C charging cable', 15.99, 500, 50, 'Accessories', 'CAB-001'),
('Gaming Keyboard', 'Mechanical RGB keyboard', 89.99, 75, 15, 'Accessories', 'KEY-001'),
('Smartphone X', 'Latest smartphone with 128GB storage', 799.99, 100, 10, 'Electronics', 'PHO-001');
