package com.intern.finance.dto;

import lombok.Data;

@Data
public class BankCardQueryRequest {

    private long pageNum = 1;
    private long pageSize = 10;
    private String bankName;
    private String cardName;
    private String cardType;
    private Integer status;
}
