package com.intern.finance.dto;

import lombok.Data;

@Data
public class UserQueryRequest {

    private long pageNum = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long roleId;
}
