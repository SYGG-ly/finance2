package com.intern.finance.service;

import com.intern.finance.common.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BankCardLogServiceTest {

    @Test
    void maskCardNoOnlyKeepsLastFourDigits() {
        assertThat(BankCardLogService.maskCardNo("6222020202021234")).isEqualTo("**** **** **** 1234");
    }

    @Test
    void maskCardNoHandlesShortCardNo() {
        assertThat(BankCardLogService.maskCardNo("123")).isEqualTo("***");
    }

    @Test
    void validateAmountRequiresPositiveAmountForIncomeAndExpense() {
        assertThatThrownBy(() -> BankCardLogService.validateAmount("INCOME", BigDecimal.ZERO))
            .isInstanceOf(BusinessException.class)
            .hasMessage("收入/支出日志金额必须大于 0");

        assertThatThrownBy(() -> BankCardLogService.validateAmount("EXPENSE", null))
            .isInstanceOf(BusinessException.class)
            .hasMessage("收入/支出日志金额必须大于 0");
    }

    @Test
    void validateAmountAllowsNullForNonMoneyOperations() {
        BankCardLogService.validateAmount("CREATE", null);
        BankCardLogService.validateAmount("UPDATE", null);
        BankCardLogService.validateAmount("UNBIND", null);
        BankCardLogService.validateAmount("SET_DEFAULT", null);
    }

    @Test
    void applyBalanceDeltaAddsIncomeAndSubtractsExpense() {
        BigDecimal afterIncome = BankCardService.applyBalanceDelta(
            new BigDecimal("100.00"),
            "INCOME",
            new BigDecimal("50.25")
        );
        BigDecimal afterExpense = BankCardService.applyBalanceDelta(
            afterIncome,
            "EXPENSE",
            new BigDecimal("20.25")
        );

        assertThat(afterIncome).isEqualByComparingTo("150.25");
        assertThat(afterExpense).isEqualByComparingTo("130.00");
    }

    @Test
    void applyBalanceDeltaRejectsNegativeBalance() {
        assertThatThrownBy(() -> BankCardService.applyBalanceDelta(
            new BigDecimal("30.00"),
            "EXPENSE",
            new BigDecimal("30.01")
        ))
            .isInstanceOf(BusinessException.class)
            .hasMessage("银行卡余额不能为负数");
    }
}
