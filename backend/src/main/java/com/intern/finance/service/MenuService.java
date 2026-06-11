package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intern.finance.common.BusinessException;
import com.intern.finance.dto.MenuSaveRequest;
import com.intern.finance.entity.SysMenu;
import com.intern.finance.entity.SysRoleMenu;
import com.intern.finance.mapper.SysMenuMapper;
import com.intern.finance.mapper.SysRoleMenuMapper;
import com.intern.finance.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    public List<MenuTreeVO> getMenuTree() {
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
            .eq(SysMenu::getDeleted, 0)
            .orderByAsc(SysMenu::getSortNo)
            .orderByAsc(SysMenu::getId));
        return buildTree(menus);
    }

    public List<MenuTreeVO> getMenusByRoleId(Long roleId) {
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
            .eq(SysRoleMenu::getRoleId, roleId));
        if (CollectionUtils.isEmpty(roleMenus)) {
            return new ArrayList<>();
        }
        List<Long> menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).toList();
        List<SysMenu> menus = menuMapper.selectBatchIds(menuIds).stream()
            .filter(menu -> Objects.equals(menu.getDeleted(), 0) && Objects.equals(menu.getStatus(), 1))
            .sorted(Comparator.comparing(SysMenu::getSortNo).thenComparing(SysMenu::getId))
            .toList();
        return buildTree(menus);
    }

    public SysMenu create(MenuSaveRequest request) {
        validateRoutePath(request.getRoutePath(), null);
        SysMenu menu = new SysMenu();
        fillMenu(menu, request);
        menu.setCreatedAt(LocalDateTime.now());
        menu.setUpdatedAt(LocalDateTime.now());
        menu.setDeleted(0);
        menuMapper.insert(menu);
        return menu;
    }

    public SysMenu update(Long id, MenuSaveRequest request) {
        validateRoutePath(request.getRoutePath(), id);
        SysMenu menu = requireMenu(id);
        fillMenu(menu, request);
        menu.setUpdatedAt(LocalDateTime.now());
        menuMapper.updateById(menu);
        return menu;
    }

    public void delete(Long id) {
        long childCount = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
            .eq(SysMenu::getParentId, id)
            .eq(SysMenu::getDeleted, 0));
        if (childCount > 0) {
            throw new BusinessException("当前菜单存在子节点，不能删除");
        }
        SysMenu menu = requireMenu(id);
        menu.setDeleted(1);
        menu.setUpdatedAt(LocalDateTime.now());
        menuMapper.updateById(menu);
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, id));
    }

    private SysMenu requireMenu(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null || !Objects.equals(menu.getDeleted(), 0)) {
            throw new BusinessException("菜单不存在");
        }
        return menu;
    }

    private void fillMenu(SysMenu menu, MenuSaveRequest request) {
        menu.setMenuName(request.getMenuName());
        menu.setMenuType(request.getMenuType());
        menu.setParentId(request.getParentId());
        menu.setRoutePath(request.getRoutePath());
        menu.setComponentPath(request.getComponentPath());
        menu.setIcon(request.getIcon());
        menu.setSortNo(request.getSortNo());
        menu.setPermissionCode(request.getPermissionCode());
        menu.setVisible(request.getVisible());
        menu.setStatus(request.getStatus());
    }

    private void validateRoutePath(String routePath, Long excludeId) {
        if (routePath == null || routePath.isBlank()) {
            return;
        }
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
            .eq(SysMenu::getRoutePath, routePath)
            .eq(SysMenu::getDeleted, 0));
        boolean exists = menus.stream().anyMatch(item -> !Objects.equals(item.getId(), excludeId));
        if (exists) {
            throw new BusinessException("路由地址已存在");
        }
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        Map<Long, MenuTreeVO> nodeMap = new HashMap<>();
        for (SysMenu menu : menus) {
            MenuTreeVO node = new MenuTreeVO();
            node.setId(menu.getId());
            node.setMenuName(menu.getMenuName());
            node.setMenuType(menu.getMenuType());
            node.setParentId(menu.getParentId());
            node.setRoutePath(menu.getRoutePath());
            node.setComponentPath(menu.getComponentPath());
            node.setIcon(menu.getIcon());
            node.setSortNo(menu.getSortNo());
            node.setPermissionCode(menu.getPermissionCode());
            node.setVisible(menu.getVisible());
            node.setStatus(menu.getStatus());
            nodeMap.put(node.getId(), node);
        }
        List<MenuTreeVO> roots = new ArrayList<>();
        for (MenuTreeVO node : nodeMap.values()) {
            if (node.getParentId() == null || node.getParentId() == 0) {
                roots.add(node);
            } else if (nodeMap.containsKey(node.getParentId())) {
                nodeMap.get(node.getParentId()).getChildren().add(node);
            }
        }
        roots.forEach(this::sortChildren);
        roots.sort(Comparator.comparing(MenuTreeVO::getSortNo).thenComparing(MenuTreeVO::getId));
        return roots;
    }

    private void sortChildren(MenuTreeVO node) {
        node.getChildren().sort(Comparator.comparing(MenuTreeVO::getSortNo).thenComparing(MenuTreeVO::getId));
        node.getChildren().forEach(this::sortChildren);
    }
}
