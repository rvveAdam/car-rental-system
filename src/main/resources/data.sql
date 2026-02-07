-- ========================================
-- data.sql - Dane testowe
-- Autor: Bartek
-- ========================================

-- Dane testowe - Samochody
INSERT INTO cars (brand, model, production_year, registration_number, daily_price, status, category) VALUES
('Toyota', 'Corolla', 2022, 'WL12345', 150.00, 'AVAILABLE', 'SEDAN'),
('BMW', 'X5', 2023, 'WL67890', 350.00, 'AVAILABLE', 'SUV'),
('Mercedes', 'C-Class', 2021, 'WL11111', 280.00, 'AVAILABLE', 'SEDAN'),
('Audi', 'A4', 2022, 'WL22222', 250.00, 'RENTED', 'SEDAN'),
('Volkswagen', 'Passat', 2020, 'WL33333', 180.00, 'AVAILABLE', 'SEDAN'),
('Ford', 'Focus', 2021, 'WL44444', 140.00, 'AVAILABLE', 'SEDAN'),
('Skoda', 'Octavia', 2022, 'WL55555', 160.00, 'AVAILABLE', 'SEDAN'),
('Renault', 'Megane', 2021, 'WL66666', 145.00, 'MAINTENANCE', 'SEDAN'),
('Peugeot', '308', 2023, 'WL77777', 170.00, 'AVAILABLE', 'SEDAN'),
('Nissan', 'Qashqai', 2022, 'WL88888', 200.00, 'AVAILABLE', 'SUV');

-- Dane testowe - Klienci
INSERT INTO customers (first_name, last_name, email, phone, license_number) VALUES
('Jan', 'Kowalski', 'jan.kowalski@email.pl', '+48 123 456 789', 'ABC123456'),
('Anna', 'Nowak', 'anna.nowak@email.pl', '+48 234 567 890', 'DEF234567'),
('Piotr', 'Wiśniewski', 'piotr.wisniewski@email.pl', '+48 345 678 901', 'GHI345678'),
('Maria', 'Wójcik', 'maria.wojcik@email.pl', '+48 456 789 012', 'JKL456789'),
('Krzysztof', 'Kamiński', 'krzysztof.kaminski@email.pl', '+48 567 890 123', 'MNO567890'),
('Agnieszka', 'Lewandowska', 'agnieszka.lewandowska@email.pl', '+48 678 901 234', 'PQR678901'),
('Tomasz', 'Zieliński', 'tomasz.zielinski@email.pl', '+48 789 012 345', 'STU789012'),
('Magdalena', 'Szymańska', 'magdalena.szymanska@email.pl', '+48 890 123 456', 'VWX890123');

-- Dane testowe - Rezerwacje
INSERT INTO reservations (customer_id, car_id, start_date, end_date, status, total_cost) VALUES
(1, 4, '2026-01-10', '2026-01-15', 'ACTIVE', 1250.00),
(2, 1, '2026-01-12', '2026-01-14', 'CONFIRMED', 300.00),
(3, 2, '2026-01-15', '2026-01-20', 'PENDING', 1750.00),
(4, 5, '2026-01-08', '2026-01-10', 'COMPLETED', 360.00),
(5, 6, '2026-01-20', '2026-01-25', 'CONFIRMED', 700.00),
(1, 7, '2025-12-20', '2025-12-25', 'COMPLETED', 800.00),
(2, 9, '2025-12-28', '2026-01-02', 'COMPLETED', 850.00);

-- Dane testowe - Płatności
INSERT INTO payments (reservation_id, amount, payment_method, status, transaction_id) VALUES
(1, 1250.00, 'CARD', 'COMPLETED', 'TXN-1704538800000'),
(2, 300.00, 'CARD', 'PENDING', NULL),
(3, 1750.00, 'TRANSFER', 'PENDING', NULL),
(4, 360.00, 'CASH', 'COMPLETED', 'TXN-1704452400000'),
(5, 700.00, 'CARD', 'PENDING', NULL),
(6, 800.00, 'CARD', 'COMPLETED', 'TXN-1703329200000'),
(7, 850.00, 'TRANSFER', 'COMPLETED', 'TXN-1704106800000');
