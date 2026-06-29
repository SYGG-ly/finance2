USE finance_system;

SET @has_bind_user_id := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_bank_card' AND COLUMN_NAME = 'bind_user_id'
);
SET @sql := IF(@has_bind_user_id = 0, 'ALTER TABLE finance_bank_card ADD COLUMN bind_user_id BIGINT NULL AFTER account_type', 'SELECT ''bind_user_id exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_bind_username := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_bank_card' AND COLUMN_NAME = 'bind_username'
);
SET @sql := IF(@has_bind_username = 0, 'ALTER TABLE finance_bank_card ADD COLUMN bind_username VARCHAR(50) NULL AFTER bind_user_id', 'SELECT ''bind_username exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_bind_real_name := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_bank_card' AND COLUMN_NAME = 'bind_real_name'
);
SET @sql := IF(@has_bind_real_name = 0, 'ALTER TABLE finance_bank_card ADD COLUMN bind_real_name VARCHAR(100) NULL AFTER bind_username', 'SELECT ''bind_real_name exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_initial_balance := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_bank_card' AND COLUMN_NAME = 'initial_balance'
);
SET @sql := IF(@has_initial_balance = 0, 'ALTER TABLE finance_bank_card ADD COLUMN initial_balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 AFTER bind_real_name', 'SELECT ''initial_balance exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_balance := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_bank_card' AND COLUMN_NAME = 'balance'
);
SET @sql := IF(@has_balance = 0, 'ALTER TABLE finance_bank_card ADD COLUMN balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 AFTER initial_balance', 'SELECT ''balance exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE finance_bank_card card
LEFT JOIN sys_user user ON user.id = card.creator_id AND user.deleted = 0
SET card.bind_user_id = COALESCE(card.bind_user_id, user.id),
    card.bind_username = COALESCE(card.bind_username, user.username),
    card.bind_real_name = COALESCE(card.bind_real_name, user.real_name),
    card.initial_balance = COALESCE(card.initial_balance, 0.00),
    card.balance = COALESCE(card.balance, 0.00)
WHERE card.deleted = 0;
