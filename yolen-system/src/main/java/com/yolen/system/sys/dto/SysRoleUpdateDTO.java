package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.RoleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 更新角色请求
 **/
@Data
@Schema(description = "更新角色")
public class SysRoleUpdateDTO implements Serializable {

    /** 角色 ID */
    @NotNull
    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /** 角色名称 */
    @Schema(description = "角色名称")
    private String roleName;

    /** 角色编码 */
    @Schema(description = "角色编码")
    private String roleCode;

    /** 状态 */
    @Schema(description = "状态 0=启用 1=禁用")
    private RoleStatusEnum status;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sort;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 数据权限 */
    @Schema(description = "数据权限 0=全部 1=本部门及子部门 2=仅本部门 3=仅本人")
    private Integer dataScope;
}
