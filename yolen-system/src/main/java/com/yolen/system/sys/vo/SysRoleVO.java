package com.yolen.system.sys.vo;

import com.yolen.system.sys.enums.RoleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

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

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
