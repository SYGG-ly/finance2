package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardLogQueryRequest;
import com.intern.finance.service.BankCardLogService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.vo.BankCardLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/bank-card-logs")
@RequiredArgsConstructor
public class BankCardLogController {

    private final BankCardLogService bankCardLogService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<PageResponse<BankCardLogVO>> page(BankCardLogQueryRequest request) {
        permissionService.requirePermission("bank-card-log:view");
        return ApiResponse.success(bankCardLogService.page(request));
    }
}
