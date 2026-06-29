package com.intern.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FinanceRecordVO {

    private Long id;
    private String recordType;
    private Long categoryId;
    private String categoryName;
    private Long bankCardId;
    private String bankCardName;
    private String bankName;
    private String cardNoMasked;
    private BigDecimal amount;
    private LocalDateTime businessDate;
    private String remark;
    private Long creatorId;
    private String creatorName;
    private LocalDateTime createdAt;
}
