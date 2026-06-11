CREATE DATABASE IF NOT EXISTS finance_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE finance_system;

DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_operation_log;
DROP TABLE IF EXISTS finance_record;
DROP TABLE IF EXISTS finance_category;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_name VARCHAR(100) NOT NULL,
  role_code VARCHAR(50) NOT NULL,
  remark VARCHAR(500),
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(100) NOT NULL,
  mobile VARCHAR(20),
  role_id BIGINT NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  menu_name VARCHAR(150) NOT NULL,
  menu_type VARCHAR(20) NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  route_path VARCHAR(200),
  component_path VARCHAR(200),
  icon VARCHAR(100),
  sort_no INT NOT NULL DEFAULT 1,
  permission_code VARCHAR(100),
  visible TINYINT NOT NULL DEFAULT 1,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE sys_role_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE finance_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_name VARCHAR(100) NOT NULL,
  category_type VARCHAR(20) NOT NULL,
  sort_no INT NOT NULL DEFAULT 1,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE finance_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  record_type VARCHAR(20) NOT NULL,
  category_id BIGINT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  business_date DATETIME NOT NULL,
  remark VARCHAR(500),
  creator_id BIGINT NOT NULL,
  creator_name VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE sys_operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  module_name VARCHAR(100) NOT NULL,
  operation_type VARCHAR(50) NOT NULL,
  operator_id BIGINT NOT NULL,
  operator_name VARCHAR(100) NOT NULL,
  request_uri VARCHAR(255) NOT NULL,
  request_method VARCHAR(20) NOT NULL,
  request_param TEXT,
  result_status TINYINT NOT NULL DEFAULT 1,
  operation_time DATETIME NOT NULL
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO sys_role (id, role_name, role_code, remark, status, created_at, updated_at, deleted) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统最高权限', 1, NOW(), NOW(), 0),
(2, '财务管理员', 'FINANCE_ADMIN', '管理财务与分类', 1, NOW(), NOW(), 0),
(3, '普通用户', 'NORMAL_USER', '维护个人账务', 1, NOW(), NOW(), 0);

