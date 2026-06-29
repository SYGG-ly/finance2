# AGENTS.md

## 项目范围

- 项目根目录：`F:\实习项目`
- 后端目录：`F:\实习项目\backend`
- 前端目录：`F:\实习项目\frontend`
- 文档可放在项目根目录或用户指定的 Obsidian 目录。
- 默认只修改本项目相关文件，不要改动无关目录。

## 协作规则

- 修改前先读取现有代码和目录结构，不凭记忆猜实现。
- 用户要求“只回答问题”时，不修改代码。
- 用户要求“只改文档”时，不修改代码。
- 项目产物必须放在 `F:\实习项目`。
- 不要随意删除未跟踪文件或用户改动。
- 不要执行 `git reset --hard`、强制推送等破坏性操作，除非用户明确要求。
- 每次完成代码修改后，说明改了什么文件、验证了什么命令、还有什么风险。Spec的内容完成了什么，我同意后修改对应Spec中Tasks的状态，并增加一段说明
- 不确定的事项必须向我确认
- 针对复杂、大规模的多文件操作让 AI 生成计划 → 我反复修改，并予以我确认 → 确认通过后才下达执行

## 技术栈

### 后端

- Spring Boot 3
- Spring Security
- JWT
- MyBatis-Plus
- MySQL 8.0
- Apache POI
- Maven

### 前端

- Vue 3
- TypeScript
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts

## 后端约定

- 后端入口：`com.intern.finance.FinanceSystemApplication`
- Controller 位于：`backend/src/main/java/com/intern/finance/controller`
- Service 位于：`backend/src/main/java/com/intern/finance/service`
- Mapper 位于：`backend/src/main/java/com/intern/finance/mapper`
- Entity 位于：`backend/src/main/java/com/intern/finance/entity`
- DTO 位于：`backend/src/main/java/com/intern/finance/dto`
- VO 位于：`backend/src/main/java/com/intern/finance/vo`
- 当前 Mapper 主要继承 MyBatis-Plus `BaseMapper`，没有 XML Mapper。
- SQL 主要由 MyBatis-Plus 自动生成，审查 SQL 时看后端控制台输出。

## 前端约定

- API 封装在：`frontend/src/api`
- Axios 请求封装在：`frontend/src/utils/request.ts`
- token 和用户信息存储封装在：`frontend/src/utils/storage.ts`
- Pinia 登录状态在：`frontend/src/store/auth.ts`
- 路由配置在：`frontend/src/router/index.ts`
- 主布局在：`frontend/src/layouts/MainLayout.vue`
- 页面放在：`frontend/src/views`

## 常用命令

### 后端验证

```bash
cd /d F:\实习项目\backend
mvn test
```

### 前端验证

```bash
cd /d F:\实习项目\frontend
npm run build
```

如果 PowerShell 拦截 `npm.ps1`，使用：

```bash
npm.cmd run build
```

### Git 状态

```bash
cd /d F:\实习项目
git status --short --branch
```

## 敏感信息规则

- 不要把真实数据库密码提交到 GitHub。
- 不要把 DeepSeek API Key 提交到 GitHub。
- `application.yml` 中优先使用环境变量：

```yaml
spring:
  datasource:
    password: ${DB_PASSWORD:}

app:
  deepseek:
    api-key: ${DEEPSEEK_API_KEY:}
```

- 本地运行时可以通过环境变量配置：

```text
DB_PASSWORD=本地数据库密码
DEEPSEEK_API_KEY=本地 DeepSeek Key
```

## 当前默认账号

- 超级管理员：`admin / 123456`
- 财务管理员：`finance / 123456`
- 普通用户：`user01 / 123456`

## 核心业务说明

- 权限模型是 RBAC。
- 用户绑定角色。
- 角色绑定菜单和按钮权限。
- 前端根据登录返回的菜单渲染侧边栏。
- 后端通过 `PermissionService.requirePermission()` 做接口权限校验。
- 普通用户只能操作自己创建的收支记录。
- 超级管理员和财务管理员拥有更大的财务数据访问范围。
- 收支记录按 `business_date` 作为业务日期。
- 工作台近 7 日柱状图统计的是最近 7 天 `business_date` 范围内的数据。

## 文档规则

- 项目 Spec 文档当前位于：`F:\实习项目\实习项目-Spec版.md`
- 写文档时要对照当前代码，不要把未实现功能写成已实现。
- 文档使用 UTF-8 中文。
- 如果 PowerShell 显示乱码，优先判断是否是终端编码问题，不要立刻认定文件内容损坏。

## Git 规则

- 提交前先检查：

```bash
git status --short --branch
```

- 提交前确认没有明文密码和 API Key。
- 推送仓库：

```bash
git push origin main
```

- 如果推送 GitHub 失败，优先判断是否是网络连接问题。
