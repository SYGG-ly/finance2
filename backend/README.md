# 后端启动说明

## 技术栈

- Spring Boot 3
- Spring Security
- JWT
- MyBatis-Plus
- MySQL 8

## 启动前准备
1. 创建数据库并执行 [schema.sql](F:\实习项目\backend\src\main\resources\schema.sql)
2. 修改 [application.yml](F:\实习项目\backend\src\main\resources\application.yml) 中的数据库账号密码
3. 在当前目录执行：

```bash
mvn -DskipTests package
java -jar target/finance-system-1.0.0.jar
```

## 默认账号

- 超级管理员：`admin / 123456`
- 财务管理员：`finance / 123456`
- 普通用户：`user01 / 123456`

## 核心接口

- `POST /api/auth/login`
- `GET /api/auth/currentUser`
- `GET /api/users`
- `GET /api/roles`
- `GET /api/menus/tree`
- `GET /api/finance/categories`
- `GET /api/finance/records`
- `GET /api/finance/records/statistics`
