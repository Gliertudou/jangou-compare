-- =====================================================================
-- 简购比价 - 模拟数据初始化脚本
-- 说明：
--   1. 账号密码为 BCrypt 哈希（由 PasswordHashGeneratorTest 生成）
--   2. 历史价格使用递归 CTE 生成 180 天随机游走数据（今日值=当前价）
--   3. 平台均为演示命名，不抓取任何真实网站
-- =====================================================================

USE shop_compare;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 用户（admin/admin123, user/user123, demo用户/demo123）
-- ---------------------------------------------------------------------
INSERT INTO `user` (id, username, password, nickname, phone, email, role, status) VALUES
(1, 'admin', '$2a$10$c.O/T/pACtZiRXZEIASMnep4Ty4zUv2VlWFQCdrpyXLMd2qy.0nSK', '系统管理员', '13800000001', 'admin@jangou.com', 'ADMIN', 1),
(2, 'user', '$2a$10$UZF8Gi9TZoikVKQqH3Wgr.JIcZLfmBsHJ/cW1C4SE6VXYWQ/.QorS', '普通用户', '13800000002', 'user@jangou.com', 'USER', 1),
(3, 'wangxiao', '$2a$10$UhvWkm.VGFiV3ons6nN9DuHqXc.nXwVINTZYlo/mRaWTqs1IPSN1K', '王小明', '13800000003', 'wxm@jangou.com', 'USER', 1),
(4, 'lihua', '$2a$10$UhvWkm.VGFiV3ons6nN9DuHqXc.nXwVINTZYlo/mRaWTqs1IPSN1K', '李华', '13800000004', 'lh@jangou.com', 'USER', 1),
(5, 'zhangwei', '$2a$10$UhvWkm.VGFiV3ons6nN9DuHqXc.nXwVINTZYlo/mRaWTqs1IPSN1K', '张伟', '13800000005', 'zw@jangou.com', 'USER', 1);

-- ---------------------------------------------------------------------
-- 2. 商品分类
-- ---------------------------------------------------------------------
INSERT INTO category (id, name, icon, sort, status) VALUES
(1, '手机数码', '📱', 1, 1),
(2, '电脑办公', '💻', 2, 1),
(3, '家用电器', '🏠', 3, 1),
(4, '运动户外', '🏃', 4, 1),
(5, '美妆个护', '💄', 5, 1),
(6, '食品生鲜', '🎁', 6, 1);

-- ---------------------------------------------------------------------
-- 3. 比价平台（演示命名，仅模拟数据）
-- ---------------------------------------------------------------------
INSERT INTO platform (id, name, code, logo, source_type, base_url, status) VALUES
(1, '京东', 'JD', '#e1251b', 'MOCK', NULL, 1),
(2, '天猫', 'TM', '#ff0036', 'MOCK', NULL, 1),
(3, '拼多多', 'PDD', '#e22e1f', 'MOCK', NULL, 1),
(4, '苏宁易购', 'SN', '#ffaa00', 'MOCK', NULL, 1),
(5, '唯品会', 'VIP', '#f10180', 'MOCK', NULL, 1);

