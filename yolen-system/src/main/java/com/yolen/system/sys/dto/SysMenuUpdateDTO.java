package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.MenuTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 更新菜单请求
 **/
@Data
@Schema(description = "更新菜单")
public class SysMenuUpdateDTO implements Serializable {

    /** 菜单 ID */
    @NotNull
    @Schema(description = "菜单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /** 父菜单 ID */
    @Schema(description = "父菜单ID")
    private Long parentId;

    /** 菜单名称 */
    @Schema(description = "菜单名称")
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
    @Schema(description = "菜单类型")
    private MenuTypeEnum type;

    /** 权限标识 */
    @Schema(description = "权限标识")
    private String permission;
}
