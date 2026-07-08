# 顶部导航栏规范
## Purpose

定义统一粘滞顶部导航栏的组件规范，包括导航栏定位与粘滞行为、品牌区、分组下拉菜单、用户下拉菜单、悬停动画和布局壳层，实现从浮动导航面板到顶部导航栏的视觉重构。

## ADDED Requirements

### Requirement: Top Navbar Component
The system SHALL replace the floating left navigation panel and separate top bar with a unified sticky top navigation bar.

- Position: `position: sticky; top: 0` — starts in normal document flow, sticks to viewport top on scroll
- Height: 64px
- Background: `rgba(255, 255, 255, 0.72)` with `backdrop-filter: blur(16px) saturate(1.8)` when stuck
- Default state (before stick): no shadow, lighter background
- Stuck state: `border-bottom: 1px solid rgba(13, 148, 136, 0.12)` and `box-shadow: 0 4px 20px rgba(13, 148, 136, 0.06)`
- Z-index: 100
- The navbar SHALL use a horizontal flex layout with three sections: brand (left), menus (center), user (right)

#### Scenario: Navbar renders in document flow
- **WHEN** the page loads and has not been scrolled
- **THEN** the navbar SHALL render at its natural position in the document flow with a lighter semi-transparent background and no shadow

#### Scenario: Navbar sticks to top on scroll
- **WHEN** the user scrolls past the navbar's initial position
- **THEN** the navbar SHALL stick to the top of the viewport with `backdrop-filter: blur(16px)`, teal-tinted bottom border, and elevated shadow

#### Scenario: Navbar has three-section layout
- **WHEN** the navbar renders
- **THEN** it SHALL display brand section on the left, grouped dropdown menus in the center, and user dropdown on the right

### Requirement: Brand Section
The navbar SHALL include a compact brand section on the left side.

- Brand mark: 32x32px rounded rectangle with `linear-gradient(135deg, #0D9488, #D97706)` background
- Brand mark SHALL display an Odometer icon (or similar) in white
- Brand text: "财务后台" in bold, no subtitle
- The brand section SHALL NOT include the previous subtitle "权限与账务管理"
- Brand mark SHALL have a subtle scale-up animation (1.05) on hover

#### Scenario: Brand renders with compact mark
- **WHEN** the brand section renders
- **THEN** it SHALL show a 32x32px teal-to-amber gradient mark with "财务后台" text, and no subtitle

#### Scenario: Brand mark animates on hover
- **WHEN** the user hovers over the brand mark
- **THEN** the mark SHALL scale up to 1.05x with smooth transition

### Requirement: Grouped Dropdown Menus
The navbar SHALL display two grouped dropdown menus: "核心功能" and "系统管理".

- Each dropdown trigger: button/label showing group name with a chevron-down icon
- Dropdown trigger hover: background `#CCFBF1`, text color `#0D9488`
- Dropdown panel: white background, `border-radius: 12px`, elevation L2 shadow
- Dropdown items: menu entries with icon + text label
- Dropdown item default: text color `#374151`, no background
- Dropdown item hover: background `#CCFBF1`, text color `#0D9488`, left 2px teal indicator border, translateX(4px) shift
- Dropdown item active (current route): background `#0D9488`, text white
- "核心功能" group contains: 仪表盘、分类管理、收支记录、银行卡、银行卡日志
- "系统管理" group contains: 用户管理、角色管理、菜单管理、日志管理

#### Scenario: Dropdown trigger shows group name with chevron
- **WHEN** a dropdown trigger renders
- **THEN** it SHALL show the group name (e.g., "核心功能") followed by a chevron-down icon, and have hover state with `#CCFBF1` background

#### Scenario: Dropdown opens with menu items
- **WHEN** the user clicks or hovers on a dropdown trigger
- **THEN** a dropdown panel SHALL appear showing all menu items for that group, each with icon and text

#### Scenario: Menu item animates on hover
- **WHEN** the user hovers over a dropdown item
- **THEN** the item SHALL show `#CCFBF1` background, `#0D9488` text color, a left 2px teal border indicator, and shift 4px to the right

#### Scenario: Active route is highlighted
- **WHEN** the current route matches a menu item's routePath
- **THEN** that item SHALL have `#0D9488` background with white text in the dropdown panel

### Requirement: User Dropdown Menu
The navbar SHALL include a user dropdown on the right side with account actions.

- Trigger: user avatar/icon + display name (realName or username)
- Dropdown trigger hover: teal border highlight
- Dropdown items: "个人设置" and "退出登录"
- "退出登录" item SHALL call `authStore.logout()` and redirect to `/login`
- "个人设置" item SHALL navigate to a profile/settings page (placeholder route)
- Dropdown panel style: matches grouped dropdown panel styling

#### Scenario: User dropdown shows username
- **WHEN** the user is logged in
- **THEN** the navbar SHALL show the user's realName (or username) with an avatar icon on the right side

#### Scenario: User dropdown opens with actions
- **WHEN** the user clicks the user trigger
- **THEN** a dropdown SHALL appear with "个人设置" and "退出登录" options, styled consistently with other dropdowns

#### Scenario: Logout action works
- **WHEN** the user clicks "退出登录"
- **THEN** authStore.logout() SHALL be called and the router SHALL redirect to `/login`

### Requirement: Hover Animations
The navbar SHALL include subtle animation effects on interactive elements.

- Dropdown menu items: left 2px teal border slides in smoothly, item shifts 4px right, background transitions to `#CCFBF1`, text transitions to `#0D9488`
- All transitions SHALL use `200ms ease-out` timing
- Brand mark: scale(1.05) on hover
- Dropdown trigger: background and color transition on hover
- Active menu item SHALL NOT have hover animation overrides (stays solid teal)

#### Scenario: Hover animations have consistent timing
- **WHEN** any interactive element is hovered
- **THEN** its visual transition SHALL complete in 200ms with ease-out timing

### Requirement: Layout Shell
The layout shell SHALL adapt to the top navbar, removing all left-margin compensation for the old floating panel.

- The main content area SHALL NOT have left margin/padding to avoid a floating panel
- Content area SHALL begin directly below the sticky navbar
- The old separate TopBar (welcome + logout) SHALL be removed
- Page content (`<router-view />`) SHALL fill the content area below the navbar
- The `min-width: 1280px` body constraint MAY be relaxed if needed

#### Scenario: Content area has no left margin
- **WHEN** the page renders with the top navbar
- **THEN** the main content area SHALL have margin-left: 0 (no floating panel offset), with content starting below the 64px navbar