-- ---------------------------------------------------------------------
-- 4. 商品（24 个）
-- ---------------------------------------------------------------------
INSERT INTO product (id, name, category_id, image, description, price, stock, status) VALUES
(1, 'Apple iPhone 15 Pro 256GB 原色钛金属', 1,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple+iPhone+15+Pro+titanium+smartphone+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '钛金属设计，A17 Pro 芯片，4800万像素主摄，USB-C 接口。', 8999.00, 500, 1),
(2, '华为 Mate 60 Pro 12GB+512GB', 1,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei+flagship+smartphone+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '麒麟芯片回归，玄武架构，卫星通话，12GB+512GB。', 6999.00, 800, 1),
(3, '小米14 Ultra 16GB+512GB', 1,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi+flagship+smartphone+with+Leica+camera+bump+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '徕卡光学全焦段四摄，骁龙8 Gen3，2K护眼屏。', 6499.00, 600, 1),
(4, 'Apple AirPods Pro 2 USB-C 接口', 1,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=white+wireless+earbuds+with+charging+case+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '自适应降噪，H2 芯片，USB-C 充电接口。', 1899.00, 1500, 1),
(5, 'Apple iPad Air 5 64GB WiFi版', 1,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern+thin+tablet+computer+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 'M1 芯片，10.9英寸液态视网膜屏，支持 Apple Pencil。', 4399.00, 300, 1),
(6, '联想拯救者 Y9000P i9 RTX4060', 2,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=black+gaming+laptop+with+RGB+keyboard+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '13代 i9-13900HX，RTX4060，16英寸2.5K 240Hz 电竞屏。', 8999.00, 200, 1),
(7, 'MacBook Air 13英寸 M3 8+256G', 2,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=slim+silver+laptop+computer+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 'M3 芯片，18小时续航，1.24kg 轻薄机身。', 7999.00, 260, 1),
(8, '罗技 MX Master 3S 无线鼠标', 2,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ergonomic+wireless+mouse+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '8K DPI，静音微动，MagSpeed 电磁滚轮。', 649.00, 2000, 1),
(9, 'Cherry K87 机械键盘 三模', 2,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=mechanical+keyboard+with+colorful+keycaps+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 'Cherry 轴体，三模连接，PBT 键帽，87键紧凑布局。', 499.00, 1200, 1),
(10, '戴尔 U2723QE 27英寸 4K 显示器', 2,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=27+inch+4K+computer+monitor+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 'IPS Black 面板，98% DCI-P3，Type-C 90W 反向供电。', 3999.00, 150, 1),
(11, '美的 1.5匹 变频空调挂机 一级能效', 3,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=white+split+air+conditioner+indoor+unit+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '新一级能效，智能温控，静音睡眠模式。', 2899.00, 350, 1),
(12, '小米空气净化器 4 Pro', 3,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=white+air+purifier+appliance+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '颗粒物 CADR 500m³/h，OLED 显示屏，APP 远程控制。', 1499.00, 800, 1),
(13, '戴森 V12 Detect Slim 无绳吸尘器', 3,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cordless+stick+vacuum+cleaner+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '激光探测灰尘，150AW 吸力，60分钟续航。', 3299.00, 240, 1),
(14, '苏泊尔 4L 智能电饭煲', 3,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=stainless+steel+rice+cooker+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '球釜内胆，24小时预约，12大烹饪菜单。', 299.00, 3000, 1),
(15, '耐克 Air Force 1 小白鞋', 4,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?pair=1&prompt=white+leather+sneakers+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '经典空军一号，头层牛皮鞋面，百搭休闲。', 799.00, 2200, 1),
(16, '迪卡侬 RC100 公路自行车', 4,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=orange+road+bicycle+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '铝合金车架，Shimano 7速变速，入门公路车首选。', 1999.00, 130, 1),
(17, 'Keep 动感单车 C1 Pro', 4,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=indoor+exercise+spin+bike+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '32档磁控阻力，专属直播课程，静音轴承。', 2199.00, 180, 1),
(18, '尤尼克斯 天斧88D Pro 羽毛球拍', 4,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=badminton+racket+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '进攻击型球拍，高弹性碳素，专业比赛用拍。', 1299.00, 400, 1),
(19, '兰蔻小黑瓶精华肌底液 100ml', 5,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury+serum+skincare+glass+bottle+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '二裂酵母精粹，修护肌肤屏障，淡化细纹。', 1080.00, 600, 1),
(20, 'SK-II 神仙水 230ml', 5,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=premium+facial+essence+skincare+bottle+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 'PITERA™ 精华，改善肌肤质感，均匀肤色。', 1540.00, 450, 1),
(21, '戴森 HD08 负离子吹风机', 5,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=premium+hair+dryer+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '智能温控，负离子护发，快速干发不伤发。', 2999.00, 320, 1),
(22, '三只松鼠坚果大礼包 3kg', 6,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=mixed+nuts+snack+gift+box+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '8袋混合坚果，每日坚果，休闲零食佳品。', 168.00, 5000, 1),
(23, '五粮液 第八代 52度 500ml', 6,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Chinese+baijiu+liquor+bottle+with+gift+box+product+photo%2C+clean+white+background%2C+e-commerce+photography&image_size=square_hd',
 '浓香型白酒，经典大曲酒，宴请送礼首选。', 1099.00, 700, 1),
