package com.intern.finance.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MenuTreeVO {

    private Long id;
    private String menuName;
    private String menuType;
    private Long parentId;
    private String routePath;
    private String componentPath;
    private String icon;
    private Integer sortNo;
    private String permissionCode;
    private Integer visible;
    private Integer status;
    private List<MenuTreeVO> children = new ArrayList<>();
}