INSERT INTO sys_user (id, username, password, real_name, mobile, role_id, status, created_at, updated_at, deleted) VALUES
(1, 'admin', '$2a$12$dQEwn23sFvAOBTLfE8RzyucGduR6.A/mrbJ6tiYxQilQg1FUBKeBK', '系统管理员', '13800000000', 1, 1, NOW(), NOW(), 0),
(2, 'finance', '$2a$12$dQEwn23sFvAOBTLfE8RzyucGduR6.A/mrbJ6tiYxQilQg1FUBKeBK', '财务管理员', '13800000001', 2, 1, NOW(), NOW(), 0),
(3, 'user01', '$2a$12$dQEwn23sFvAOBTLfE8RzyucGduR6.A/mrbJ6tiYxQilQg1FUBKeBK', '普通用户', '13800000002', 3, 1, NOW(), NOW(), 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted) VALUES
(1, '工作台', 'MENU', 0, '/dashboard', 'dashboard/index', 'House', 1, 'dashboard:view', 1, 1, NOW(), NOW(), 0),
(2, '用户管理', 'MENU', 0, '/users', 'users/index', 'User', 2, 'user:view', 1, 1, NOW(), NOW(), 0),
(3, '角色管理', 'MENU', 0, '/roles', 'roles/index', 'UserFilled', 3, 'role:view', 1, 1, NOW(), NOW(), 0),
(4, '菜单管理', 'MENU', 0, '/menus', 'menus/index', 'Menu', 4, 'menu:view', 1, 1, NOW(), NOW(), 0),
(5, '分类管理', 'MENU', 0, '/categories', 'categories/index', 'Collection', 5, 'category:view', 1, 1, NOW(), NOW(), 0),
(6, '收支记录', 'MENU', 0, '/records', 'records/index', 'Tickets', 6, 'record:view', 1, 1, NOW(), NOW(), 0),
(22, '操作日志', 'MENU', 0, '/logs', 'logs/index', 'Document', 7, 'log:view', 1, 1, NOW(), NOW(), 0),
(7, '新增用户', 'BUTTON', 2, '', '', '', 1, 'user:create', 0, 1, NOW(), NOW(), 0),
(8, '编辑用户', 'BUTTON', 2, '', '', '', 2, 'user:edit', 0, 1, NOW(), NOW(), 0),
(9, '重置密码', 'BUTTON', 2, '', '', '', 3, 'user:reset', 0, 1, NOW(), NOW(), 0),
(10, '新增角色', 'BUTTON', 3, '', '', '', 1, 'role:create', 0, 1, NOW(), NOW(), 0),
(11, '编辑角色', 'BUTTON', 3, '', '', '', 2, 'role:edit', 0, 1, NOW(), NOW(), 0),
(12, '删除角色', 'BUTTON', 3, '', '', '', 3, 'role:delete', 0, 1, NOW(), NOW(), 0),
(13, '分配权限', 'BUTTON', 3, '', '', '', 4, 'role:grant', 0, 1, NOW(), NOW(), 0),
(14, '编辑菜单', 'BUTTON', 4, '', '', '', 1, 'menu:edit', 0, 1, NOW(), NOW(), 0),
(15, '删除菜单', 'BUTTON', 4, '', '', '', 2, 'menu:delete', 0, 1, NOW(), NOW(), 0),
(16, '编辑分类', 'BUTTON', 5, '', '', '', 1, 'category:edit', 0, 1, NOW(), NOW(), 0),
(17, '删除分类', 'BUTTON', 5, '', '', '', 2, 'category:delete', 0, 1, NOW(), NOW(), 0),
(18, '新增记录', 'BUTTON', 6, '', '', '', 1, 'record:create', 0, 1, NOW(), NOW(), 0),
(19, '编辑记录', 'BUTTON', 6, '', '', '', 2, 'record:edit', 0, 1, NOW(), NOW(), 0),
(20, '删除记录', 'BUTTON', 6, '', '', '', 3, 'record:delete', 0, 1, NOW(), NOW(), 0),
(21, '导出记录', 'BUTTON', 6, '', '', '', 4, 'record:export', 0, 1, NOW(), NOW(), 0);

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20), (1, 21), (1, 22),
(2, 1), (2, 5), (2, 6), (2, 16), (2, 17), (2, 18), (2, 19), (2, 20), (2, 21),
(3, 1), (3, 6), (3, 18), (3, 19), (3, 20);

INSERT INTO finance_category (id, category_name, category_type, sort_no, status, remark, created_at, updated_at, deleted) VALUES
(1, '工资', 'INCOME', 1, 1, '默认收入分类', NOW(), NOW(), 0),
(2, '奖金', 'INCOME', 2, 1, '默认收入分类', NOW(), NOW(), 0),
(3, '餐饮', 'EXPENSE', 1, 1, '默认支出分类', NOW(), NOW(), 0),
(4, '交通', 'EXPENSE', 2, 1, '默认支出分类', NOW(), NOW(), 0),
(5, '购物', 'EXPENSE', 3, 1, '默认支出分类', NOW(), NOW(), 0);

INSERT INTO finance_record (record_type, category_id, amount, business_date, remark, creator_id, creator_name, created_at, updated_at, deleted) VALUES
('INCOME', 1, 9500.00, NOW(), '月度工资', 1, 'admin', NOW(), NOW(), 0),
('INCOME', 2, 1200.00, DATE_SUB(NOW(), INTERVAL 2 DAY), '绩效奖金', 1, 'admin', NOW(), NOW(), 0),
('EXPENSE', 3, 120.50, NOW(), '午餐', 3, 'user01', NOW(), NOW(), 0),
('EXPENSE', 4, 30.00, DATE_SUB(NOW(), INTERVAL 1 DAY), '打车', 3, 'user01', NOW(), NOW(), 0),
('EXPENSE', 5, 399.00, DATE_SUB(NOW(), INTERVAL 3 DAY), '日用品采购', 2, 'finance', NOW(), NOW(), 0);
