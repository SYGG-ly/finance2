package com.intern.finance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BankCardStatusRequest {

    @NotNull(message = "状态不能为空")
    private Integer status;
}
