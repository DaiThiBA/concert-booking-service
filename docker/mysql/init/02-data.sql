USE booking_ticket_db;

INSERT INTO users(name, email, role)
VALUES
('Nguyen Van A', 'customer1@test.com', 'CUSTOMER'),
('Tran Thi B', 'customer2@test.com', 'CUSTOMER'),
('Admin', 'operator@test.com', 'OPERATOR');


-- ==========================
-- CONCERT
-- ==========================

INSERT INTO concerts(name, event_time, status)
VALUES
('Taylor Swift Live', '2026-12-20 19:00:00', 'PUBLISHED'),
('Imagine Dragons', '2026-12-28 20:00:00', 'PUBLISHED');


-- ==========================
-- TICKET CATEGORY
-- ==========================

INSERT INTO ticket_categories
(concert_id, name, price, total_quantity, held_quantity, confirmed_quantity)
VALUES

-- concert 1
(1, 'VIP',      2000000, 50, 0, 0),
(1, 'STANDARD', 1000000, 100, 0, 0),

-- concert 2
(2, 'VIP',      1800000, 20, 0, 0),
(2, 'STANDARD', 800000, 80, 0, 0);


-- ==========================
-- VOUCHERS
-- ==========================

INSERT INTO vouchers
(code,
 discount_percent,
 max_discount_amount,
 used_count,
 total_usage_limit,
 start_date,
 end_date)
VALUES

-- dùng bình thường
(
'WELCOME10',
10,
500000,
0,
100,
'2026-01-01 00:00:00',
'2027-01-01 00:00:00'
),

-- chỉ dùng được 1 lần
(
'ONEUSE20',
20,
1000000,
0,
1,
'2026-01-01 00:00:00',
'2027-01-01 00:00:00'
),

-- đã hết hạn
(
'EXPIRED50',
50,
500000,
0,
100,
'2025-01-01 00:00:00',
'2025-12-31 23:59:59'
),

-- đã dùng hết
(
'FULL10',
10,
300000,
5,
5,
'2026-01-01 00:00:00',
'2027-01-01 00:00:00'
);
