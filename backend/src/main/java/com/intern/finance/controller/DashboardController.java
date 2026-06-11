package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.service.DashboardService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<DashboardVO> dashboard() {
        permissionService.requirePermission("dashboard:view");
        return ApiResponse.success(dashboardService.getDashboard());
    }
}
