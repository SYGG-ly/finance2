package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.OperationLogQueryRequest;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<PageResponse<SysOperationLog>> page(OperationLogQueryRequest request) {
        permissionService.requirePermission("log:view");
        return ApiResponse.success(operationLogService.page(request));
    }
}
