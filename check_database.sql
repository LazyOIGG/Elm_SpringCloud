-- 检查数据库表结构

-- 查看 orders 表结构
DESCRIBE orders;

-- 查看 orderdetailet 表结构
DESCRIBE orderdetailet;

-- 如果 orderdetailet 表的 orderId 字段不允许为 null，需要修改
-- ALTER TABLE orderdetailet MODIFY COLUMN orderId INT;

-- 检查是否有数据
SELECT COUNT(*) FROM orders;
SELECT COUNT(*) FROM orderdetailet;

-- 查看最近的订单
SELECT * FROM orders ORDER BY orderId DESC LIMIT 10;

-- 查看最近的订单明细
SELECT * FROM orderdetailet ORDER BY odId DESC LIMIT 10;
