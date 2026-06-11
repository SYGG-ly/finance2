package com.intern.finance.dto;

import lombok.Data;

@Data
public class CategoryQueryRequest {

    private String categoryType;
    private Integer status;
}
