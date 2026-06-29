# Bank Card Balance User Stats Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Extend bank cards with user binding, initial/current balance, non-negative balance enforcement, per-card income/expense statistics, balance trend, and bank-card consumption ranking.

**Architecture:** Keep the current `finance_bank_card` aggregate and add explicit `bind_user_id`, `bind_username`, `bind_real_name`, `initial_balance`, and `balance` fields. Finance record creation/update/delete will apply or rollback balance deltas transactionally. Statistics are computed from `finance_record` plus current card balance and exposed through bank-card APIs for the frontend cards page.

**Tech Stack:** Spring Boot 3, MyBatis-Plus, MySQL 8, JUnit 5, Vue 3, TypeScript, Element Plus, ECharts.

---

### Task 1: Database Migration

**Files:**
- Modify: `F:\实习项目\backend\src\main\resources\schema.sql`
- Modify: `F:\实习项目\backend\src\main\resources\migration-bank-card.sql`
- Create: `F:\实习项目\backend\src\main\resources\migration-bank-card-balance.sql`

- [ ] Add `bind_user_id`, `bind_username`, `bind_real_name`, `initial_balance`, and `balance` to `finance_bank_card`.
- [ ] Backfill existing cards with `creator_id`, `creator_name`, and `0.00` balances.
- [ ] Keep migration idempotent and non-destructive.

### Task 2: Balance Rule Test

**Files:**
- Modify: `F:\实习项目\backend\src\test\java\com\intern\finance\service\BankCardLogServiceTest.java`

- [ ] Add tests for applying income, applying expense, and rejecting negative balance.
- [ ] Run the test and verify it fails before production code.

### Task 3: Backend Card Binding and Balance

**Files:**
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\entity\FinanceBankCard.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\dto\BankCardSaveRequest.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\vo\BankCardVO.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\service\BankCardService.java`

- [ ] Resolve `bindUserId` against `sys_user`; if missing, store no binding.
- [ ] Store `initialBalance` and `balance` on create.
- [ ] Preserve current balance on edit.
- [ ] Use bound user for normal-user data isolation.

### Task 4: Backend Record Balance Integration

**Files:**
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\service\RecordService.java`

- [ ] On create, apply income/expense delta to card balance.
- [ ] On update, rollback the old record delta, then apply the new delta.
- [ ] On delete, rollback the deleted record delta.
- [ ] Reject any operation that would make card balance negative.

### Task 5: Backend Statistics

**Files:**
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\vo\BankCardStatisticsVO.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\vo\BankCardBalanceTrendVO.java`
- Create: `F:\实习项目\backend\src\main\java\com\intern\finance\vo\BankCardExpenseRankVO.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\controller\BankCardController.java`
- Modify: `F:\实习项目\backend\src\main\java\com\intern\finance\service\BankCardService.java`

- [ ] Add per-card statistics endpoint.
- [ ] Add balance trend endpoint.
- [ ] Add expense ranking endpoint.

### Task 6: Frontend

**Files:**
- Modify: `F:\实习项目\frontend\src\types\index.ts`
- Modify: `F:\实习项目\frontend\src\api\system.ts`
- Modify: `F:\实习项目\frontend\src\views\bank-cards\BankCardView.vue`

- [ ] Add card binding user and balance fields to types.
- [ ] Add stats, trend, and ranking APIs.
- [ ] Show bound user, initial balance, current balance, total income, total expense, and transaction count in the card list.
- [ ] Add initial balance and optional bind user fields to card form.
- [ ] Add balance trend and consumption ranking sections.

### Task 7: Verification and Spec

**Files:**
- Modify: `F:\实习项目\实习项目-Spec版.md`

- [ ] Run backend tests.
- [ ] Run frontend build.
- [ ] Update Spec with completed balance/user-binding behavior.
- [ ] Report changed files and residual risks.
