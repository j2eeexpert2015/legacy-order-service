-- Sample data
INSERT INTO orders (customer_name, customer_email, product_name, quantity, price, status, created_at, updated_at)
VALUES 
('John Doe', 'john@example.com', 'Laptop', 1, 999.99, 'DELIVERED', CURRENT_TIMESTAMP - 10, CURRENT_TIMESTAMP - 5),
('Jane Smith', 'jane@example.com', 'Mouse', 2, 29.99, 'SHIPPED', CURRENT_TIMESTAMP - 3, CURRENT_TIMESTAMP - 1),
('Bob Wilson', 'bob@example.com', 'Keyboard', 1, 79.99, 'PROCESSING', CURRENT_TIMESTAMP - 1, CURRENT_TIMESTAMP),
('Alice Brown', 'alice@example.com', 'Monitor', 1, 299.99, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
