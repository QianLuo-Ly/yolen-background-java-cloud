package com.yolen.system.sys.vo;

import com.yolen.system.sys.enums.RoleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色视图对象
 **/
@Data
@Schema(description = "角色信息")
public class SysRoleVO implements Serializable {

    /** 角色 ID */
    @Schema(description = "角色ID")
    private Long id;

    /** 角色名称 */
    @Schema(description = "角色名称")
    private String roleName;

    /** 角色编码 */
    @Schema(description = "角色编码")
    private String roleCode;

    /** 状态 */
    @Schema(description = "状态")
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
