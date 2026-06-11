package com.intern.finance.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendPointVO {

    private String label;
    private BigDecimal income;
    private BigDecimal expense;
}
