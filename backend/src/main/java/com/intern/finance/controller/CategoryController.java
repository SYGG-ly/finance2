package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.dto.CategoryQueryRequest;
import com.intern.finance.dto.CategorySaveRequest;
import com.intern.finance.entity.FinanceCategory;
import com.intern.finance.service.CategoryService;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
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

import java.util.List;

@RestController
@RequestMapping("/api/finance/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<FinanceCategory>> list(CategoryQueryRequest request) {
        permissionService.requirePermission("category:view");
        return ApiResponse.success(categoryService.list(request));
    }

    @GetMapping("/options")
    public ApiResponse<List<FinanceCategory>> options(CategoryQueryRequest request) {
        permissionService.requirePermission("record:view");
        return ApiResponse.success(categoryService.list(request));
    }

    @PostMapping
    public ApiResponse<FinanceCategory> create(@Valid @RequestBody CategorySaveRequest request) {
        permissionService.requirePermission("category:edit");
        FinanceCategory category = categoryService.create(request);
        operationLogService.log("分类管理", "新增", "/api/finance/categories", "POST", String.valueOf(request), 1);
        return ApiResponse.success(category);
    }

    @PutMapping("/{id}")
    public ApiResponse<FinanceCategory> update(@PathVariable Long id, @Valid @RequestBody CategorySaveRequest request) {
        permissionService.requirePermission("category:edit");
        FinanceCategory category = categoryService.update(id, request);
        operationLogService.log("分类管理", "编辑", "/api/finance/categories/" + id, "PUT", String.valueOf(request), 1);
        return ApiResponse.success(category);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        permissionService.requirePermission("category:delete");
        categoryService.delete(id);
        operationLogService.log("分类管理", "删除", "/api/finance/categories/" + id, "DELETE", String.valueOf(id), 1);
        return ApiResponse.success("success", null);
    }
}
