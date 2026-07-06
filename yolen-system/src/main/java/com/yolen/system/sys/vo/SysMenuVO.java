package com.yolen.system.sys.vo;

import com.yolen.system.sys.enums.MenuTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单视图对象
 **/
@Data
@Schema(description = "菜单信息")
public class SysMenuVO implements Serializable {

    @Schema(description = "菜单ID")
    private Long id;

    @Schema(description = "父菜单ID")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件路径")
    private String component;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "菜单类型")
    private MenuTypeEnum type;

    @Schema(description = "权限标识")
    private String permission;

    @Schema(description = "子菜�?)
    private List<SysMenuVO> children;
}
