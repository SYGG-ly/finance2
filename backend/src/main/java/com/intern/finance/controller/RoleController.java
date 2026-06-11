package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.dto.RoleSaveRequest;
import com.intern.finance.entity.SysRole;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.service.RoleService;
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
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<SysRole>> list() {
        permissionService.requirePermission("role:view");
        return ApiResponse.success(roleService.list());
    }

    @PostMapping
    public ApiResponse<SysRole> create(@Valid @RequestBody RoleSaveRequest request) {
        permissionService.requirePermission("role:create");
        SysRole role = roleService.create(request);
        operationLogService.log("角色管理", "新增", "/api/roles", "POST", String.valueOf(request), 1);
        return ApiResponse.success(role);
    }

    @PutMapping("/{id}")
    public ApiResponse<SysRole> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        permissionService.requirePermission("role:edit");
        SysRole role = roleService.update(id, request);
        operationLogService.log("角色管理", "编辑", "/api/roles/" + id, "PUT", String.valueOf(request), 1);
        return ApiResponse.success(role);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        permissionService.requirePermission("role:delete");
        roleService.delete(id);
        operationLogService.log("角色管理", "删除", "/api/roles/" + id, "DELETE", String.valueOf(id), 1);
        return ApiResponse.success("success", null);
    }

    @GetMapping("/{id}/menus")
    public ApiResponse<List<Long>> getRoleMenus(@PathVariable Long id) {
        permissionService.requirePermission("role:grant");
        return ApiResponse.success(roleService.getRoleMenuIds(id));
    }

    @PutMapping("/{id}/menus")
    public ApiResponse<Void> saveRoleMenus(@PathVariable Long id, @RequestBody RoleSaveRequest request) {
        permissionService.requirePermission("role:grant");
        roleService.saveRoleMenus(id, request.getMenuIds());
        operationLogService.log("角色管理", "分配权限", "/api/roles/" + id + "/menus", "PUT", String.valueOf(request.getMenuIds()), 1);
        return ApiResponse.success("success", null);
    }
}
