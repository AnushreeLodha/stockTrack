-- Clean demo dataset for stockTrack (MySQL).
-- Keeps your existing users table so you do not lose your login accounts.
-- Every stock quantity matches the exact stock_movements ledger entries below.
-- Uses CURDATE() so expiry dates stay valid whenever you run this script.

USE stockTrack;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE stock_movements;
TRUNCATE TABLE sales_order_items;
TRUNCATE TABLE sales_orders;
TRUNCATE TABLE purchase_order_items;
TRUNCATE TABLE purchase_orders;
TRUNCATE TABLE warehouse_stock;
TRUNCATE TABLE product_batches;
TRUNCATE TABLE products;
TRUNCATE TABLE categories;
TRUNCATE TABLE suppliers;
TRUNCATE TABLE warehouses;

SET FOREIGN_KEY_CHECKS = 1;

-- Pick the first existing user (usually Admin) to attribute seeded ledger movements
SET @actor_id = (SELECT id FROM users ORDER BY id ASC LIMIT 1);

-- 1. Categories (3)
INSERT INTO categories (id, name, description) VALUES
  (1, 'Dairy', 'Milk, butter, and chilled dairy items'),
  (2, 'Beverages', 'Juices and bottled drinking water'),
  (3, 'Staples', 'Daily cooking grains and flour');

-- 2. Products (6)
INSERT INTO products (id, name, sku, description, unit, reorder_level, category_id) VALUES
  (1, 'Whole Milk 1L', 'DAIRY-MILK-1L', 'Fresh pasteurized whole milk', 'Litre', 30, 1),
  (2, 'Salted Butter 500g', 'DAIRY-BUTTER-500', 'Creamery salted butter block', 'Pack', 20, 1),
  (3, 'Orange Juice 1L', 'BEV-OJ-1L', '100 percent squeezed orange juice', 'Bottle', 25, 2),
  (4, 'Mineral Water 1L', 'BEV-WATER-1L', 'Packaged drinking water (no expiry)', 'Bottle', 50, 2),
  (5, 'Basmati Rice 5kg', 'STAP-RICE-5KG', 'Aged long-grain basmati rice', 'Bag', 25, 3),
  (6, 'Wheat Flour 5kg', 'STAP-FLOUR-5KG', 'Whole wheat chakki atta', 'Bag', 20, 3);

-- 3. Suppliers (2)
INSERT INTO suppliers (id, name, contact_person, email, phone, address) VALUES
  (1, 'FreshFarm Suppliers', 'Ramesh Nair', 'orders@freshfarm.example', '9820011223', 'Plot 14, Market Yard, Pune'),
  (2, 'Metro Wholesale Foods', 'Priya Shah', 'supply@metrowholesale.example', '9811122334', 'Sector 18, Vashi, Mumbai');

-- 4. Warehouses (2)
INSERT INTO warehouses (id, name, location, address, contact_person, phone) VALUES
  (1, 'Main Warehouse - Pune', 'Pune', 'Hinjewadi Phase 2, Pune', 'Vikram Joshi', '9822233445'),
  (2, 'City Warehouse - Mumbai', 'Mumbai', 'Andheri East, Mumbai', 'Neha Kulkarni', '9833344556');

-- 5. Product Batches (8)
-- Includes: near-expiry (10d, 20d), expired (-5d), healthy (45d, 90d, 120d, 180d), and no-expiry (NULL)
INSERT INTO product_batches (id, batch_number, manufacturing_date, expiry_date, purchase_price, product_id) VALUES
  (1, 'MILK-B1', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 50.00, 1),
  (2, 'MILK-B2', DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 45 DAY), 52.00, 1),
  (3, 'BUTTER-OLD', DATE_SUB(CURDATE(), INTERVAL 95 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 210.00, 2),
  (4, 'BUTTER-NEW', DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 90 DAY), 220.00, 2),
  (5, 'OJ-B1', DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 80.00, 3),
  (6, 'WATER-B1', DATE_SUB(CURDATE(), INTERVAL 30 DAY), NULL, 15.00, 4),
  (7, 'RICE-B1', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 180 DAY), 450.00, 5),
  (8, 'FLOUR-B1', DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_ADD(CURDATE(), INTERVAL 120 DAY), 200.00, 6);

-- 6. Purchase Orders (3 RECEIVED, 1 PENDING)
INSERT INTO purchase_orders (id, order_date, status, supplier_id, warehouse_id) VALUES
  (1, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'RECEIVED', 1, 1),
  (2, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'RECEIVED', 1, 1),
  (3, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'RECEIVED', 2, 2),
  (4, CURDATE(), 'PENDING', 2, 1);

INSERT INTO purchase_order_items (id, purchase_order_id, product_id, quantity, unit_price) VALUES
  (1, 1, 1, 50, 50.00),
  (2, 1, 2, 20, 220.00),
  (3, 1, 3, 50, 80.00),
  (4, 2, 1, 40, 52.00),
  (5, 2, 2, 20, 210.00),
  (6, 3, 4, 120, 15.00),
  (7, 3, 5, 20, 450.00),
  (8, 3, 6, 60, 200.00),
  -- Pending PO ready to test Receive in the UI
  (9, 4, 5, 30, 440.00),
  (10, 4, 2, 25, 225.00);

