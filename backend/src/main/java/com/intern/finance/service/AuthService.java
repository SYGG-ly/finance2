package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intern.finance.common.BusinessException;
import com.intern.finance.dto.LoginRequest;
import com.intern.finance.entity.SysRole;
import com.intern.finance.entity.SysUser;
import com.intern.finance.mapper.SysRoleMapper;
import com.intern.finance.mapper.SysUserMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.security.JwtUtils;
import com.intern.finance.vo.LoginUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final MenuService menuService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public LoginUserVO login(LoginRequest request) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, request.getUsername())
            .eq(SysUser::getDeleted, 0));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        SysRole role = roleMapper.selectById(user.getRoleId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        AuthUser authUser = new AuthUser(user.getId(), user.getUsername(), role.getId(), role.getRoleCode(), role.getRoleName());
        return LoginUserVO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .realName(user.getRealName())
            .roleId(role.getId())
            .roleCode(role.getRoleCode())
            .roleName(role.getRoleName())
            .token(jwtUtils.createToken(authUser))
            .menus(menuService.getMenusByRoleId(role.getId()))
            .build();
    }

    public LoginUserVO currentUser() {
        AuthUser authUser = CurrentUserHolder.get();
        SysUser user = userMapper.selectById(authUser.getUserId());
        SysRole role = roleMapper.selectById(authUser.getRoleId());
        return LoginUserVO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .realName(user.getRealName())
            .roleId(role.getId())
            .roleCode(role.getRoleCode())
            .roleName(role.getRoleName())
            .token(null)
            .menus(menuService.getMenusByRoleId(role.getId()))
            .build();
    }
}
