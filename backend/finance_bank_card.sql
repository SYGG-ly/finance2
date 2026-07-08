-- 银行卡管理模块 - 数据库迁移脚本
-- 在已有数据库上执行此脚本以添加银行卡管理相关表结构
-- 适用数据库：finance_system / finance_system2

-- 1. 新增加银行卡表
DROP TABLE IF EXISTS finance_bank_card;
CREATE TABLE finance_bank_card (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bank_name VARCHAR(100) NOT NULL COMMENT '银行名称',
  card_name VARCHAR(100) NOT NULL COMMENT '银行卡名称/别名',
  card_number VARCHAR(50) NOT NULL COMMENT '脱敏卡号',
  card_type VARCHAR(20) NOT NULL COMMENT '卡类型（储蓄卡/信用卡/其他）',
  initial_balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '初始余额',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1=启用 0=禁用',
  remark VARCHAR(500) COMMENT '备注',
  creator_id BIGINT NOT NULL COMMENT '创建人ID',
  creator_name VARCHAR(100) NOT NULL COMMENT '创建人名称',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 2. 收支记录表新增可空 bank_card_id 字段
ALTER TABLE finance_record ADD COLUMN bank_card_id BIGINT NULL COMMENT '关联银行卡ID';

-- 3. 初始化银行卡管理菜单和按钮权限
INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted) VALUES
(23, '银行卡管理', 'MENU', 0, '/bank-cards', 'bank-cards/index', 'CreditCard', 8, 'bank-card:view', 1, 1, NOW(), NOW(), 0),
(24, '新增银行卡', 'BUTTON', 23, '', '', '', 1, 'bank-card:create', 0, 1, NOW(), NOW(), 0),
(25, '编辑银行卡', 'BUTTON', 23, '', '', '', 2, 'bank-card:edit', 0, 1, NOW(), NOW(), 0),
(26, '启用/禁用', 'BUTTON', 23, '', '', '', 3, 'bank-card:toggle', 0, 1, NOW(), NOW(), 0),
(27, '删除银行卡', 'BUTTON', 23, '', '', '', 4, 'bank-card:delete', 0, 1, NOW(), NOW(), 0),
(28, '查看关联记录', 'BUTTON', 23, '', '', '', 5, 'bank-card:view-records', 0, 1, NOW(), NOW(), 0);

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28),
(2, 23);

-- 4. 示例银行卡数据
INSERT INTO finance_bank_card (id, bank_name, card_name, card_number, card_type, initial_balance, status, remark, creator_id, creator_name, created_at, updated_at, deleted) VALUES
(1, '中国工商银行', '工资卡', '6222 **** **** 1234', '储蓄卡', 5000.00, 1, '每月工资入账', 1, '系统管理员', NOW(), NOW(), 0),
(2, '招商银行', '日常消费卡', '6226 **** **** 5678', '储蓄卡', 2000.00, 1, NULL, 1, '系统管理员', NOW(), NOW(), 0);
