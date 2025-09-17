-- 初始化测试数据
USE seckill_db;

-- 插入测试用户
INSERT INTO users (username, password, email, phone, created_at, updated_at) VALUES
('testuser', '$2a$10$r8tY极速秒杀kZz7hQ6WY8nL9pOeBvC1dF3gH4jK5lM6n7o8p9q0r1s2t3u4v5w6x7y8z', 'test@example.com', '13800138000', NOW(), NOW()),
('admin', '$2a$10$r8tYkZz7hQ6WY8nL9pOeBvC1dF3gH4jK5lM6n7o8p9q0r1s2t3u4v5w6x7y8z', 'admin@example.com', '13900139000', NOW(), NOW());

-- 插入商品分类
INSERT INTO categories (name, description, created_at, updated_at) VALUES
('手机', '智能手机', NOW(), NOW()),
('电脑', '笔记本电脑', NOW(), NOW()),
('配件', '手机配件', NOW(), NOW());

-- 插入普通商品
INSERT INTO products (name, description, price, stock, category_id, image_url, created_at, updated_at) VALUES
('iPhone 15 Pro', '苹果最新旗舰手机', 7999.00, 100, 1, '/images/iphone15pro.jpg', NOW(), NOW()),
('华为 Mate 60', '华为旗舰手机', 5999.00, 80, 1, '/images/mate60.jpg', NOW(), NOW()),
('小米14', '小米旗舰手机', 3999.00, 120, 1, '/images/xiaomi14.jpg', NOW(), NOW()),
('MacBook Pro', '苹果笔记本电脑', 12999.00, 50, 2, '/images/macbookpro.jpg', NOW(), NOW());

-- 插入秒杀商品
INSERT INTO seckill_products (product_id, seckill_price, stock, start_time, end_time, created_at, updated_at) VALUES
(1, 6999.00, 10, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), NOW(), NOW()),
(2, 4999.00, 5, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), NOW(), NOW()),
(3, 2999.00, 8, DATE_ADD(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 4 HOUR), NOW(), NOW());

echo "测试数据初始化完成！";