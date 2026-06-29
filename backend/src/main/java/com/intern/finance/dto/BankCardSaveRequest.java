package com.intern.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BankCardSaveRequest {

    @NotBlank(message = "银行卡名称不能为空")
    private String cardName;

    @NotBlank(message = "开户银行不能为空")
    private String bankName;

    @NotBlank(message = "银行卡号不能为空")
    private String cardNo;

    @NotBlank(message = "持卡人不能为空")
    private String holderName;

    @NotBlank(message = "账户类型不能为空")
    private String accountType;

    private Long bindUserId;

    private BigDecimal initialBalance;

    @NotNull(message = "状态不能为空")
    private Integer status;

    private Integer isDefault;

    private String remark;
}
