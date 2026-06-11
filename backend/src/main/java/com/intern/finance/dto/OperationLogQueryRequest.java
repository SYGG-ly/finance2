package com.intern.finance.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class OperationLogQueryRequest {

    private long pageNum = 1;
    private long pageSize = 10;
    private String moduleName;
    private String operationType;
    private String operatorName;
    private Integer resultStatus;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
