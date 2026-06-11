package com.intern.finance.service;

import com.intern.finance.common.BusinessException;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final MenuService menuService;

    public Set<String> getCurrentPermissions() {
        AuthUser currentUser = CurrentUserHolder.get();
        if ("SUPER_ADMIN".equals(currentUser.getRoleCode())) {
            return Set.of("*:*");
        }
        List<MenuTreeVO> menus = menuService.getMenusByRoleId(currentUser.getRoleId());
        Set<String> permissions = new HashSet<>();
        collectPermissions(menus, permissions);
        return permissions;
    }

    public void requirePermission(String permissionCode) {
        Set<String> permissions = getCurrentPermissions();
        if (permissions.contains("*:*") || permissions.contains(permissionCode)) {
            return;
        }
        throw new BusinessException("无权限执行当前操作");
    }

    private void collectPermissions(List<MenuTreeVO> menus, Set<String> permissions) {
        for (MenuTreeVO menu : menus) {
            if (menu.getPermissionCode() != null && !menu.getPermissionCode().isBlank()) {
                permissions.add(menu.getPermissionCode());
            }
            collectPermissions(menu.getChildren(), permissions);
        }
    }
}
