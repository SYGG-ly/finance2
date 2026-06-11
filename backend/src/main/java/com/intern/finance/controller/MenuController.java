package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.dto.MenuSaveRequest;
import com.intern.finance.entity.SysMenu;
import com.intern.finance.service.MenuService;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.vo.MenuTreeVO;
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
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    @GetMapping("/tree")
    public ApiResponse<List<MenuTreeVO>> tree() {
        permissionService.requirePermission("menu:view");
        return ApiResponse.success(menuService.getMenuTree());
    }

    @PostMapping
    public ApiResponse<SysMenu> create(@Valid @RequestBody MenuSaveRequest request) {
        permissionService.requirePermission("menu:edit");
        SysMenu menu = menuService.create(request);
        operationLogService.log("菜单管理", "新增", "/api/menus", "POST", String.valueOf(request), 1);
        return ApiResponse.success(menu);
    }

    @PutMapping("/{id}")
    public ApiResponse<SysMenu> update(@PathVariable Long id, @Valid @RequestBody MenuSaveRequest request) {
        permissionService.requirePermission("menu:edit");
        SysMenu menu = menuService.update(id, request);
        operationLogService.log("菜单管理", "编辑", "/api/menus/" + id, "PUT", String.valueOf(request), 1);
        return ApiResponse.success(menu);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        permissionService.requirePermission("menu:delete");
        menuService.delete(id);
        operationLogService.log("菜单管理", "删除", "/api/menus/" + id, "DELETE", String.valueOf(id), 1);
        return ApiResponse.success("success", null);
    }
}
