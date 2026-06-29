# Bank Card Module Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement Task 13: bank card management, bank card operation logs, and income/expense logs linked to finance records.

**Architecture:** Add two backend aggregates: `finance_bank_card` for card state and `finance_bank_card_log` for immutable audit records. Finance records can optionally bind a card through `bank_card_id`; creating or updating records writes `INCOME` or `EXPENSE` card logs when a card is involved. Frontend adds two menu pages under a new bank card section.

**Tech Stack:** Spring Boot 3, MyBatis-Plus, MySQL 8, Vue 3, TypeScript, Element Plus, Pinia, Vue Router.

---

### Task 1: Database and Permissions

**Files:**
- Modify: `F:\实习项目\backend\src\main\resources\schema.sql`

- [ ] Add `finance_bank_card` table with card metadata, masked card number, default flag, owner, timestamps, and logical delete.
- [ ] Add `finance_bank_card_log` table with immutable operation logs.
- [ ] Add `bank_card_id` to `finance_record`.
- [ ] Add menu records for `银行卡管理`, `银行卡列表`, `银行卡操作日志`, and related button permissions.
- [ ] Grant card permissions to `SUPER_ADMIN`, `FINANCE_ADMIN`, and limited user permissions to `NORMAL_USER`.

### Task 2: Backend Domain

**Files:**
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\entity\FinanceBankCard.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\entity\FinanceBankCardLog.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\mapper\FinanceBankCardMapper.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\mapper\FinanceBankCardLogMapper.java`
- Create DTO and VO files for card save, query, log query, and response objects.
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\service\BankCardService.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\service\BankCardLogService.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\controller\BankCardController.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\controller\BankCardLogController.java`

- [ ] Implement card masking with only the last 4 digits visible.
- [ ] Validate create and update requests.
- [ ] Write `CREATE`, `UPDATE`, `UNBIND`, `SET_DEFAULT` logs.
- [ ] Enforce log immutability by only exposing query endpoints.
- [ ] Enforce card data permissions: admins can see all; normal users see their own.

### Task 3: Record Integration

**Files:**
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\entity\FinanceRecord.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\dto\RecordSaveRequest.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\dto\RecordQueryRequest.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\vo\FinanceRecordVO.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\service\RecordService.java`

- [ ] Add optional `bankCardId` to records.
- [ ] Validate selected card exists, is enabled, and is accessible.
- [ ] Write `INCOME` log when record type is `INCOME` and card is selected.
- [ ] Write `EXPENSE` log when record type is `EXPENSE` and card is selected.
- [ ] Enforce amount is greater than 0 for income and expense card logs.
- [ ] Return masked card info in record list and detail.

### Task 4: Frontend

**Files:**
- Modify: `F:\实习项目\frontend\src\types\index.ts`
- Modify: `F:\实习项目\frontend\src\api\system.ts`
- Modify: `F:\实习项目\frontend\src\router\index.ts`
- Modify: `F:\实习项目\frontend\src\layouts\MainLayout.vue`
- Modify: `F:\实习项目\frontend\src\views\records\RecordView.vue`
- Create: `F:\实习项目\frontend\src\views\bank-cards\BankCardView.vue`
- Create: `F:\实习项目\frontend\src\views\bank-cards\BankCardLogView.vue`

- [ ] Add card and card log TypeScript types.
- [ ] Add API functions for card CRUD, unbind, default, options, and log page.
- [ ] Add routes for card list and card log pages.
- [ ] Make sidebar render nested child menus.
- [ ] Add card selector to record form and card filter to record list.
- [ ] Build card management page.
- [ ] Build immutable card log page.

### Task 5: Spec and Verification

**Files:**
- Modify: `F:\实习项目\实习项目-Spec版.md`

- [ ] Update Task 13 status only after verification.
- [ ] Run backend tests.
- [ ] Run frontend build.
- [ ] Report changed files, verification evidence, and remaining risks.
