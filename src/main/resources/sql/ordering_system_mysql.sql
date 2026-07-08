-- =====================================================================
-- 點餐系統（OrderingSystem）資料庫建置 SQL  (MySQL 8.0)
-- ---------------------------------------------------------------------
-- 匯入方式（Windows）：
--   mysql -u root -p1234 < src\main\resources\sql\ordering_system_mysql.sql
-- 或直接雙擊 import_mysql_windows.bat
--
-- ER 關聯：
--   users  1 ──── ∞  orders  1 ──── ∞  order_items  ∞ ──── 1  menu_items
--   (管理員)        (訂單主表)            (訂單明細)             (餐點)
--
-- 課程評分重點（兩個 JOIN 關聯查詢，實作於 OrderDaoImpl）：
--   1. 訂單清單 JOIN users    → 帶出「結帳人姓名」
--   2. 訂單明細 JOIN menu_items → 帶出「餐點名稱」
-- =====================================================================

-- 建立資料庫
CREATE DATABASE IF NOT EXISTS `ordering_system`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `ordering_system`;

-- 為了可重複匯入，先刪除舊表（順序：先明細再主表，配合外鍵）
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `menu_items`;
DROP TABLE IF EXISTS `users`;

-- ---------------------------------------------------------------------
-- 1. 管理員（帳號 / 密碼 / 姓名）
--    教學簡化：密碼以明文儲存，未做雜湊加密。
-- ---------------------------------------------------------------------
CREATE TABLE `users` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `account` VARCHAR(50) NOT NULL,
  `password` VARCHAR(50) NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 2. 餐點（名稱 / 價格 / 分類）
-- ---------------------------------------------------------------------
CREATE TABLE `menu_items` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `category` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 3. 訂單主表（結帳人 / 總金額 / 建立時間）
--    user_id 外鍵 → users(id)
-- ---------------------------------------------------------------------
CREATE TABLE `orders` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_orders_user_id` (`user_id`),
  CONSTRAINT `fk_orders_user`
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 4. 訂單明細（訂單 / 餐點 / 數量 / 單價 / 小計）
--    order_id 外鍵 → orders(id)，ON DELETE CASCADE：刪訂單時一併刪明細
--    menu_item_id 外鍵 → menu_items(id)
-- ---------------------------------------------------------------------
CREATE TABLE `order_items` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `order_id` INT NOT NULL,
  `menu_item_id` INT NOT NULL,
  `quantity` INT NOT NULL,
  `unit_price` DECIMAL(10,2) NOT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_items_order_id` (`order_id`),
  KEY `idx_order_items_menu_item_id` (`menu_item_id`),
  CONSTRAINT `fk_order_items_order`
    FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_order_items_menu_item`
    FOREIGN KEY (`menu_item_id`) REFERENCES `menu_items` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- 種子資料
-- =====================================================================

-- 示範管理員帳號（admin / admin）
INSERT INTO `users` (`id`, `account`, `password`, `name`) VALUES
(1, 'admin', 'admin', '管理員');

-- 預設菜單
INSERT INTO `menu_items` (`id`, `name`, `price`, `category`) VALUES
(1, '牛肉漢堡',  90.00, '主食'),
(2, '炸雞腿堡',  85.00, '主食'),
(3, '薯條（大）', 45.00, '點心'),
(4, '雞塊（6塊）', 50.00, '點心'),
(5, '可樂',     30.00, '飲料'),
(6, '咖啡',     45.00, '飲料');

-- 示範訂單（讓「歷史訂單」一進去就有 JOIN 查詢結果可看）
INSERT INTO `orders` (`id`, `user_id`, `total_amount`, `created_at`) VALUES
(1, 1, 225.00, '2026-07-08 12:10:00'),   -- 牛肉漢堡x2 + 薯條x1
(2, 1, 190.00, '2026-07-08 12:35:00');   -- 炸雞腿堡x1 + 可樂x2 + 咖啡x1

INSERT INTO `order_items` (`id`, `order_id`, `menu_item_id`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 1, 2, 90.00, 180.00),   -- 訂單1：牛肉漢堡 x2
(2, 1, 3, 1, 45.00,  45.00),   -- 訂單1：薯條（大） x1
(3, 2, 2, 1, 85.00,  85.00),   -- 訂單2：炸雞腿堡 x1
(4, 2, 5, 2, 30.00,  60.00),   -- 訂單2：可樂 x2
(5, 2, 6, 1, 45.00,  45.00);   -- 訂單2：咖啡 x1

-- 讓後續新增資料的自動編號接在種子資料之後，避免主鍵衝突
ALTER TABLE `users`      AUTO_INCREMENT = 2;
ALTER TABLE `menu_items` AUTO_INCREMENT = 7;
ALTER TABLE `orders`     AUTO_INCREMENT = 3;
ALTER TABLE `order_items` AUTO_INCREMENT = 6;

-- =====================================================================
-- 以下為課堂展示用的「關聯查詢（JOIN）」範例，僅供參考，可自行執行驗證
-- =====================================================================

-- 【JOIN 範例 1】訂單清單 ＋ 結帳人姓名（orders JOIN users）
-- SELECT o.id, u.name AS 結帳人, o.total_amount AS 金額, o.created_at AS 時間
-- FROM orders o JOIN users u ON o.user_id = u.id
-- ORDER BY o.id DESC;

-- 【JOIN 範例 2】某一張訂單的明細 ＋ 餐點名稱（order_items JOIN menu_items）
-- SELECT oi.id AS 明細編號, mi.name AS 餐點, oi.quantity AS 數量,
--        oi.unit_price AS 單價, oi.subtotal AS 小計
-- FROM order_items oi JOIN menu_items mi ON oi.menu_item_id = mi.id
-- WHERE oi.order_id = 1
-- ORDER BY oi.id;
