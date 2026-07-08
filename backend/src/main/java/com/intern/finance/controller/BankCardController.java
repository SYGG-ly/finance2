package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardQueryRequest;
import com.intern.finance.dto.BankCardSaveRequest;
import com.intern.finance.dto.BankCardStatusRequest;
import com.intern.finance.dto.OperationLogQueryRequest;
import com.intern.finance.entity.SysOperationLog;
import com.intern.finance.service.BankCardService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.vo.BankCardVO;
import com.intern.finance.vo.FinanceRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance/bank-cards")
@RequiredArgsConstructor
public class BankCardController {

    private final BankCardService bankCardService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<PageResponse<BankCardVO>> page(BankCardQueryRequest request) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.page(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<BankCardVO> detail(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.detail(id));
    }

    @PostMapping
    public ApiResponse<BankCardVO> create(@Valid @RequestBody BankCardSaveRequest request) {
        permissionService.requirePermission("bank-card:create");
        return ApiResponse.success(bankCardService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<BankCardVO> update(@PathVariable Long id, @Valid @RequestBody BankCardSaveRequest request) {
        permissionService.requirePermission("bank-card:edit");
        return ApiResponse.success(bankCardService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long id, @Valid @RequestBody BankCardStatusRequest request) {
        permissionService.requirePermission("bank-card:toggle");
        bankCardService.toggleStatus(id, request);
        return ApiResponse.success("success", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:delete");
        bankCardService.delete(id);
        return ApiResponse.success("success", null);
    }

    @GetMapping("/{id}/records")
    public ApiResponse<PageResponse<FinanceRecordVO>> records(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        permissionService.requirePermission("bank-card:view-records");
        return ApiResponse.success(bankCardService.findRecords(id, pageNum, pageSize));
    }

    @GetMapping("/options")
    public ApiResponse<List<BankCardVO>> options() {
        permissionService.requirePermission("record:view");
        return ApiResponse.success(bankCardService.getEnabledOptions());
    }

    @GetMapping("/logs")
    public ApiResponse<PageResponse<SysOperationLog>> logs(OperationLogQueryRequest request) {
        permissionService.requirePermission("bank-card:view");
        if (request.getModuleName() == null || request.getModuleName().isBlank()) {
            request.setModuleName("银行卡管理");
        }
        return ApiResponse.success(operationLogService.page(request));
    }
}
