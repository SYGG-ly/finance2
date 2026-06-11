package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.OperationLogQueryRequest;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.mapper.SysOperationLogMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final SysOperationLogMapper operationLogMapper;

    public PageResponse<SysOperationLog> page(OperationLogQueryRequest request) {
        Page<SysOperationLog> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<SysOperationLog>()
            .orderByDesc(SysOperationLog::getOperationTime)
            .orderByDesc(SysOperationLog::getId);
        if (request.getModuleName() != null && !request.getModuleName().isBlank()) {
            wrapper.like(SysOperationLog::getModuleName, request.getModuleName());
        }
        if (request.getOperationType() != null && !request.getOperationType().isBlank()) {
            wrapper.like(SysOperationLog::getOperationType, request.getOperationType());
        }
        if (request.getOperatorName() != null && !request.getOperatorName().isBlank()) {
            wrapper.like(SysOperationLog::getOperatorName, request.getOperatorName());
        }
        if (request.getResultStatus() != null) {
            wrapper.eq(SysOperationLog::getResultStatus, request.getResultStatus());
        }
        if (request.getStartTime() != null) {
            wrapper.ge(SysOperationLog::getOperationTime, request.getStartTime());
        }
        if (request.getEndTime() != null) {
            wrapper.le(SysOperationLog::getOperationTime, request.getEndTime());
        }
        return PageResponse.of(operationLogMapper.selectPage(page, wrapper));
    }

    public void log(String moduleName, String operationType, String requestUri, String requestMethod, String requestParam, int resultStatus) {
        SysOperationLog log = new SysOperationLog();
        try {
            AuthUser currentUser = CurrentUserHolder.get();
            log.setOperatorId(currentUser.getUserId());
            log.setOperatorName(currentUser.getUsername());
        } catch (Exception ignored) {
            log.setOperatorId(0L);
            log.setOperatorName("anonymous");
        }
        log.setModuleName(moduleName);
        log.setOperationType(operationType);
        log.setRequestUri(requestUri);
        log.setRequestMethod(requestMethod);
        log.setRequestParam(requestParam);
        log.setResultStatus(resultStatus);
        log.setOperationTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
