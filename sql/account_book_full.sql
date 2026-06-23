-- ============================================================
-- 在线记账本 - 完整数据库初始化脚本（建库 + 表结构 + 测试数据）
-- MySQL 8.0+
--
-- 说明：整合原 init.sql 与 migrate_admin.sql，适用于全新安装。
-- 所有测试账号密码均为：123456（BCrypt）
--
-- 账号一览：
--   admin  - 管理员 ADMIN
--   demo   - 普通用户 USER（账单较多，便于图表演示）
--   alice  - 普通用户 USER
--   bob    - 普通用户 USER
--   locked - 普通用户 USER，已禁用（用于测试禁用登录）
-- ============================================================

CREATE DATABASE IF NOT EXISTS account_book
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE account_book;

-- ------------------------------------------------------------
-- 删表（注意外键顺序）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS bill;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS user;

-- ------------------------------------------------------------
-- 用户表（含角色 role、状态 status）
-- ------------------------------------------------------------
CREATE TABLE user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
  nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  role        VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT 'USER-普通用户 ADMIN-管理员',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1-启用 0-禁用',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  KEY idx_role (role),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 分类表
-- ------------------------------------------------------------
CREATE TABLE category (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT       NOT NULL COMMENT '所属用户ID',
  name        VARCHAR(50)  NOT NULL COMMENT '分类名称',
  type        VARCHAR(10)  NOT NULL COMMENT 'income-收入 expense-支出',
  sort_order  INT          DEFAULT 0 COMMENT '排序',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_user_type (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收支分类表';

-- ------------------------------------------------------------
-- 账单表
-- ------------------------------------------------------------
CREATE TABLE bill (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT        NOT NULL COMMENT '所属用户ID',
  category_id BIGINT        NOT NULL COMMENT '分类ID',
  amount      DECIMAL(12,2) NOT NULL COMMENT '金额(正数)',
  type        VARCHAR(10)   NOT NULL COMMENT 'income/expense，与分类一致',
  bill_date   DATE          NOT NULL COMMENT '账单日期',
  remark      VARCHAR(200)  DEFAULT NULL COMMENT '备注',
  create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_user_date (user_id, bill_date),
  KEY idx_category_id (category_id),
  CONSTRAINT fk_bill_category FOREIGN KEY (category_id) REFERENCES category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表';

-- ------------------------------------------------------------
-- 测试用户（密码均为 123456）
-- BCrypt: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
-- ------------------------------------------------------------
INSERT INTO user (username, password, nickname, role, status, create_time) VALUES
('admin',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'ADMIN', 1, DATE_SUB(NOW(), INTERVAL 90 DAY)),
('demo',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示用户',   'USER',  1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
('alice',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '爱丽丝',     'USER',  1, DATE_SUB(NOW(), INTERVAL 30 DAY)),
('bob',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '鲍勃',       'USER',  1, DATE_SUB(NOW(), INTERVAL 15 DAY)),
('locked', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '已禁用账号', 'USER',  0, DATE_SUB(NOW(), INTERVAL 10 DAY));

SET @uid_admin  = (SELECT id FROM user WHERE username = 'admin'  LIMIT 1);
SET @uid_demo   = (SELECT id FROM user WHERE username = 'demo'   LIMIT 1);
SET @uid_alice  = (SELECT id FROM user WHERE username = 'alice'  LIMIT 1);
SET @uid_bob    = (SELECT id FROM user WHERE username = 'bob'    LIMIT 1);
SET @uid_locked = (SELECT id FROM user WHERE username = 'locked' LIMIT 1);

-- ------------------------------------------------------------
-- 默认分类（各用户一套）
-- ------------------------------------------------------------
INSERT INTO category (user_id, name, type, sort_order) VALUES
(@uid_admin,  '餐饮',     'expense', 1),
(@uid_admin,  '交通',     'expense', 2),
(@uid_admin,  '购物',     'expense', 3),
(@uid_admin,  '其他支出', 'expense', 4),
(@uid_admin,  '工资',     'income',  1),
(@uid_admin,  '奖金',     'income',  2),
(@uid_admin,  '其他收入', 'income',  3),

(@uid_demo,   '餐饮',     'expense', 1),
(@uid_demo,   '交通',     'expense', 2),
(@uid_demo,   '购物',     'expense', 3),
(@uid_demo,   '其他支出', 'expense', 4),
(@uid_demo,   '工资',     'income',  1),
(@uid_demo,   '奖金',     'income',  2),
(@uid_demo,   '其他收入', 'income',  3),

(@uid_alice,  '餐饮',     'expense', 1),
(@uid_alice,  '交通',     'expense', 2),
(@uid_alice,  '购物',     'expense', 3),
(@uid_alice,  '其他支出', 'expense', 4),
(@uid_alice,  '工资',     'income',  1),
(@uid_alice,  '奖金',     'income',  2),
(@uid_alice,  '其他收入', 'income',  3),

(@uid_bob,    '餐饮',     'expense', 1),
(@uid_bob,    '交通',     'expense', 2),
(@uid_bob,    '购物',     'expense', 3),
(@uid_bob,    '其他支出', 'expense', 4),
(@uid_bob,    '工资',     'income',  1),
(@uid_bob,    '奖金',     'income',  2),
(@uid_bob,    '其他收入', 'income',  3),

(@uid_locked, '餐饮',     'expense', 1),
(@uid_locked, '交通',     'expense', 2),
(@uid_locked, '购物',     'expense', 3),
(@uid_locked, '其他支出', 'expense', 4),
(@uid_locked, '工资',     'income',  1),
(@uid_locked, '奖金',     'income',  2),
(@uid_locked, '其他收入', 'income',  3);

-- ------------------------------------------------------------
-- 测试账单：demo 用户（跨多月，便于财务分析图表）
-- ------------------------------------------------------------
INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 8000.00, 'income', DATE_FORMAT(CURDATE(), '%Y-%m-01'), '本月工资'
FROM category WHERE user_id = @uid_demo AND name = '工资' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 1200.00, 'income', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-15'), '上月兼职'
FROM category WHERE user_id = @uid_demo AND name = '其他收入' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 7500.00, 'income', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-01'), '上月工资'
FROM category WHERE user_id = @uid_demo AND name = '工资' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 6800.00, 'income', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m-01'), '两个月前工资'
FROM category WHERE user_id = @uid_demo AND name = '工资' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 35.50, 'expense', CURDATE(), '午餐'
FROM category WHERE user_id = @uid_demo AND name = '餐饮' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 42.00, 'expense', DATE_SUB(CURDATE(), INTERVAL 1 DAY), '晚餐'
FROM category WHERE user_id = @uid_demo AND name = '餐饮' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 18.00, 'expense', DATE_SUB(CURDATE(), INTERVAL 2 DAY), '地铁'
FROM category WHERE user_id = @uid_demo AND name = '交通' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 299.00, 'expense', DATE_SUB(CURDATE(), INTERVAL 3 DAY), '网购日用品'
FROM category WHERE user_id = @uid_demo AND name = '购物' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 156.80, 'expense', DATE_SUB(CURDATE(), INTERVAL 5 DAY), '超市'
FROM category WHERE user_id = @uid_demo AND name = '购物' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 520.00, 'expense', DATE_FORMAT(CURDATE(), '%Y-%m-10'), '本月交通汇总'
FROM category WHERE user_id = @uid_demo AND name = '交通' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 880.00, 'expense', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-08'), '上月餐饮'
FROM category WHERE user_id = @uid_demo AND name = '餐饮' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 1500.00, 'expense', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-20'), '上月购物'
FROM category WHERE user_id = @uid_demo AND name = '购物' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 2000.00, 'income', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m-20'), '季度奖金'
FROM category WHERE user_id = @uid_demo AND name = '奖金' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_demo, id, 2100.00, 'expense', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m-12'), '两个月前支出'
FROM category WHERE user_id = @uid_demo AND name = '其他支出' LIMIT 1;

-- ------------------------------------------------------------
-- 测试账单：alice
-- ------------------------------------------------------------
INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_alice, id, 6500.00, 'income', DATE_FORMAT(CURDATE(), '%Y-%m-01'), '工资'
FROM category WHERE user_id = @uid_alice AND name = '工资' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_alice, id, 68.00, 'expense', CURDATE(), '咖啡'
FROM category WHERE user_id = @uid_alice AND name = '餐饮' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_alice, id, 199.00, 'expense', DATE_SUB(CURDATE(), INTERVAL 4 DAY), '书籍'
FROM category WHERE user_id = @uid_alice AND name = '购物' LIMIT 1;

-- ------------------------------------------------------------
-- 测试账单：bob
-- ------------------------------------------------------------
INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_bob, id, 7200.00, 'income', DATE_FORMAT(CURDATE(), '%Y-%m-05'), '工资'
FROM category WHERE user_id = @uid_bob AND name = '工资' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_bob, id, 45.00, 'expense', DATE_SUB(CURDATE(), INTERVAL 1 DAY), '打车'
FROM category WHERE user_id = @uid_bob AND name = '交通' LIMIT 1;

-- ------------------------------------------------------------
-- 测试账单：admin（少量个人记账）
-- ------------------------------------------------------------
INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_admin, id, 28.00, 'expense', CURDATE(), '工作餐'
FROM category WHERE user_id = @uid_admin AND name = '餐饮' LIMIT 1;

INSERT INTO bill (user_id, category_id, amount, type, bill_date, remark)
SELECT @uid_admin, id, 10000.00, 'income', DATE_FORMAT(CURDATE(), '%Y-%m-01'), '管理岗位薪资'
FROM category WHERE user_id = @uid_admin AND name = '工资' LIMIT 1;

-- locked 用户无账单（已禁用，仅用于登录测试）

-- ------------------------------------------------------------
-- 完成
-- ------------------------------------------------------------
SELECT 'account_book 初始化完成' AS message;
SELECT username, nickname, role, status FROM user ORDER BY id;
