package com.intern.finance.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class BankCardExpenseRankVO {

    private Long bankCardId;
    private String cardName;
    private String bankName;
    private String cardNoMasked;
    private BigDecimal expenseAmount;
}
