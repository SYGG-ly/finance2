package com.intern.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankCardVO {

    private Long id;
    private String cardName;
    private String bankName;
    private String cardNoMasked;
    private String cardNoLast4;
    private String holderName;
    private String accountType;
    private Long bindUserId;
    private String bindUsername;
    private String bindRealName;
    private BigDecimal initialBalance;
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private Long recordCount;
    private Integer isDefault;
    private Integer status;
    private String remark;
    private Long creatorId;
    private String creatorName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
