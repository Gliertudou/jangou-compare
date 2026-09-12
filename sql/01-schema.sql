-- =====================================================================
-- 简购比价 - 数据库初始化脚本（表结构）
-- MySQL 8.x / utf8mb4
-- =====================================================================

CREATE DATABASE IF NOT EXISTS shop_compare DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shop_compare;

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 用户表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`   VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    `nickname`   VARCHAR(50)  NULL COMMENT '昵称',
    `phone`      VARCHAR(20)  NULL COMMENT '手机号',
    `email`      VARCHAR(100) NULL COMMENT '邮箱',
    `avatar`     VARCHAR(255) NULL COMMENT '头像',
    `role`       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: USER/ADMIN',
    `status`     TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB COMMENT ='用户';

-- ---------------------------------------------------------------------
-- 商品分类表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `category` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon`       VARCHAR(255) NULL COMMENT '图标',
    `sort`       INT         NOT NULL DEFAULT 0 COMMENT '排序(越小越靠前)',
    `status`     TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT ='商品分类';

-- ---------------------------------------------------------------------
-- 商品表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `product` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name`        VARCHAR(100)  NOT NULL COMMENT '商品名称',
    `category_id` BIGINT        NOT NULL COMMENT '分类ID',
    `image`       VARCHAR(500)  NULL COMMENT '商品主图',
    `description` TEXT          NULL COMMENT '商品描述',
    `price`       DECIMAL(10,2) NOT NULL COMMENT '基准价',
    `stock`       INT           NOT NULL DEFAULT 0 COMMENT '库存',
    `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 1上架 0下架',
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`)
) ENGINE = InnoDB COMMENT ='商品';

-- ---------------------------------------------------------------------
-- 购物车表（每用户一个）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cart` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user` (`user_id`)
) ENGINE = InnoDB COMMENT ='购物车';

-- ---------------------------------------------------------------------
-- 购物车项表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cart_item` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    `cart_id`    BIGINT   NOT NULL COMMENT '购物车ID',
    `product_id` BIGINT   NOT NULL COMMENT '商品ID',
    `quantity`   INT      NOT NULL DEFAULT 1 COMMENT '数量',
    `selected`   TINYINT  NOT NULL DEFAULT 1 COMMENT '是否选中: 1选中 0未选中',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cart_product` (`cart_id`, `product_id`)
) ENGINE = InnoDB COMMENT ='购物车项';

-- ---------------------------------------------------------------------
-- 订单表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `orders` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`     VARCHAR(32)   NOT NULL COMMENT '订单号',
    `user_id`      BIGINT        NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `status`       VARCHAR(20)   NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '状态: PENDING_PAYMENT/PAID/SHIPPED/COMPLETED/CANCELLED',
    `remark`       VARCHAR(255)  NULL COMMENT '备注',
    `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB COMMENT ='订单';

-- ---------------------------------------------------------------------
-- 订单项表（快照商品信息）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `order_item` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
    `order_id`      BIGINT        NOT NULL COMMENT '订单ID',
    `product_id`    BIGINT        NOT NULL COMMENT '商品ID',
    `product_name`  VARCHAR(100)  NOT NULL COMMENT '商品名称(快照)',
    `product_image` VARCHAR(500)  NULL COMMENT '商品主图(快照)',
    `price`         DECIMAL(10,2) NOT NULL COMMENT '成交单价',
    `quantity`      INT           NOT NULL COMMENT '数量',
    `subtotal`      DECIMAL(10,2) NOT NULL COMMENT '小计',
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_product` (`product_id`)
) ENGINE = InnoDB COMMENT ='订单项';

-- ---------------------------------------------------------------------
-- 支付记录表（模拟支付）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `payment` (
    `id`         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '支付ID',
    `order_id`   BIGINT        NOT NULL COMMENT '订单ID',
    `order_no`   VARCHAR(32)   NOT NULL COMMENT '订单号',
    `user_id`    BIGINT        NOT NULL COMMENT '用户ID',
    `amount`     DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `status`     VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/SUCCESS/FAILED/CANCELLED',
    `pay_method` VARCHAR(20)   NOT NULL DEFAULT 'MOCK' COMMENT '支付方式: MOCK模拟',
    `pay_time`   DATETIME      NULL COMMENT '支付成功时间',
    `created_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_pay_time` (`pay_time`)
) ENGINE = InnoDB COMMENT ='支付记录';

-- ---------------------------------------------------------------------
-- 比价平台表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `platform` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '平台ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '平台名称',
    `code`        VARCHAR(50)  NOT NULL COMMENT '平台编码',
    `logo`        VARCHAR(255) NULL COMMENT '品牌色(前端展示用)',
    `source_type` VARCHAR(20)  NOT NULL DEFAULT 'MOCK' COMMENT '价格来源: MOCK/OPEN_API/PUBLIC_PAGE',
    `base_url`    VARCHAR(255) NULL COMMENT '开放API地址(OPEN_API类型使用)',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB COMMENT ='比价平台';

