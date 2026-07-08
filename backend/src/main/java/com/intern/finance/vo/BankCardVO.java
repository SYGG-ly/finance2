package com.intern.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankCardVO {

    private Long id;
    private String bankName;
    private String cardName;
    private String cardNumber;
    private String cardType;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private Integer status;
    private String remark;
    private Long creatorId;
    private String creatorName;
    private LocalDateTime createdAt;
}
