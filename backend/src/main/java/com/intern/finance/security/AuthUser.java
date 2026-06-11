package com.intern.finance.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthUser {

    private Long userId;
    private String username;
    private Long roleId;
    private String roleCode;
    private String roleName;
}
