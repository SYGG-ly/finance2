package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intern.finance.common.BusinessException;
import com.intern.finance.dto.RoleSaveRequest;
import com.intern.finance.entity.SysRole;
import com.intern.finance.entity.SysRoleMenu;
import com.intern.finance.entity.SysUser;
import com.intern.finance.mapper.SysRoleMapper;
import com.intern.finance.mapper.SysRoleMenuMapper;
import com.intern.finance.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserMapper userMapper;

    public List<SysRole> list() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
            .eq(SysRole::getDeleted, 0)
            .orderByAsc(SysRole::getId));
    }

    @Transactional
    public SysRole create(RoleSaveRequest request) {
        validateRoleCode(request.getRoleCode(), null);
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setRemark(request.getRemark());
        role.setStatus(request.getStatus());
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());
        role.setDeleted(0);
        roleMapper.insert(role);
        saveRoleMenus(role.getId(), request.getMenuIds());
        return role;
    }

    @Transactional
    public SysRole update(Long id, RoleSaveRequest request) {
        SysRole role = requireRole(id);
        validateRoleCode(request.getRoleCode(), id);
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setRemark(request.getRemark());
        role.setStatus(request.getStatus());
        role.setUpdatedAt(LocalDateTime.now());
        roleMapper.updateById(role);
        saveRoleMenus(id, request.getMenuIds());
        return role;
    }

    @Transactional
    public void delete(Long id) {
        SysRole role = requireRole(id);
        long userCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getRoleId, id)
            .eq(SysUser::getDeleted, 0));
        if (userCount > 0) {
            throw new BusinessException("当前角色已绑定用户，不能删除");
        }
        role.setDeleted(1);
        role.setUpdatedAt(LocalDateTime.now());
        roleMapper.updateById(role);
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
    }

    public List<Long> getRoleMenuIds(Long roleId) {
        requireRole(roleId);
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
            .eq(SysRoleMenu::getRoleId, roleId))
            .stream()
            .map(SysRoleMenu::getMenuId)
            .toList();
    }

    @Transactional
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        for (Long menuId : menuIds == null ? Collections.<Long>emptyList() : menuIds) {
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenuMapper.insert(roleMenu);
        }
    }

    private void validateRoleCode(String roleCode, Long excludeId) {
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
            .eq(SysRole::getRoleCode, roleCode)
            .eq(SysRole::getDeleted, 0));
        boolean exists = roles.stream().anyMatch(role -> !Objects.equals(role.getId(), excludeId));
        if (exists) {
            throw new BusinessException("角色编码已存在");
        }
    }

    private SysRole requireRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null || !Objects.equals(role.getDeleted(), 0)) {
            throw new BusinessException("角色不存在");
        }
        return role;
    }
}
