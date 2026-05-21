INSERT INTO sellers (name, contact_info, registration_date) VALUES
('Иван Петров', 'ivan@example.com', '2025-01-10 10:00:00'),
('Елена Сидорова', 'elena@example.com', '2025-01-15 14:30:00'),
('Алексей Иванов', 'alexey@example.com', '2025-02-01 09:15:00'),
('Мария Кузнецова', 'maria@example.com', '2025-02-10 11:45:00'),
('Дмитрий Соколов', 'dmitry@example.com', '2025-03-05 16:20:00');

INSERT INTO transactions (seller_id, amount, payment_type, transaction_date) VALUES
(1, 1000.00, 'CARD', '2025-06-01 10:15:00'),
(1, 1500.00, 'CASH', '2025-06-02 11:30:00'),
(1, 2000.00, 'CARD', '2025-06-03 14:45:00'),
(1, 1000.00, 'TRANSFER', '2025-06-10 09:00:00');

INSERT INTO transactions (seller_id, amount, payment_type, transaction_date) VALUES
(2, 800.00, 'CARD', '2025-06-01 12:00:00'),
(2, 1200.00, 'CASH', '2025-06-03 15:20:00'),
(2, 700.00, 'CARD', '2025-06-05 10:30:00'),
(2, 2000.00, 'TRANSFER', '2025-06-15 16:00:00');

INSERT INTO transactions (seller_id, amount, payment_type, transaction_date) VALUES
(3, 2500.00, 'CARD', '2025-06-02 09:30:00'),
(3, 3000.00, 'CASH', '2025-06-03 14:00:00'),
(3, 1000.00, 'CARD', '2025-06-10 11:15:00');

INSERT INTO transactions (seller_id, amount, payment_type, transaction_date) VALUES
(4, 500.00, 'CASH', '2025-06-05 13:00:00'),
(4, 700.00, 'CARD', '2025-06-12 10:45:00');


INSERT INTO transactions (seller_id, amount, payment_type, transaction_date) VALUES
(1, 5000.00, 'CARD', '2024-12-20 12:00:00'),
(2, 3000.00, 'CASH', '2024-11-15 14:30:00'),
(3, 8000.00, 'TRANSFER', '2024-10-10 09:00:00');
