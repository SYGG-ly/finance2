USE finance_system;
SELECT id, username, real_name, HEX(real_name) AS real_name_hex FROM sys_user WHERE username='admin';
SELECT id, role_name, HEX(role_name) AS role_name_hex FROM sys_role WHERE id=1;
SELECT id, menu_name, HEX(menu_name) AS menu_name_hex FROM sys_menu WHERE id IN (1,2,3);
