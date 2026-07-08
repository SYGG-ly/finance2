## Why

当前前端页面采用蓝橙AI风格色调 + 毛玻璃卡片 + 深色满高侧栏，视觉效果偏"AI感"且缺乏个性。需要全面重构为主题化设计系统，采用 Dimensional Layering（维度分层）+ 碧蓝/暖琥珀亮色配色的风格，使系统界面更现代化、专业化且具有层次感。

## What Changes

- 全局主题色从蓝橙AI色系更换为碧蓝(#0D9488)主色 + 暖琥珀(#D97706)强调色
- 背景从蓝橙径向渐变替换为极浅碧(#F0FDFA)纯色基底
- 卡片样式从毛玻璃(glassmorphism)替换为4级海拔阴影体系(dimensional layering)
- 侧栏从满高深色渐变块替换为浮动悬浮导航面板（非传统侧栏样式）
- Element Plus 组件库通过CSS变量进行深度主题定制
- 全页面涉及的所有Element Plus组件样式统一更换

## Capabilities

### New Capabilities
- `theme-foundation`: 全局设计系统基础，包括配色体系、海拔阴影系统、字体排版、间距规范
- `component-theme`: Element Plus 组件深度主题定制，覆盖所有组件的颜色、圆角、阴影状态
- `layout-navigation`: 非传统浮动导航面板布局，含品牌标识、菜单项、折叠展开功能

### Modified Capabilities
- *(无现有specs被修改)*

## Impact

- `frontend/src/style.css`: 重写全局CSS变量与基础样式
- `frontend/src/layouts/MainLayout.vue`: 重构侧栏为浮动导航面板，调整布局结构
- `frontend/src/main.ts`: 更新Element Plus主题导入方式
- `frontend/src/App.vue`: 如有全局布局调整
- 所有视图页面(`frontend/src/views/**/*.vue`): 因全局样式变量的变化自动适配
- Element Plus 组件变量将在全局CSS变量层覆盖，无需在每个页面单独修改
- 前端无新增依赖，仅通过CSS变量覆盖实现主题化
