## MODIFIED Requirements

### Requirement: Floating Navigation Panel
**CHANGED TO**: Top Navbar

The system SHALL replace the floating navigation panel with a top navbar as defined in the `top-navbar` spec.

- Position: `position: sticky; top: 0` (was `position: fixed; left: 16px; top: 100px`)
- Width: 100% (was 200px expanded / 48px collapsed)
- Background: `rgba(255,255,255,0.72)` with backdrop-filter when stuck (was solid `#FFFFFF`)
- Border-radius: 0 (was 16px)
- Box-shadow: only when stuck (was always present)
- The panel SHALL attach to the top viewport edge when scrolled (was NOT attached to edges)
- Collapse/expand toggle is REMOVED

#### Scenario: Navbar replaces floating panel
- **WHEN** the page renders
- **THEN** the navigation SHALL render as a sticky top navbar, not a floating left panel

### Requirement: Brand Section
**CHANGED TO**: Compact brand section

- Brand mark: 32x32px (was 44x44px)
- Brand text: only "财务后台", no subtitle (was "财务后台" + "权限与账务管理")
- Brand section padding: 0 16px (was 12px 10px 24px)

#### Scenario: Brand section is compact
- **WHEN** the brand section renders in the navbar
- **THEN** it SHALL show a 32x32px gradient mark with only "财务后台" text

### Requirement: Menu Items
**CHANGED TO**: Grouped dropdown menus

Menu items SHALL render inside two grouped dropdowns ("核心功能" and "系统管理") instead of directly in a side panel.

- Each item: icon + text label in horizontal layout (was full-width rows)
- Active state: same colors but now inside dropdown panel
- Menu separation: two separate dropdown groups (was a divider line)
- The collapse/expand toggle and icon-only mode are REMOVED

#### Scenario: Menu items appear in dropdowns
- **WHEN** the navbar renders
- **THEN** menu items SHALL be accessible via "核心功能" and "系统管理" dropdowns

### Requirement: Collapse/Expand Toggle
**REMOVED**
**Reason**: The top navbar is always expanded. No collapse/expand toggle is needed.
**Migration**: Remove toggle component and `isCollapsed` state from layout.

### Requirement: Layout Shell
**CHANGED TO**: Top navbar layout shell

- The main content area SHALL NOT have left padding/margin to avoid the floating panel
- The separate TopBar component SHALL be removed, its content merged into the navbar user dropdown
- The layout SHALL use the navbar as its sole navigation element
- Content area margin-left: 0 (was 236px expanded / 84px collapsed)
- Content area transition: none needed (was 250ms ease-out)

#### Scenario: Layout shell uses top navbar only
- **WHEN** the layout renders
- **THEN** it SHALL have a top navbar (64px) and a content area with no left offset and no separate TopBar
