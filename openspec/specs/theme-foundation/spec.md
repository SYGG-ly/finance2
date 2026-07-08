# 主题基础规范
## Purpose

定义完整的碧蓝(#0D9488) + 暖琥珀(#D97706)配色体系、4级海拔阴影系统、字体排版、圆角令牌和页面背景规范，作为前端视觉层的基础标准。

## ADDED Requirements

### Requirement: Color System
The system SHALL define a complete color palette with CSS custom properties covering primary, secondary, success, warning, danger, info, background, surface, and text colors.

| Token | Value | Usage |
|-------|-------|-------|
| --el-color-primary | #0D9488 | Primary brand color |
| --el-color-primary-light-3 | #2DD4BF | Hover states, borders |
| --el-color-primary-light-5 | #5EEAD4 | Light backgrounds |
| --el-color-primary-light-7 | #99F6E4 | Extremely light backgrounds |
| --el-color-primary-light-8 | #CCFBF1 | Hover backgrounds |
| --el-color-primary-light-9 | #F0FDFA | Page background |
| --el-color-primary-dark-2 | #0F766E | Active/pressed states |
| --el-color-success | #10B981 | Success indicators |
| --el-color-warning | #F59E0B | Warning indicators |
| --el-color-danger | #EF4444 | Danger/error indicators |
| --el-color-info | #6366F1 | Info indicators |
| --el-bg-color | #F0FDFA | Page background |
| --el-bg-color-overlay | #FFFFFF | Card/dialog backgrounds |
| --el-text-color-primary | #134E4A | Main headings |
| --el-text-color-regular | #374151 | Body text |
| --el-text-color-secondary | #94A3B8 | Secondary/muted text |

#### Scenario: Color variables are defined globally
- **WHEN** the application loads
- **THEN** all color CSS custom properties SHALL be defined in :root via style.css

#### Scenario: Color variables override Element Plus defaults
- **WHEN** any Element Plus component renders
- **THEN** it SHALL use the overridden CSS variable values instead of Element Plus defaults

### Requirement: Elevation Shadow System
The system SHALL define a 4-level elevation shadow system for visual depth hierarchy.

| Level | Usage | Shadow Value |
|-------|-------|-------------|
| L0 | Background layer | none |
| L1 | Sub-surface (table rows) | 0 1px 2px rgba(0,0,0,0.04) |
| L2 | Navigation panel, regular cards | 0 4px 12px rgba(0,0,0,0.08) |
| L3 | Top bar, important cards | 0 12px 28px rgba(0,0,0,0.10) |
| L4 | Dialogs, drawers | 0 24px 48px rgba(0,0,0,0.12) |

#### Scenario: Shadow system maps to Element Plus variables
- **WHEN** Element Plus components use box-shadow variables
- **THEN** --el-box-shadow SHALL map to L2, --el-box-shadow-light to L3, --el-box-shadow-lighter to L4

#### Scenario: Shadow system is consistent across components
- **WHEN** any card, dialog, dropdown, or menu renders
- **THEN** it SHALL use one of the defined elevation levels

### Requirement: Typography
The system SHALL use font-family 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif with weight variations.

#### Scenario: Font family is set globally
- **WHEN** the application renders
- **THEN** the font-family SHALL be 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif

### Requirement: Border Radius
The system SHALL define border-radius tokens for consistent rounding across all components.

| Token | Value |
|-------|-------|
| --el-border-radius-base | 12px |
| --el-border-radius-small | 8px |
| --el-border-radius-round | 20px |
| --el-border-radius-circle | 50% |

#### Scenario: Border radius tokens are applied globally
- **WHEN** any Element Plus component with rounded corners renders
- **THEN** it SHALL use the defined border-radius tokens

### Requirement: Background
The page background SHALL be #F0FDFA (--el-bg-color) without radial gradients. The page card background SHALL be #FFFFFF with elevation L2 shadow and no backdrop filter blur.

#### Scenario: Background gradient removed
- **WHEN** the page renders
- **THEN** background SHALL be solid #F0FDFA without radial-gradient or linear-gradient

#### Scenario: Glassmorphism replaced with elevation
- **WHEN** a .page-card renders
- **THEN** it SHALL use white background #FFFFFF with elevation L2 shadow, and SHALL NOT use backdrop-filter blur
