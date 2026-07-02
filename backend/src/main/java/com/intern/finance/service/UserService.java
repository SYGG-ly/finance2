package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.UserQueryRequest;
import com.intern.finance.dto.UserSaveRequest;
import com.intern.finance.entity.SysRole;
import com.intern.finance.entity.SysUser;
import com.intern.finance.vo.UserOptionVO;
import java.util.List;
import java.util.stream.Collectors;
import com.intern.finance.mapper.SysRoleMapper;
import com.intern.finance.mapper.SysUserMapper;
import com.intern.finance.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResponse<UserVO> page(UserQueryRequest request) {
        Page<SysUser> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getDeleted, 0)
            .orderByDesc(SysUser::getId);
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            wrapper.and(w -> w.like(SysUser::getUsername, request.getKeyword())
                .or()
                .like(SysUser::getRealName, request.getKeyword()));
        }
        if (request.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, request.getStatus());
        }
        if (request.getRoleId() != null) {
            wrapper.eq(SysUser::getRoleId, request.getRoleId());
        }
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        Map<Long, String> roleNames = getRoleNames();
        List<UserVO> records = result.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setMobile(user.getMobile());
            vo.setRoleId(user.getRoleId());
            vo.setRoleName(roleNames.get(user.getRoleId()));
            vo.setStatus(user.getStatus());
            vo.setCreatedAt(user.getCreatedAt());
            return vo;
        }).toList();
        Page<UserVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(records);
        return PageResponse.of(voPage);
    }

    public UserVO getById(Long id) {
        SysUser user = requireUser(id);
        Map<Long, String> roleNames = getRoleNames();
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setMobile(user.getMobile());
        vo.setRoleId(user.getRoleId());
        vo.setRoleName(roleNames.get(user.getRoleId()));
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }

    public UserVO create(UserSaveRequest request) {
        validateUsername(request.getUsername(), null);
        requireRole(request.getRoleId());
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(
            request.getPassword() == null || request.getPassword().isBlank() ? "123456" : request.getPassword()
        ));
        user.setRealName(request.getRealName());
        user.setMobile(request.getMobile());
        user.setRoleId(request.getRoleId());
        user.setStatus(request.getStatus());
        user.setDeleted(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return getById(user.getId());
    }

    public UserVO update(Long id, UserSaveRequest request) {
        SysUser user = requireUser(id);
        validateUsername(request.getUsername(), id);
        requireRole(request.getRoleId());
        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setMobile(request.getMobile());
        user.setRoleId(request.getRoleId());
        user.setStatus(request.getStatus());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return getById(id);
    }

    public void updateStatus(Long id, Integer status) {
        SysUser user = requireUser(id);
        assertNotSuperAdmin(user);
        user.setStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void resetPassword(Long id) {
        SysUser user = requireUser(id);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private void validateUsername(String username, Long excludeId) {
        List<SysUser> users = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username)
            .eq(SysUser::getDeleted, 0));
        boolean exists = users.stream().anyMatch(item -> !Objects.equals(item.getId(), excludeId));
        if (exists) {
            throw new BusinessException("用户名已存在");
        }
    }

    private SysUser requireUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null || !Objects.equals(user.getDeleted(), 0)) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    private void requireRole(Long roleId) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null || !Objects.equals(role.getDeleted(), 0)) {
            throw new BusinessException("角色不存在");
        }
    }

    private void assertNotSuperAdmin(SysUser user) {
        if (Objects.equals(user.getId(), 1L)) {
            throw new BusinessException("超级管理员账号不可禁用");
        }
    }

    private Map<Long, String> getRoleNames() {
        Map<Long, String> roleNames = new HashMap<>();
        roleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0))
            .forEach(role -> roleNames.put(role.getId(), role.getRoleName()));
        return roleNames;
    }


    public List<UserOptionVO> listOptions() {
        return userMapper.selectList(
            new LambdaQueryWrapper<SysUser>()
                .select(SysUser::getId, SysUser::getUsername, SysUser::getRealName)
                .eq(SysUser::getDeleted, 0)
                .orderByAsc(SysUser::getId)
        ).stream().map(u -> new UserOptionVO(u.getId(), u.getUsername(), u.getRealName()))
         .collect(Collectors.toList());
    }

}