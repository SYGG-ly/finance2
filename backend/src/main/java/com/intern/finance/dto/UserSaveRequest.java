package com.intern.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserSaveRequest {

    @NotBlank
    private String username;

    private String password;

    @NotBlank
    private String realName;

    private String mobile;

    @NotNull
    private Long roleId;

    @NotNull
    private Integer status;
}
