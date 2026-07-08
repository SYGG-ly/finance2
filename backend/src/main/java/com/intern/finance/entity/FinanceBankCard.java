package com.intern.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("finance_bank_card")
public class FinanceBankCard {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String bankName;
    private String cardName;
    private String cardNumber;
    private String cardType;
    private BigDecimal initialBalance;
    private Integer status;
    private String remark;
    private Long creatorId;
    private String creatorName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
