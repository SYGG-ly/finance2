package com.intern.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String moduleName;
    private String operationType;
    private Long operatorId;
    private String operatorName;
    private String requestUri;
    private String requestMethod;
    private String requestParam;
    private Integer resultStatus;
    private LocalDateTime operationTime;
}
