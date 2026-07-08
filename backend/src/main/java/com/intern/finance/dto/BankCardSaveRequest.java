package com.intern.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BankCardSaveRequest {

    @NotBlank(message = "银行名称不能为空")
    private String bankName;

    @NotBlank(message = "银行卡名称不能为空")
    private String cardName;

    @NotBlank(message = "脱敏卡号不能为空")
    private String cardNumber;

    @NotBlank(message = "卡类型不能为空")
    private String cardType;

    @NotNull(message = "初始余额不能为空")
    @DecimalMin(value = "0.00", message = "初始余额不能为负")
    private BigDecimal initialBalance;

    @NotNull(message = "状态不能为空")
    private Integer status;

    private String remark;
}
