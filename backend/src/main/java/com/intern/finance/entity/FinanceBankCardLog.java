package com.intern.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("finance_bank_card_log")
public class FinanceBankCardLog {

    @TableId(type = IdType.AUTO)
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
