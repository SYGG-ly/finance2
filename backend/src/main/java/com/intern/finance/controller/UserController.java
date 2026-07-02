package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.UserQueryRequest;
import com.intern.finance.dto.UserSaveRequest;
import com.intern.finance.service.OperationLogService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.service.UserService;
import com.intern.finance.vo.UserOptionVO;
import com.intern.finance.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    @GetMapping("/options")
    public ApiResponse<List<UserOptionVO>> options() {
        return ApiResponse.success(userService.listOptions());
    }

    @GetMapping
    public ApiResponse<PageResponse<UserVO>> page(UserQueryRequest request) {
        permissionService.requirePermission("user:view");
        return ApiResponse.success(userService.page(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserVO> detail(@PathVariable Long id) {
        permissionService.requirePermission("user:view");
        return ApiResponse.success(userService.getById(id));
    }

    @PostMapping
    public ApiResponse<UserVO> create(@Valid @RequestBody UserSaveRequest request) {
        permissionService.requirePermission("user:create");
        UserVO user = userService.create(request);
        operationLogService.log("用户管理", "新增", "/api/users", "POST", String.valueOf(request), 1);
        return ApiResponse.success(user);
    }

    @PutMapping("/{id}")
    public ApiResponse<UserVO> update(@PathVariable Long id, @Valid @RequestBody UserSaveRequest request) {
        permissionService.requirePermission("user:edit");
        UserVO user = userService.update(id, request);
        operationLogService.log("用户管理", "编辑", "/api/users/" + id, "PUT", String.valueOf(request), 1);
        return ApiResponse.success(user);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        permissionService.requirePermission("user:edit");
        userService.updateStatus(id, body.get("status"));
        operationLogService.log("用户管理", "状态切换", "/api/users/" + id + "/status", "PUT", String.valueOf(body), 1);
        return ApiResponse.success("success", null);
    }

    @PutMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id) {
        permissionService.requirePermission("user:reset");
        userService.resetPassword(id);
        operationLogService.log("用户管理", "重置密码", "/api/users/" + id + "/reset-password", "PUT", String.valueOf(id), 1);
        return ApiResponse.success("密码已重置为 123456", null);
    }
}
