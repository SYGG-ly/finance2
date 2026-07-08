## Context

当前系统使用左侧浮动导航面板（`position:fixed; left:16px; top:100px`）+ 独立顶栏的布局。本次改造将其合并为一个统一的 sticky 顶部导航栏，使界面更紧凑，导航操作更高效，同时通过磨砂玻璃效果提升视觉品质。

### 当前状态
- MainLayout.vue 包含：浮动导航面板（200px/48px）+ 顶栏（欢迎+退出按钮）+ 内容区 router-view
- 内容区使用 `margin-left: 236px` 避开浮动面板
- 页面设定了 `min-width: 1280px`
- 9 个菜单项通过 el-menu 在侧边垂直排列

### 约束
- 必须保持所有现有路由和行为不变
- 必须兼容 Vue 3 + Element Plus + Pinia 技术栈
- 必须保持与后端 API 的交互不变
- 品牌色 #0D9488（碧蓝）+ #D97706（暖琥珀）体系不变

## Goals / Non-Goals

**Goals:**
- 浮动面板 + 顶栏 → 统一顶部导航栏，高度 64px
- Sticky 粘滞定位 + 滚动后磨砂玻璃效果
- 导航项分组为"核心功能"和"系统管理"两个下拉菜单
- 用户信息合并到导航栏右侧下拉菜单（个人设置、退出登录）
- 中文界面 + hover 动画（左侧指示线滑入、右移 4px、背景色过渡）
- 品牌区精简，仅保留"财务后台"

**Non-Goals:**
- 不改变各视图页面（DashboardView 等）的内容和功能
- 不改造登录页面
- 不修改后端 API 或认证逻辑
- 不引入新的外部依赖
- 不实现"个人设置"页面的具体内容（仅占位路由）

## Decisions

### Decision 1: 使用 position: sticky 而非 JS 控制 fixed
**方案**: 使用 CSS `position: sticky; top: 0` 而非 IntersectionObserver + `position: fixed`
**理由**: 
- sticky 是浏览器原生能力，不需要 JS 监听滚动事件，性能更好
- sticky 天然的"初始在流中→粘滞"行为符合需求，无需手动计算 offset
- 可以配合 CSS `@supports (position: sticky)` 做优雅降级
- 使用 IntersectionObserver 检测 `isStuck` 状态来切换 frosted glass 样式

### Decision 2: IntersectionObserver 检测粘滞状态
**方案**: 使用 IntersectionObserver 观察 `top: -1px` 的 sentinel 元素来检测 sticky 是否生效
**理由**:
- CSS 无法直接检测 sticky 元素是否处于粘滞状态
- IntersectionObserver 比 scroll 事件监听更高效（异步、不阻塞主线程）
- 当 sentinel 与视口交叉时 → sticky 未生效；脱离交叉 → sticky 已激活
- 通过切换 `.stuck` class 控制 frosted glass 效果

### Decision 3: 使用 el-dropdown 实现分组下拉菜单
**方案**: 使用 Element Plus 的 el-dropdown 组件封装分组菜单
**理由**:
- el-dropdown 已经集成在项目中，无需额外依赖
- el-dropdown 原生支持点击/悬浮触发 + 弹出面板
- 可以通过 CSS 深度定制样式匹配主题
- 替代方案（手写 dropdown）会增加维护成本

### Decision 4: 使用 IntersectionObserver 检测粘滞状态
**方案**: 通过 IntersectionObserver 观察固定在 navbar 顶部的 sentinel 元素
**理由**:
- 仅靠 CSS 无法判断 sticky 元素是否处于粘滞状态
- 在 navbar 上方放置一个 1px sentinel，当其与视口顶部相交时，表示 navbar 未粘滞；反之表示已粘滞
- 粘滞状态切换通过添加/移除 `.is-stuck` CSS class 控制

### Decision 5: 移除 collapse/expand 功能
**方案**: 顶部导航栏不支持折叠，始终全宽显示
**理由**:
- 水平导航栏在紧凑布局下无需折叠
- 左侧面板的折叠功能是为了节省水平空间，顶部导航不存在此需求

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|---------|
| 导航项太多导致下拉菜单拥挤 | 分为"核心功能"和"系统管理"两组，各 4-5 项，合理分散 |
| 浏览器不支持 backdrop-filter | 添加 `@supports` 回退到半透明纯色背景 |
| Sticky 在低版本浏览器不支持 | 使用 `@supports (position: sticky)` 检测，回退为固定顶部导航 |
| 用户下拉菜单中"个人设置"暂无页面 | 先设置为占位路由，后续实现 |
| 切换到顶部导航后，原侧栏的一些视觉特征丢失 | 品牌色和排版体系保持不变，确保品牌连续性 |
