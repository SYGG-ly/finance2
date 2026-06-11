package com.intern.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MenuSaveRequest {

    @NotBlank
    private String menuName;

    @NotBlank
    private String menuType;

    @NotNull
    private Long parentId;

    private String routePath;
    private String componentPath;
    private String icon;

    @NotNull
    private Integer sortNo;

    private String permissionCode;

    @NotNull
    private Integer visible;

    @NotNull
    private Integer status;
}
