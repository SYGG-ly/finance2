package com.intern.finance.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LoginUserVO {

    private Long id;
    private String username;
    private String realName;
    private Long roleId;
    private String roleCode;
    private String roleName;
    private String token;
    private List<MenuTreeVO> menus;
}