(24, '伊利金典纯牛奶 250ml×24盒', 6,
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=milk+carton+package+product+photo%2C+clean+white+background%2C+e-commerce+product+photography&image_size=square_hd',
 '3.6g 优质乳蛋白，120mg 原生高钙，全家营养。', 129.00, 8000, 1);

-- ---------------------------------------------------------------------
-- 5. 平台商品映射与当前价格（当前价为基准价 88%~106% 随机分布）
-- ---------------------------------------------------------------------
INSERT INTO platform_product
    (product_id, platform_id, platform_product_name, platform_product_url,
     current_price, shipping_fee, coupon_amount, final_price, update_time, status)
SELECT p.id, pf.id,
       CONCAT(pf.name, '自营 - ', p.name),
       CONCAT('https://item.', LCASE(pf.code), '.demo.com/', p.id, '-', pf.id, '.html'),
       ROUND(p.price * (0.88 + RAND() * 0.18), 1),
       ELT(FLOOR(1 + RAND() * 4), 0, 0, 6, 10),
       ELT(FLOOR(1 + RAND() * 6), 0, 0, 0, 20, 50, 100),
       0,
       TIMESTAMP(CURDATE(), '10:00:00'),
       1
FROM product p CROSS JOIN platform pf;

-- 到手价 = 当前价 + 运费 - 优惠
UPDATE platform_product
SET final_price = GREATEST(0.01, current_price + shipping_fee - coupon_amount);

-- 确定性删减部分平台商品（最终每商品 4-5 个平台）
DELETE FROM platform_product
WHERE (product_id + platform_id) % 7 = 0 AND product_id % 3 = 0;

-- ---------------------------------------------------------------------
-- 6. 历史价格：递归 CTE 生成 180 天随机游走（今天 = 当前价，越早波动越大）
-- ---------------------------------------------------------------------
INSERT INTO price_history (platform_product_id, price, shipping_fee, coupon_amount, final_price, captured_at)
WITH RECURSIVE hist AS (
    SELECT pp.id AS pp_id, 0 AS n,
           pp.current_price AS price, pp.shipping_fee AS ship, pp.coupon_amount AS coupon
    FROM platform_product pp
    UNION ALL
    SELECT h.pp_id, h.n + 1,
           ROUND(GREATEST(0.01, h.price * (1 + (RAND() - 0.5) * 0.06)), 1),
           IF(RAND() < 0.8, h.ship, ELT(FLOOR(1 + RAND() * 4), 0, 0, 6, 10)),
           IF(RAND() < 0.8, h.coupon, ELT(FLOOR(1 + RAND() * 6), 0, 0, 0, 20, 50, 100))
    FROM hist h
    WHERE h.n < 179
)
SELECT pp_id, price, ship, coupon,
       GREATEST(0.01, price + ship - coupon),
       TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL n DAY), '10:00:00')
FROM hist
ORDER BY pp_id, n;

-- ---------------------------------------------------------------------
-- 7. 采集任务（Quartz cron：秒 分 时 日 月 周）
-- ---------------------------------------------------------------------
INSERT INTO collect_task (id, name, platform_id, cron, enabled, retry_count, timeout_seconds) VALUES
(1, '京东价格采集', 1, '0 0/30 * * * ?',  1, 2, 30),
(2, '天猫价格采集', 2, '0 10/30 * * * ?', 1, 2, 30),
(3, '拼多多价格采集', 3, '0 20/30 * * * ?', 1, 2, 30),
(4, '苏宁价格采集', 4, '0 0 2 * * ?',    0, 1, 30),
(5, '唯品会价格采集', 5, '0 0 3 * * ?',    0, 1, 30);

