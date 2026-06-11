package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.RecordBatchDeleteRequest;
import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.dto.RecordSaveRequest;
import com.intern.finance.service.PermissionService;
import com.intern.finance.service.RecordService;
import com.intern.finance.vo.FinanceRecordVO;
import com.intern.finance.vo.StatisticsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<PageResponse<FinanceRecordVO>> page(RecordQueryRequest request) {
        permissionService.requirePermission("record:view");
        return ApiResponse.success(recordService.page(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<FinanceRecordVO> detail(@PathVariable Long id) {
        permissionService.requirePermission("record:view");
        return ApiResponse.success(recordService.getById(id));
    }

    @PostMapping
    public ApiResponse<FinanceRecordVO> create(@Valid @RequestBody RecordSaveRequest request) {
        permissionService.requirePermission("record:create");
        return ApiResponse.success(recordService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<FinanceRecordVO> update(@PathVariable Long id, @Valid @RequestBody RecordSaveRequest request) {
        permissionService.requirePermission("record:edit");
        return ApiResponse.success(recordService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        permissionService.requirePermission("record:delete");
        recordService.delete(id);
        return ApiResponse.success("success", null);
    }

    @PostMapping("/batch-delete")
    public ApiResponse<Void> batchDelete(@Valid @RequestBody RecordBatchDeleteRequest request) {
        permissionService.requirePermission("record:delete");
        recordService.batchDelete(request.getIds());
        return ApiResponse.success("success", null);
    }

    @GetMapping("/statistics")
    public ApiResponse<StatisticsVO> statistics(RecordQueryRequest request) {
        permissionService.requirePermission("record:view");
        return ApiResponse.success(recordService.statistics(request));
    }
}
