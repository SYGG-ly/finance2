package com.intern.finance.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class BankCardStatisticsVO {

    private Long bankCardId;
    private String cardName;
    private String bankName;
    private String cardNoMasked;
    private BigDecimal initialBalance;
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private Long recordCount;
}
