## Context

项目为基于 Vue 3 + TypeScript + Element Plus 的后台权限管理与财务收支记账系统。当前前端主题采用蓝橙AI风格径向渐变背景、毛玻璃卡片、深色满高侧栏。需要全面重构为 Dimensional Layering（维度分层）碧蓝/暖琥珀亮色风格。

## Goals / Non-Goals

**Goals:**
- 建立完整的碧蓝(#0D9488) + 暖琥珀(#D97706)配色体系，覆盖所有前端界面
- 实现4级海拔阴影系统替代毛玻璃效果，增强空间层次感
- 将满高深色侧栏重构为浮动悬浮导航面板
- 通过CSS变量深度定制Element Plus组件主题（颜色、圆角、阴影、状态）
- 保持所有页面功能不变，仅重构视觉层
- 保持浅色主题，不引入深色模式

**Non-Goals:**
- 不修改页面功能逻辑、路由、权限控制
- 不修改后端API和数据模型
- 不新增/替换前端依赖库
- 不改变响应式布局（当前min-width: 1280px保持）

## Decisions

### 1. 主题实现方式：CSS变量覆盖（而非SCSS变量）
选择CSS变量方案：
- 无需修改Vite构建配置
- 无需安装sass依赖
- 热更新即时生效
- 与现有 import 'element-plus/dist/index.css' 完全兼容

### 2. 海拔阴影系统（4级）
| 级别 | 用途 | 阴影值 |
|------|------|--------|
| L0 | 背景层 | 无阴影 |
| L1 | 次级表面（表格行） | 0 1px 2px rgba(0,0,0,0.04) |
| L2 | 导航面板/普通卡片 | 0 4px 12px rgba(0,0,0,0.08) |
| L3 | 顶栏/重要卡片 | 0 12px 28px rgba(0,0,0,0.10) |
| L4 | 弹窗/抽屉 | 0 24px 48px rgba(0,0,0,0.12) |

### 3. 浮动导航面板布局
- 面板固定定位，距左侧16px、顶部100px，半高显示
- 白色背景 + 海拔L2阴影 + 圆角16px
- 选中菜单项：碧蓝背景 + 白色文字
- hover菜单项：浅碧背景
- 支持折叠：折叠为仅图标窄栏(48px)，展开为全宽导航(200px)
- 核心功能与系统管理用分隔线区分

### 4. Element Plus 组件定制范围
- el-menu: 亮色浮动风格，去除深色背景和边框
- el-table: 圆角12px、无边框、行hover浅碧底
- el-dialog: 圆角16px、海拔L4阴影
- el-button: 圆角12px、主色碧蓝、按下下沉动画
- el-input: 聚焦边框碧蓝、圆角8px
- el-tag: 圆角更大、颜色匹配主题
- el-card: 多级海拔阴影可选
- el-pagination: 当前页碧蓝高亮
- el-select/el-dropdown: 匹配主题色

### 5. 配色全量映射
| 变量名 | 色值 | 用途 |
|--------|------|------|
| --el-color-primary | #0D9488 | 主色 |
| --el-color-primary-light-3 | #2DD4BF | hover/边框 |
| --el-color-primary-light-5 | #5EEAD4 | 轻背景 |
| --el-color-primary-light-7 | #99F6E4 | 极轻背景 |
| --el-color-primary-light-8 | #CCFBF1 | hover底 |
| --el-color-primary-light-9 | #F0FDFA | 页面背景 |
| --el-color-primary-dark-2 | #0F766E | active/按下 |
| --el-color-success | #10B981 | 成功 |
| --el-color-warning | #F59E0B | 警告 |
| --el-color-danger | #EF4444 | 危险 |
| --el-color-info | #6366F1 | 信息 |
| --el-bg-color | #F0FDFA | 页面背景 |
| --el-bg-color-overlay | #FFFFFF | 卡片/弹窗背景 |
| --el-text-color-primary | #134E4A | 主标题 |
| --el-text-color-regular | #374151 | 正文 |
| --el-text-color-secondary | #94A3B8 | 次要文字 |
| --el-border-radius-base | 12px | 基础圆角 |
| --el-border-radius-small | 8px | 小圆角 |
| --el-box-shadow | 0 4px 12px rgba(0,0,0,0.08) | 默认阴影 |
| --el-box-shadow-light | 0 12px 28px rgba(0,0,0,0.10) | 抬升阴影 |
| --el-box-shadow-lighter | 0 24px 48px rgba(0,0,0,0.12) | 最高阴影 |

## Risks / Trade-offs

- CSS变量兼容性: Element Plus 2.14+ 全量支持CSS变量覆盖
- 变量覆盖顺序: 自定义样式需在 element-plus 之后导入，main.ts已有正确顺序
- 浮动导航在小屏: 项目固定min-width: 1280px，不涉及
- 页面样式冲突: 现有类名保持不动，仅颜色/阴影值随CSS变量自动更新

## Open Questions

- 导航面板默认展开，用户可手动折叠
- 品牌标识图标从蓝橙渐变换为碧蓝+暖琥珀渐变
- 退出按钮放在顶栏右上角
- 动画使用 200-300ms ease-out 过渡
