USE finance_system;
SELECT id, username, password, LENGTH(password) AS len FROM sys_user WHERE username='admin';
