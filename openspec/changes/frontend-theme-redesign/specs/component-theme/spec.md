## ADDED Requirements

### Requirement: Element Plus Menu Component
The el-menu SHALL be styled as a light-theme floating navigation with transparent background, no right border, rounded menu items, and teal active state.

- Menu background: transparent (inherits from parent card)
- Menu border-right: none
- el-menu-item border-radius: 12px
- el-menu-item margin-bottom: 8px
- Active item: background #0D9488 (--el-color-primary), text white
- Hover item: background #CCFBF1 (--el-color-primary-light-8), text #134E4A

#### Scenario: Menu renders as light floating navigation
- **WHEN** the menu component renders in the navigation panel
- **THEN** it SHALL have transparent background, no borders, rounded items, and teal active state

#### Scenario: Menu items have proper spacing
- **WHEN** menu items render
- **THEN** each item SHALL have 8px margin-bottom and 12px border-radius

### Requirement: Element Plus Table Component
The el-table SHALL be styled with rounded corners, no outer borders, and teal hover highlights on rows.

- border: none
- border-radius: 12px
- el-table__row hover: background #CCFBF1 (--el-color-primary-light-8)
- el-table__header background: #F0FDFA (--el-bg-color)
- el-table__cell border-bottom: 1px solid #E2E8F0

#### Scenario: Table renders with rounded corners and no borders
- **WHEN** a table renders
- **THEN** it SHALL have 12px border-radius, no outer borders, and teal-tinted row hover

### Requirement: Element Plus Dialog Component
The el-dialog SHALL be styled with larger rounded corners and higher elevation shadow.

- border-radius: 16px
- box-shadow: elevation L4 (0 24px 48px rgba(0,0,0,0.12))
- el-dialog__footer border-top: 1px solid #E2E8F0

#### Scenario: Dialog renders with elevated style
- **WHEN** a dialog opens
- **THEN** it SHALL have 16px border-radius and L4 elevation shadow

### Requirement: Element Plus Button Component
The el-button SHALL use teal as primary color with rounded corners and press-down animation.

- el-button--primary: background #0D9488, border #0D9488
- el-button--primary hover: background #0F766E
- border-radius: 12px
- Active/pressed: transform scale(0.97), transition 100ms

#### Scenario: Buttons reflect teal theme
- **WHEN** an el-button of type primary renders
- **THEN** it SHALL have teal background, 12px border-radius, and a subtle scale-down on press

### Requirement: Element Plus Input Component
The el-input SHALL use teal focus border and matching border-radius.

- border-radius: 8px (--el-border-radius-small)
- Focus border-color: #0D9488 (--el-color-primary)
- Focus box-shadow: 0 0 0 2px rgba(13,148,136,0.2)

#### Scenario: Input focuses with teal ring
- **WHEN** an input receives focus
- **THEN** it SHALL show a teal border and a subtle teal ring shadow

### Requirement: Element Plus Tag Component
The el-tag SHALL use larger border-radius and map tag types to theme colors.

- border-radius: 8px
- el-tag--success: #10B981 theme
- el-tag--warning: #F59E0B theme
- el-tag--danger: #EF4444 theme
- el-tag--info: #6366F1 theme
- el-tag--primary: #0D9488 theme

#### Scenario: Tags use theme color mapping
- **WHEN** a tag of any type renders
- **THEN** its colors SHALL match the theme color palette

### Requirement: Element Plus Pagination Component
The el-pagination SHALL highlight the current page with teal background.

- el-pager li.active: background #0D9488, text white, border-color #0D9488
- el-pager li hover: background #CCFBF1

#### Scenario: Pagination active page shows teal
- **WHEN** a pagination component renders with an active page
- **THEN** the active page button SHALL have teal background with white text
