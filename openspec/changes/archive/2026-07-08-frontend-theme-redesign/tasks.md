## 1. Theme Foundation - CSS Variables

- [x] 1.1 Define color palette CSS variables in style.css (primary, success, warning, danger, info, backgrounds, text colors)
- [x] 1.2 Define 4-level elevation shadow system in style.css (L0-L4 mapped to Element Plus shadow variables)
- [x] 1.3 Define border-radius tokens in style.css (base:12px, small:8px, round:20px)
- [x] 1.4 Set font-family and base typography in style.css
- [x] 1.5 Replace gradient background with solid #F0FDFA, remove radial-gradient decorations
- [x] 1.6 Update .page-card class: remove backdrop-filter blur, remove rgba background, replace with white #FFFFFF + elevation L2 shadow

## 2. Navigation Panel - Layout Restructure

- [x] 2.1 Replace MainLayout.vue sidebar with floating navigation panel (fixed, left:16px, top:100px, width:200px, rounded:16px, elevation L2 shadow)
- [x] 2.2 Update brand section: replace blue-orange gradient mark with teal-amber (#0D9488 ¡ú #D97706) gradient
- [x] 2.3 Style el-menu as light floating navigation: transparent background, no right border, rounded items (12px), 8px margin-bottom
- [x] 2.4 Set menu item states: active #0D9488 bg/white text, hover #CCFBF1 bg/dark text, default dark text
- [x] 2.5 Add section divider between core features and system management menus
- [x] 2.6 Implement collapse/expand toggle: 200px ? 48px transition, show/hide text labels
- [x] 2.7 Adjust main-area left margin/padding to account for floating panel width offset

## 3. Component Theme - Element Plus Deep Customization

- [x] 3.1 Style el-table: border:none, border-radius:12px, row hover #CCFBF1, header bg #F0FDFA, cell border #E2E8F0
- [x] 3.2 Style el-dialog: border-radius:16px, elevation L4 shadow
- [x] 3.3 Style el-button--primary: teal #0D9488 bg, hover #0F766E, border-radius:12px, press-down scale(0.97) animation
- [x] 3.4 Style el-input: border-radius:8px, focus border #0D9488, focus ring rgba(13,148,136,0.2)
- [x] 3.5 Style el-tag: border-radius:8px, map types to theme colors
- [x] 3.6 Style el-pagination: active page teal #0D9488, hover #CCFBF1
- [x] 3.7 Style el-select/el-dropdown: match theme primary and border colors

## 4. Top Bar Adjustments

- [x] 4.1 Update .topbar component: remove backdrop-filter blur, apply elevation L3 shadow
- [x] 4.2 Keep el-button danger plain for logout button (no style change needed)

## 5. View Pages - Visual Verification

- [x] 5.1 Verify DashboardView renders correctly with new theme (cards, charts, layout)
- [x] 5.2 Verify RecordView renders correctly (table, filters, pagination)
- [x] 5.3 Verify CategoryView renders correctly
- [x] 5.4 Verify BankCardView and BankCardOperationLogView render correctly
- [x] 5.5 Verify UserView/RoleView/MenuView render correctly
- [x] 5.6 Verify OperationLogView renders correctly
- [x] 5.7 Verify LoginView renders correctly (standalone, no layout dependency)
- [x] 5.8 Verify all el-dialog instances in all pages have correct styling

## 6. Cleanup

- [x] 6.1 Remove any unused CSS classes referencing old theme (old gradient variables, glassmorphism utilities)
- [x] 6.2 Ensure CSS variable overrides are imported after element-plus/dist/index.css in main.ts
- [x] 6.3 Verify no hardcoded old colors remain (rg for #0f172a, #f97316, #0ea5e9 etc.)
- [x] 6.4 Final build check: npm run build succeeds with no errors

