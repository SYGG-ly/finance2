## ADDED Requirements

### Requirement: Floating Navigation Panel
The system SHALL replace the full-height gradient sidebar with a floating navigation panel that has rounded corners, elevation shadow, and does not attach to viewport edges.

- Position: fixed, left 16px from edge, top 100px from edge
- Width: 200px (expanded) / 48px (collapsed)
- Background: #FFFFFF (--el-bg-color-overlay)
- Border-radius: 16px
- Box-shadow: elevation L2 (0 4px 12px rgba(0,0,0,0.08))
- The panel SHALL NOT use a dark gradient background
- The panel SHALL NOT attach to the top, bottom, or left viewport edges

#### Scenario: Panel floats with spacing from edges
- **WHEN** the navigation panel renders
- **THEN** it SHALL be 16px from left edge, 100px from top edge, with 16px border-radius and L2 shadow

### Requirement: Brand Section
The navigation panel SHALL include a brand section at the top with a gradient mark and system title.

- Brand mark: 44x44px rounded rectangle with linear-gradient(135deg, #0D9488, #D97706) background
- Brand text: left side, showing "财务后台" (bold) and "权限与账务管理" (muted, 12px)
- Brand section padding: 12px 10px 24px

#### Scenario: Brand section renders with teal-amber gradient
- **WHEN** the navigation panel renders
- **THEN** the brand mark SHALL use a teal-to-amber gradient (not blue-to-orange)

### Requirement: Menu Items
The navigation panel SHALL display menu items as rounded clickable rows with hover and active states.

- Each item: border-radius 12px, margin-bottom 8px
- Active item: background #0D9488, text white
- Hover item: background #CCFBF1
- Default item: text color #374151 (--el-text-color-regular)
- Menu separation: a divider line between core features and system management items

#### Scenario: Menu items have teal states
- **WHEN** a menu item is active
- **THEN** it SHALL have teal background (#0D9488) with white text
- **WHEN** a menu item is hovered
- **THEN** it SHALL have light teal background (#CCFBF1)

#### Scenario: Menu has section divider
- **WHEN** menu items include both functional and management sections
- **THEN** there SHALL be a separator between the two groups

### Requirement: Collapse/Expand Toggle
The navigation panel SHALL support collapsing to icon-only mode and expanding back to full mode.

- Collapsed width: 48px (icons only, text hidden)
- Expanded width: 200px (icons + text)
- Toggle button at bottom of panel
- State stored in component local state (or Pinia store)
- Transition: 250ms ease-out

#### Scenario: Panel collapses to icon-only
- **WHEN** user clicks the collapse toggle
- **THEN** the panel SHALL animate to 48px width, hiding text labels and showing only icons

#### Scenario: Panel expands to full width
- **WHEN** user clicks the expand toggle
- **THEN** the panel SHALL animate to 200px width, showing both icons and text labels

### Requirement: Layout Shell
The layout shell SHALL use a grid or flex layout that accounts for the floating panel's occupied space.

- The main content area SHALL have appropriate left padding/margin to avoid overlap with the floating panel
- The layout SHALL maintain the current page-card styling (white background, elevation shadow)
- Top bar SHALL remain at the top of the content area but use elevation L3 shadow instead of glassmorphism
- Top bar SHALL NOT use backdrop-filter blur

#### Scenario: Layout shell places content correctly
- **WHEN** the layout renders with both navigation panel and content area
- **THEN** content SHALL NOT be obstructed by the fixed-position navigation panel