-- ---------------------------------------------------------------------
-- 8. 演示订单与支付记录（近 30 天分布，供数据看板展示）
-- ---------------------------------------------------------------------
INSERT INTO orders (order_no, user_id, total_amount, status, remark, created_at) VALUES
('SO900001', 2, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 29 DAY), '20:15:00')),
('SO900002', 3, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 28 DAY), '10:32:00')),
('SO900003', 2, 0, 'COMPLETED',         '速度快', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 26 DAY), '14:05:00')),
('SO900004', 4, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 24 DAY), '19:48:00')),
('SO900005', 5, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 21 DAY), '11:20:00')),
('SO900006', 2, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 18 DAY), '21:03:00')),
('SO900007', 3, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 15 DAY), '09:12:00')),
('SO900008', 4, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '16:40:00')),
('SO900009', 5, 0, 'COMPLETED',         NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY),  '13:55:00')),
('SO900010', 2, 0, 'SHIPPED',           NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY),  '18:26:00')),
('SO900011', 3, 0, 'PAID',              NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY),  '20:44:00')),
('SO900012', 2, 0, 'PAID',              NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY),  '08:30:00')),
('SO900013', 4, 0, 'PENDING_PAYMENT',   NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY),  '12:00:00')),
('SO900014', 5, 0, 'CANCELLED',         '不想要了', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '15:22:00')),
('SO900015', 2, 0, 'PENDING_PAYMENT',   NULL, TIMESTAMP(NOW() - INTERVAL 3 HOUR));

-- 订单项（自动快照商品信息）
INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity, subtotal)
SELECT o.id, p.id, p.name, p.image, p.price, spec.qty, p.price * spec.qty
FROM (
    SELECT 'SO900001' AS order_no, 1  AS product_id, 1 AS qty
    UNION ALL SELECT 'SO900002', 15, 2
    UNION ALL SELECT 'SO900003', 4,  1
    UNION ALL SELECT 'SO900004', 19, 1
    UNION ALL SELECT 'SO900005', 8,  1
    UNION ALL SELECT 'SO900005', 9,  1
    UNION ALL SELECT 'SO900006', 22, 2
    UNION ALL SELECT 'SO900007', 2,  1
    UNION ALL SELECT 'SO900008', 11, 1
    UNION ALL SELECT 'SO900009', 6,  1
    UNION ALL SELECT 'SO900010', 20, 1
    UNION ALL SELECT 'SO900011', 17, 1
    UNION ALL SELECT 'SO900012', 5,  1
    UNION ALL SELECT 'SO900012', 12, 1
    UNION ALL SELECT 'SO900013', 9,  1
    UNION ALL SELECT 'SO900014', 10, 1
    UNION ALL SELECT 'SO900015', 16, 1
) spec
JOIN orders o ON o.order_no = spec.order_no
JOIN product p ON p.id = spec.product_id;

-- 回填订单总金额
UPDATE orders o
SET total_amount = (SELECT IFNULL(SUM(oi.subtotal), 0) FROM order_item oi WHERE oi.order_id = o.id);

-- 支付记录（已支付订单：支付时间为下单后 5 分钟）
INSERT INTO payment (order_id, order_no, user_id, amount, status, pay_method, pay_time, created_at)
SELECT id, order_no, user_id, total_amount, 'SUCCESS', 'MOCK',
       DATE_ADD(created_at, INTERVAL 5 MINUTE),
       DATE_ADD(created_at, INTERVAL 5 MINUTE)
FROM orders
WHERE status IN ('PAID', 'SHIPPED', 'COMPLETED');

-- ---------------------------------------------------------------------
-- 9. 降价提醒（user 的演示数据）
-- ---------------------------------------------------------------------
INSERT INTO price_alert (user_id, product_id, platform_id, target_price, enabled, last_notified_at) VALUES
(2, 1,  NULL, 8200.00, 1, NULL),   -- 任一平台 iPhone 低于 8200 提醒
(2, 15, 3,    680.00,  1, NULL);   -- 拼多多 AF1 低于 680 提醒

-- ---------------------------------------------------------------------
-- 10. 站内通知
-- ---------------------------------------------------------------------
INSERT INTO notification (user_id, type, title, content, is_read, created_at) VALUES
(2, 'SYSTEM', '欢迎使用简购比价', '感谢注册简购比价！在这里你可以一键对比多平台价格，还能设置降价提醒，不错过任何优惠。', 1, DATE_SUB(NOW(), INTERVAL 30 DAY)),
(2, 'SYSTEM', '降价提醒功能已上线', '在商品比价页设置目标价，平台价格降到目标价以下时会第一时间通知你。', 0, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(3, 'SYSTEM', '欢迎使用简购比价', '感谢注册简购比价！祝您购物愉快。', 1, DATE_SUB(NOW(), INTERVAL 20 DAY));
