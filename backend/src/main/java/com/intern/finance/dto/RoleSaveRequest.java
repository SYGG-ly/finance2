package com.intern.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RoleSaveRequest {

    @NotBlank
    private String roleName;

    @NotBlank
    private String roleCode;

    private String remark;

    @NotNull
    private Integer status;

    private List<Long> menuIds;
}
