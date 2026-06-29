package com.intern.finance.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class BankCardBalanceTrendVO {

    private String label;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal balance;
}
