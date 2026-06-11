package com.intern.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategorySaveRequest {

    @NotBlank
    private String categoryName;

    @NotBlank
    private String categoryType;

    private Integer sortNo = 1;

    @NotNull
    private Integer status;

    private String remark;
}