-- 7. Sales Orders (2 COMPLETED, 1 PENDING)
INSERT INTO sales_orders (id, customer_name, order_date, status, warehouse_id) VALUES
  (1, 'Sharma Grocery', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'COMPLETED', 1),
  (2, 'Patel Mart', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'COMPLETED', 2),
  (3, 'Desai Superstore', CURDATE(), 'PENDING', 1);

INSERT INTO sales_order_items (id, sales_order_id, product_id, quantity, selling_price) VALUES
  (1, 1, 1, 20, 65.00),
  (2, 1, 3, 10, 110.00),
  (3, 2, 5, 5, 550.00),
  (4, 2, 4, 20, 25.00),
  -- Pending SO ready to test FEFO Complete in the UI (uses MILK-B1 first, then MILK-B2 if needed)
  (5, 3, 1, 15, 65.00);

-- 8. Warehouse Stock (final balances matching stock_movements exactly)
-- Available total = 302 units | Expired = 5 units
-- Pune available = 182 units | Mumbai available = 120 units
-- Low stock: Salted Butter (15 < 20), Basmati Rice (15 < 25)
-- Near expiry (30 days): MILK-B1 Pune (20), MILK-B1 Mumbai (10), OJ-B1 Pune (40)
INSERT INTO warehouse_stock (id, warehouse_id, batch_id, quantity) VALUES
  (1, 1, 1, 20),
  (2, 2, 1, 10),
  (3, 1, 2, 40),
  (4, 1, 3, 5),
  (5, 1, 4, 15),
  (6, 1, 5, 40),
  (7, 2, 6, 60),
  (8, 1, 6, 40),
  (9, 2, 7, 15),
  (10, 2, 8, 35),
  (11, 1, 8, 27);

-- 9. Stock Movements Ledger (every single change in chronological order)
INSERT INTO stock_movements (product_id, warehouse_id, batch_id, movement_type, quantity, reason, movement_date, created_by_id) VALUES
  -- PO #1 received (Pune)
  (1, 1, 1, 'PURCHASE', 50, 'Purchase order #1 received', DATE_SUB(NOW(), INTERVAL 12 DAY), @actor_id),
  (2, 1, 4, 'PURCHASE', 20, 'Purchase order #1 received', DATE_SUB(NOW(), INTERVAL 12 DAY), @actor_id),
  (3, 1, 5, 'PURCHASE', 50, 'Purchase order #1 received', DATE_SUB(NOW(), INTERVAL 12 DAY), @actor_id),

  -- PO #2 received (Pune)
  (1, 1, 2, 'PURCHASE', 40, 'Purchase order #2 received', DATE_SUB(NOW(), INTERVAL 8 DAY), @actor_id),
  (2, 1, 3, 'PURCHASE', 20, 'Purchase order #2 received', DATE_SUB(NOW(), INTERVAL 8 DAY), @actor_id),

  -- PO #3 received (Mumbai)
  (4, 2, 6, 'PURCHASE', 120, 'Purchase order #3 received', DATE_SUB(NOW(), INTERVAL 6 DAY), @actor_id),
  (5, 2, 7, 'PURCHASE', 20, 'Purchase order #3 received', DATE_SUB(NOW(), INTERVAL 6 DAY), @actor_id),
  (6, 2, 8, 'PURCHASE', 60, 'Purchase order #3 received', DATE_SUB(NOW(), INTERVAL 6 DAY), @actor_id),

  -- SO #1 completed (Pune, FEFO took MILK-B1 before MILK-B2)
  (1, 1, 1, 'SALE', 20, 'Sales order #1 completed', DATE_SUB(NOW(), INTERVAL 4 DAY), @actor_id),
  (3, 1, 5, 'SALE', 10, 'Sales order #1 completed', DATE_SUB(NOW(), INTERVAL 4 DAY), @actor_id),

  -- Transfers between Pune and Mumbai
  (1, 1, 1, 'TRANSFER_OUT', 10, 'Transferred to City Warehouse - Mumbai', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),
  (1, 2, 1, 'TRANSFER_IN', 10, 'Transferred from Main Warehouse - Pune', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),
  (4, 2, 6, 'TRANSFER_OUT', 40, 'Transferred to Main Warehouse - Pune', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),
  (4, 1, 6, 'TRANSFER_IN', 40, 'Transferred from City Warehouse - Mumbai', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),
  (6, 2, 8, 'TRANSFER_OUT', 25, 'Transferred to Main Warehouse - Pune', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),
  (6, 1, 8, 'TRANSFER_IN', 25, 'Transferred from City Warehouse - Mumbai', DATE_SUB(NOW(), INTERVAL 3 DAY), @actor_id),

  -- SO #2 completed (Mumbai)
  (5, 2, 7, 'SALE', 5, 'Sales order #2 completed', DATE_SUB(NOW(), INTERVAL 2 DAY), @actor_id),
  (4, 2, 6, 'SALE', 20, 'Sales order #2 completed', DATE_SUB(NOW(), INTERVAL 2 DAY), @actor_id),

  -- Manual adjustments (Pune)
  (2, 1, 3, 'ADJUSTMENT_OUT', 15, 'Removed expired damaged packs after inspection', DATE_SUB(NOW(), INTERVAL 1 DAY), @actor_id),
  (2, 1, 4, 'ADJUSTMENT_OUT', 5, 'Damaged during unloading', DATE_SUB(NOW(), INTERVAL 1 DAY), @actor_id),
  (6, 1, 8, 'ADJUSTMENT_IN', 2, 'Physical stock count correction', DATE_SUB(NOW(), INTERVAL 12 HOUR), @actor_id);
