package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.MenuTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 新增菜单请求
 **/
@Data
@Schema(description = "新增菜单")
public class SysMenuAddDTO implements Serializable {

    @Schema(description = "父菜单ID，0=顶级菜单")
    private Long parentId;

    @NotBlank
    @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件路径")
    private String component;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sort;

    @NotNull
    @Schema(description = "菜单类型")
    private MenuTypeEnum type;

    @Schema(description = "权限标识")
    private String permission;
}
