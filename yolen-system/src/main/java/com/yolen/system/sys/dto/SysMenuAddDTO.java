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

    /** 父菜单 ID */
    @Schema(description = "父菜单ID，0=顶级菜单")
    private Long parentId;

    /** 菜单名称 */
    @NotBlank
    @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /** 路由路径 */
    @Schema(description = "路由路径")
    private String path;

    /** 组件路径 */
    @Schema(description = "组件路径")
    private String component;

    /** 图标 */
    @Schema(description = "图标")
    private String icon;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sort;

    /** 菜单类型 */
    @NotNull
    @Schema(description = "菜单类型")
    private MenuTypeEnum type;

    /** 权限标识 */
    @Schema(description = "权限标识")
    private String permission;
}