-- ---------------------------------------------------------------------
-- 平台商品表（映射与当前价格）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `platform_product` (
    `id`                    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '平台商品ID',
    `product_id`            BIGINT        NOT NULL COMMENT '商品ID',
    `platform_id`           BIGINT        NOT NULL COMMENT '平台ID',
    `platform_product_name` VARCHAR(150)  NULL COMMENT '平台侧商品名称',
    `platform_product_url`  VARCHAR(500)  NULL COMMENT '平台侧商品链接(演示链接)',
    `current_price`         DECIMAL(10,2) NOT NULL COMMENT '当前价',
    `shipping_fee`          DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '运费',
    `coupon_amount`         DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
    `final_price`           DECIMAL(10,2) NOT NULL COMMENT '到手价=当前价+运费-优惠',
    `update_time`           DATETIME      NULL COMMENT '最近采集更新时间',
    `status`                TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 1正常 0停用',
    `created_at`            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_platform` (`product_id`, `platform_id`),
    KEY `idx_platform` (`platform_id`)
) ENGINE = InnoDB COMMENT ='平台商品';

-- ---------------------------------------------------------------------
-- 历史价格表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `price_history` (
    `id`                 BIGINT        NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `platform_product_id` BIGINT       NOT NULL COMMENT '平台商品ID',
    `price`              DECIMAL(10,2) NOT NULL COMMENT '当前价',
    `shipping_fee`       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '运费',
    `coupon_amount`      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
    `final_price`        DECIMAL(10,2) NOT NULL COMMENT '到手价',
    `captured_at`        DATETIME      NOT NULL COMMENT '采集时间',
    PRIMARY KEY (`id`),
    KEY `idx_pp_time` (`platform_product_id`, `captured_at`)
) ENGINE = InnoDB COMMENT ='历史价格';

-- ---------------------------------------------------------------------
-- 降价提醒表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `price_alert` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
    `user_id`         BIGINT        NOT NULL COMMENT '用户ID',
    `product_id`      BIGINT        NOT NULL COMMENT '商品ID',
    `platform_id`     BIGINT        NULL COMMENT '平台ID(空表示任一平台)',
    `target_price`    DECIMAL(10,2) NOT NULL COMMENT '目标到手价',
    `enabled`         TINYINT       NOT NULL DEFAULT 1 COMMENT '是否启用: 1启用 0停用',
    `last_notified_at` DATETIME     NULL COMMENT '最近通知时间(防重复)',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_product` (`product_id`)
) ENGINE = InnoDB COMMENT ='降价提醒';

-- ---------------------------------------------------------------------
-- 站内通知表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `notification` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id`    BIGINT       NOT NULL COMMENT '用户ID',
    `type`       VARCHAR(30)  NOT NULL DEFAULT 'SYSTEM' COMMENT '类型: PRICE_DROP/SYSTEM',
    `title`      VARCHAR(100) NULL COMMENT '标题',
    `content`    VARCHAR(500) NULL COMMENT '内容',
    `is_read`    TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读: 1已读 0未读',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE = InnoDB COMMENT ='站内通知';

-- ---------------------------------------------------------------------
-- 采集任务表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collect_task` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `name`            VARCHAR(100) NOT NULL COMMENT '任务名称',
    `platform_id`     BIGINT       NOT NULL COMMENT '平台ID',
    `cron`            VARCHAR(50)  NOT NULL COMMENT 'Quartz cron表达式',
    `enabled`         TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用: 1启用 0停用',
    `retry_count`     INT          NOT NULL DEFAULT 0 COMMENT '失败重试次数',
    `timeout_seconds` INT          NOT NULL DEFAULT 30 COMMENT '超时时间(秒)',
    `last_run_time`   DATETIME     NULL COMMENT '最近执行时间',
    `next_run_time`   DATETIME     NULL COMMENT '下次执行时间',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_platform` (`platform_id`)
) ENGINE = InnoDB COMMENT ='采集任务';

-- ---------------------------------------------------------------------
-- 采集日志表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collect_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `task_id`     BIGINT       NULL COMMENT '任务ID',
    `platform_id` BIGINT       NULL COMMENT '平台ID',
    `status`      VARCHAR(20)  NOT NULL COMMENT '状态: SUCCESS/FAILED',
    `message`     VARCHAR(500) NULL COMMENT '说明',
    `items_count` INT          NOT NULL DEFAULT 0 COMMENT '采集条数',
    `cost_ms`     BIGINT       NOT NULL DEFAULT 0 COMMENT '耗时(毫秒)',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_task` (`task_id`),
    KEY `idx_created` (`created_at`)
) ENGINE = InnoDB COMMENT ='采集日志';
