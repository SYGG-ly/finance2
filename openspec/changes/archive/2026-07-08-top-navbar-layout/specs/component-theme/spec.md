## ADDED Requirements

### Requirement: Navbar Dropdown Menu Styles
The el-dropdown component SHALL be styled for use as the top navbar's grouped navigation menus.

- Navbar dropdown trigger: border-radius 8px, padding 8px 14px, height 36px
- Navbar dropdown trigger hover: background #CCFBF1, color #0D9488
- Navbar dropdown panel: min-width 180px, padding 6px, border-radius 12px, box-shadow 0 4px 12px rgba(0,0,0,0.08), border 1px solid #E2E8F0
- Navbar dropdown item: border-radius 8px, height 36px, line-height 36px, padding 0 12px, color #374151
- Navbar dropdown item hover: background #CCFBF1, color #0D9488, transform translateX(4px)
- Navbar dropdown item active: background #0D9488, color #FFFFFF
- Active item hover override SHALL NOT change the teal background
- Hover transition: all 200ms ease-out
- Left 2px teal border indicator on hover: using `border-left: 2px solid #0D9488` or equivalent pseudo-element

#### Scenario: Navbar dropdown trigger has proper styling
- **WHEN** a dropdown trigger renders in the navbar
- **THEN** it SHALL have border-radius 8px, padding 8px 14px, and hover state with #CCFBF1 background

#### Scenario: Navbar dropdown panel has rounded corners and shadow
- **WHEN** a dropdown panel opens in the navbar
- **THEN** it SHALL have border-radius 12px, min-width 180px, L2 elevation shadow, and 1px border

#### Scenario: Dropdown item animates on hover
- **WHEN** a dropdown item is hovered
- **THEN** it SHALL transition background to #CCFBF1, text to #0D9488, and shift 4px right, with left 2px teal border indicator, all in 200ms ease-out

### Requirement: User Dropdown Styles
The el-dropdown component SHALL be styled for the user menu in the navbar.

- User dropdown trigger: display flex, align-items center, gap 8px, border-radius 8px, padding 4px 12px
- User dropdown trigger hover: box-shadow inset 0 0 0 1px #0D9488
- User dropdown panel and items: same as navbar dropdown styling
- "退出登录" item SHALL have no additional special styling

#### Scenario: User trigger shows teal border on hover
- **WHEN** the user hovers over the user trigger
- **THEN** it SHALL show a teal inset border (1px #0D9488)
