package com.intern.finance.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String mobile;
    private Long roleId;
    private String roleName;
    private Integer status;
    private LocalDateTime createdAt;
}
