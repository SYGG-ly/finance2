package com.intern.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankCardLogVO {

    private Long id;
    private Long bankCardId;
    private String cardName;
    private String bankName;
    private String cardNoMasked;
    private String operationType;
    private BigDecimal amount;
    private Long recordId;
    private String description;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime operationTime;
}
