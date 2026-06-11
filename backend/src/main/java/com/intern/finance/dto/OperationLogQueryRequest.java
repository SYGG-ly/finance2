package com.intern.finance.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogQueryRequest {

    private long pageNum = 1;
    private long pageSize = 10;
    private String moduleName;
    private String operationType;
    private String operatorName;
    private Integer resultStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
