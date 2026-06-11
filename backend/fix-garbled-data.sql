USE finance_system;

UPDATE sys_role SET role_name = '超级管理员', remark = '系统最高权限' WHERE id = 1;
UPDATE sys_role SET role_name = '财务管理员', remark = '管理财务与分类' WHERE id = 2;
UPDATE sys_role SET role_name = '普通用户', remark = '维护个人账务' WHERE id = 3;

UPDATE sys_user SET real_name = '系统管理员' WHERE id = 1;
UPDATE sys_user SET real_name = '财务管理员' WHERE id = 2;
UPDATE sys_user SET real_name = '普通用户' WHERE id = 3;

UPDATE sys_menu SET menu_name = '工作台' WHERE id = 1;
UPDATE sys_menu SET menu_name = '用户管理' WHERE id = 2;
UPDATE sys_menu SET menu_name = '角色管理' WHERE id = 3;
UPDATE sys_menu SET menu_name = '菜单管理' WHERE id = 4;
UPDATE sys_menu SET menu_name = '分类管理' WHERE id = 5;
UPDATE sys_menu SET menu_name = '收支记录' WHERE id = 6;
UPDATE sys_menu SET menu_name = '新增用户' WHERE id = 7;
UPDATE sys_menu SET menu_name = '编辑用户' WHERE id = 8;
UPDATE sys_menu SET menu_name = '重置密码' WHERE id = 9;
UPDATE sys_menu SET menu_name = '新增角色' WHERE id = 10;
UPDATE sys_menu SET menu_name = '编辑角色' WHERE id = 11;
UPDATE sys_menu SET menu_name = '删除角色' WHERE id = 12;
UPDATE sys_menu SET menu_name = '分配权限' WHERE id = 13;
UPDATE sys_menu SET menu_name = '编辑菜单' WHERE id = 14;
UPDATE sys_menu SET menu_name = '删除菜单' WHERE id = 15;
UPDATE sys_menu SET menu_name = '编辑分类' WHERE id = 16;
UPDATE sys_menu SET menu_name = '删除分类' WHERE id = 17;
UPDATE sys_menu SET menu_name = '新增记录' WHERE id = 18;
UPDATE sys_menu SET menu_name = '编辑记录' WHERE id = 19;
UPDATE sys_menu SET menu_name = '删除记录' WHERE id = 20;
UPDATE sys_menu SET menu_name = '导出记录' WHERE id = 21;
UPDATE sys_menu SET menu_name = '操作日志' WHERE id = 22;
UPDATE sys_menu SET deleted = 1 WHERE id = 23;

UPDATE finance_category SET category_name = '工资', remark = '默认收入分类' WHERE id = 1;
UPDATE finance_category SET category_name = '奖金', remark = '默认收入分类' WHERE id = 2;
UPDATE finance_category SET category_name = '餐饮', remark = '默认支出分类' WHERE id = 3;
UPDATE finance_category SET category_name = '交通', remark = '默认支出分类' WHERE id = 4;
UPDATE finance_category SET category_name = '购物', remark = '默认支出分类' WHERE id = 5;

UPDATE finance_record SET remark = '月度工资' WHERE id = 1;
UPDATE finance_record SET remark = '绩效奖金' WHERE id = 2;
UPDATE finance_record SET remark = '午餐' WHERE id = 3;
UPDATE finance_record SET remark = '打车' WHERE id = 4;
UPDATE finance_record SET remark = '日用品采购' WHERE id = 5;
