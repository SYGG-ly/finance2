package com.intern.finance.dto;

import com.intern.finance.common.RegexConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserSaveRequest {

    @NotBlank
    private String username;

    private String password;

    @NotBlank
    private String realName;

    @Pattern(regexp = RegexConstants.MOBILE, message = "手机号格式不正确")
    private String mobile;

    @NotNull
    private Long roleId;

    @NotNull
    private Integer status;
}
