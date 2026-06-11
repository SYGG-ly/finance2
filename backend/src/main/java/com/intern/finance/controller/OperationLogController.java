package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.OperationLogQueryRequest;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.service.OperationLogAuditService;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;
    private final OperationLogAuditService operationLogAuditService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<PageResponse<SysOperationLog>> page(OperationLogQueryRequest request) {
        permissionService.requirePermission("log:view");
        return ApiResponse.success(operationLogService.page(request));
    }

    @GetMapping(value = "/audit-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public StreamingResponseBody auditStream() {
        permissionService.requirePermission("log:view");
        if (!"SUPER_ADMIN".equals(CurrentUserHolder.get().getRoleCode())) {
            throw new BusinessException("仅超级管理员可使用日志智能审计");
        }
        return operationLogAuditService::streamRecentAudit;
    }
}
