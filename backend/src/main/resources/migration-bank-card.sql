USE finance_system;

CREATE TABLE IF NOT EXISTS finance_bank_card (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  card_name VARCHAR(100) NOT NULL,
  bank_name VARCHAR(100) NOT NULL,
  card_no_masked VARCHAR(50) NOT NULL,
  card_no_last4 VARCHAR(10) NOT NULL,
  holder_name VARCHAR(100) NOT NULL,
  account_type VARCHAR(30) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(500),
  creator_id BIGINT NOT NULL,
  creator_name VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS finance_bank_card_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bank_card_id BIGINT NOT NULL,
  card_name VARCHAR(100) NOT NULL,
  bank_name VARCHAR(100) NOT NULL,
  card_no_masked VARCHAR(50) NOT NULL,
  operation_type VARCHAR(30) NOT NULL,
  amount DECIMAL(12,2),
  record_id BIGINT,
  description VARCHAR(500),
  operator_id BIGINT NOT NULL,
  operator_name VARCHAR(100) NOT NULL,
  operation_time DATETIME NOT NULL
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

SET @has_bank_card_id := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'finance_record'
    AND COLUMN_NAME = 'bank_card_id'
);

SET @alter_record_sql := IF(
  @has_bank_card_id = 0,
  'ALTER TABLE finance_record ADD COLUMN bank_card_id BIGINT NULL AFTER category_id',
  'SELECT ''finance_record.bank_card_id already exists'''
);

PREPARE alter_record_stmt FROM @alter_record_sql;
EXECUTE alter_record_stmt;
DEALLOCATE PREPARE alter_record_stmt;

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 100, CONVERT(0xE993B6E8A18CE58DA1E7AEA1E79086 USING utf8mb4), 'MENU', 0, '/bank-cards', 'bank-cards/layout', 'CreditCard', 8, 'bank-card:view', 1, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card:view' AND parent_id = 0 AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 101, CONVERT(0xE993B6E8A18CE58DA1E58897E8A1A8 USING utf8mb4), 'MENU', 100, '/bank-cards', 'bank-cards/index', 'CreditCard', 1, 'bank-card:view', 1, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE route_path = '/bank-cards' AND parent_id = 100 AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 102, CONVERT(0xE993B6E8A18CE58DA1E6938DE4BD9CE697A5E5BF97 USING utf8mb4), 'MENU', 100, '/bank-card-logs', 'bank-cards/logs', 'DocumentChecked', 2, 'bank-card-log:view', 1, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card-log:view' AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 103, CONVERT(0xE696B0E5A29EE993B6E8A18CE58DA1 USING utf8mb4), 'BUTTON', 101, '', '', '', 1, 'bank-card:create', 0, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card:create' AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 104, CONVERT(0xE7BC96E8BE91E993B6E8A18CE58DA1 USING utf8mb4), 'BUTTON', 101, '', '', '', 2, 'bank-card:edit', 0, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card:edit' AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 105, CONVERT(0xE8A7A3E7BB91E993B6E8A18CE58DA1 USING utf8mb4), 'BUTTON', 101, '', '', '', 3, 'bank-card:unbind', 0, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card:unbind' AND deleted = 0);

INSERT INTO sys_menu (id, menu_name, menu_type, parent_id, route_path, component_path, icon, sort_no, permission_code, visible, status, created_at, updated_at, deleted)
SELECT 106, CONVERT(0xE8AEBEE7BDAEE9BB98E8AEA4E993B6E8A18CE58DA1 USING utf8mb4), 'BUTTON', 101, '', '', '', 4, 'bank-card:default', 0, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'bank-card:default' AND deleted = 0);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT role_id, menu_id
FROM (
  SELECT r.id AS role_id, m.id AS menu_id
  FROM sys_role r
  JOIN sys_menu m ON m.permission_code IN (
    'bank-card:view',
    'bank-card-log:view',
    'bank-card:create',
    'bank-card:edit',
    'bank-card:unbind',
    'bank-card:default'
  )
  WHERE r.role_code IN ('SUPER_ADMIN', 'FINANCE_ADMIN', 'NORMAL_USER')
) grants
WHERE NOT EXISTS (
  SELECT 1
  FROM sys_role_menu existing
  WHERE existing.role_id = grants.role_id
    AND existing.menu_id = grants.menu_id
);

INSERT INTO finance_bank_card (card_name, bank_name, card_no_masked, card_no_last4, holder_name, account_type, is_default, status, remark, creator_id, creator_name, created_at, updated_at, deleted)
SELECT CONVERT(0xE9BB98E8AEA4E6BC94E7A4BAE58DA1 USING utf8mb4), CONVERT(0xE4B8ADE59BBDE993B6E8A18C USING utf8mb4), '**** **** **** 3150', '3150', CONVERT(0xE699AEE9809AE794A8E688B7 USING utf8mb4), 'DEBIT', 1, 1, CONVERT(0xE695B0E68DAEE5BA93E5A29EE9878FE8849AE69CACE5889DE5A78BE58C96 USING utf8mb4), 3, 'user01', NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM finance_bank_card WHERE deleted = 0);
