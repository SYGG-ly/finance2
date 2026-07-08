## Why

当前的侧边浮动导航面板 + 独立顶栏布局存在两个痛点：导航与顶栏分离导致界面不够紧凑，且浮动面板固定在页面上方，滚动时无法跟随视口。将其改造为统一顶部导航栏可以提升空间利用率、导航可达性和整体品质感。

## What Changes

- **BREAKING** 移除 `MainLayout.vue` 中的左侧浮动导航面板（`left:16px, top:100px`），改为顶部水平导航栏
- **BREAKING** 移除独立的 TopBar 区域（欢迎信息 + 退出按钮），合并到导航栏右侧的用户下拉菜单中
- 新增 sticky 粘滞定位，滚动后导航栏吸附在顶部
- 新增磨砂玻璃效果（`backdrop-filter: blur`），与碧蓝主题色搭配
- 新增分组下拉菜单：核心功能（仪表盘、分类管理、收支记录、银行卡、银行卡日志）和系统管理（用户管理、角色管理、菜单管理、日志管理）
- 新增用户下拉菜单（个人设置、退出登录）
- 品牌区精简：移除副标题"权限与账务管理"，只保留"财务后台"
- 导航栏高度定为 64px
- 菜单项 hover 动画：左侧 2px 指示线滑入 + 背景色切换 + 文字色过渡

## Capabilities

### New Capabilities
- `top-navbar`: 顶部导航栏组件规范，包含 sticky 粘滞定位、磨砂玻璃效果、分组下拉菜单、用户下拉菜单、品牌区、hover 动画

### Modified Capabilities
- `layout-navigation`: 布局规范从浮动侧边导航面板 + 独立顶栏改为统一的顶部导航栏布局壳层
- `component-theme`: 新增 el-dropdown 在导航栏中的下拉菜单分组样式、用户菜单样式

## Impact

- **frontend/src/layouts/MainLayout.vue** — 核心改造文件，移除浮动面板 + 顶栏，重写为顶部导航栏
- **frontend/src/style.css** — 可能新增 frosted-glass 工具类或 CSS 变量
- **frontend/src/router/index.ts** — 不影响路由配置
- **frontend/src/store/auth.ts** — 不影响认证逻辑
- 各视图组件（DashboardView 等）— 不受影响，保持原有内容
- 不再依赖 `min-width: 1280px` 来避开左侧面板
