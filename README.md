# 后台权限管理与财务收支记账系统

项目采用前后端分离架构，包含后台权限管理与财务收支记账功能。

## 目录结构

```text
F:\实习项目
  ├─ frontend  Vue 3 + Vite + Element Plus
  └─ backend   Spring Boot 3 + Security + JWT + MyBatis-Plus
```

## 当前完成情况

### 已完成

- 后端基础工程搭建
- JWT 登录认证
- 用户管理接口
- 角色管理接口
- 菜单管理接口
- 收支分类接口
- 收支记录接口
- 金额统计接口
- 前端登录页
- 前端主布局与菜单
- 用户、角色、菜单、分类、记录基础页面
- 数据库初始化脚本

### 已补充

- 首页图表看板
- Excel 兼容导出
- 按钮级权限
- 操作日志
- 软删除

## 启动方式

### 1. 数据库

执行：

- [backend/src/main/resources/schema.sql](F:/实习项目/backend/src/main/resources/schema.sql)

默认数据库名：

- `finance_system`

建议在启动后端前先配置环境变量：

```bash
DB_URL=jdbc:mysql://127.0.0.1:3306/finance_system?useUnicode=true&characterEncoding=utf8&connectionCollation=utf8mb4_general_ci&serverTimezone=Asia/Shanghai
DB_USERNAME=root
DB_PASSWORD=你的数据库密码
JWT_SECRET=你自己的JWT密钥
```

### 2. 启动后端

进入：

- `F:\实习项目\backend`

运行：

```bash
mvn -DskipTests package
java -jar target/finance-system-1.0.0.jar
```

默认端口：

- `8080`

### 3. 启动前端

进入：

- `F:\实习项目\frontend`

运行：

```bash
npm run dev
```

默认地址：

- `http://localhost:5173`

## 默认账号

- 超级管理员：`admin / 123456`
- 财务管理员：`finance / 123456`
- 普通用户：`user01 / 123456`
