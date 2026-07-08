## 1. 样式变量与基础配置

- [x] 1.1 在 `style.css` 新增 frosted-glass 相关的 CSS 变量（backdrop-filter、stuck 状态阴影）
- [x] 1.2 在 `style.css` 添加 `@supports (backdrop-filter: blur())` 和 `@supports (position: sticky)` 回退方案
- [x] 1.3 在 `style.css` 新增 `.is-stuck` 工具类，包含 frosted glass 和 teal 底部边框

## 2. MainLayout 改造 — 顶部导航栏

- [x] 2.1 移除 `MainLayout.vue` 中的浮动导航面板（nav-panel 部分）和独立顶栏（topbar 部分）
- [x] 2.2 实现导航栏主体结构：`<nav class="top-navbar">`，三区布局（品牌 | 菜单 | 用户）
- [x] 2.3 实现 `position: sticky; top: 0` 粘滞定位，通过 IntersectionObserver 检测 stuck 状态
- [x] 2.4 实现品牌区：32x32px 渐变 mark + "财务后台" 文字，hover 缩放动画
- [x] 2.5 实现"核心功能"下拉菜单：包含 5 个菜单项，el-dropdown 封装
- [x] 2.6 实现"系统管理"下拉菜单：包含 4 个菜单项，el-dropdown 封装
- [x] 2.7 实现用户下拉菜单：头像/图标 + realName，含"个人设置"和"退出登录"
- [x] 2.8 实现内容区调整：移除 margin-left，去掉独立顶栏，router-view 直接位于导航栏下方

## 3. 导航交互与动画

- [x] 3.1 实现下拉菜单项 hover 动画：左侧 2px teal 边框滑入 + 右移 4px + 背景/文字色过渡
- [x] 3.2 实现导航栏粘滞状态切换：通过 IntersectionObserver + `.is-stuck` class 控制 frosted glass 切换
- [x] 3.3 实现 active 路由高亮：当下拉菜单项 routePath 匹配当前路由时显示 teal 背景
- [x] 3.4 检查所有菜单项的 resolveIcon 逻辑是否适配顶部导航栏的图标展示

## 4. 样式迁移与清理

- [x] 4.1 编写顶部导航栏所有 CSS 样式（navbar 布局、brand、dropdown trigger、dropdown panel、user area）
- [x] 4.2 移除 MainLayout 中旧的浮动面板样式（`.nav-panel`, `.brand`, `.menu-divider`, `.collapse-toggle` 等）
- [x] 4.3 移除旧的顶栏样式（`.topbar` 相关）
- [x] 4.4 更新内容区样式（`.main-area`, `.panel-collapsed` → 移除 margin-left 和 transition）
- [x] 4.5 清理 `style.css` 中不再需要的旧浮动面板相关样式
- [x] 4.6 检查并移除 `min-width: 1280px` 限制（如果不再需要）

## 5. 验证

- [x] 5.1 构建前端：`npm run build` 无报错
- [x] 5.2 手动验证导航栏在未滚动/滚动后的表现
- [x] 5.3 验证所有路由通过下拉菜单可正常导航（仪表盘、分类、记录、银行卡等）
- [x] 5.4 验证用户下拉菜单的"退出登录"功能正常
- [x] 5.5 验证 hover 动画效果正常（左侧指示线、右移、颜色过渡）
- [x] 5.6 验证 frosted glass 效果在滚动后正常显示（含 Safari 兼容）
- [x] 5.7 验证内容区布局正确，无左侧空白或重叠
