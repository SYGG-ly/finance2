USE finance_system;

UPDATE sys_user
SET password = '$2b$12$AKq2VNCcIhWQjPY0M5i4t.ftHH5A5vtOKdr2PEaRYQl23tC1aBfES'
WHERE username IN ('admin', 'finance', 'user01');

SELECT username, password FROM sys_user;
