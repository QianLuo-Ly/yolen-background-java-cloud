package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yolen.framework.entity.BaseEntity;
import com.yolen.system.sys.enums.RoleStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色实体
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRoleEntity extends BaseEntity {

    /** 角色名称 */
    private String roleName;

    /** 角色编码 */
    private String roleCode;

    /** 状态 */
    private RoleStatusEnum status;

    /** 排序 */
    private Integer sort;

    /** 备注 */
    private String remark;

    /** 数据权限 0=全部 1=本部门及子部门 2=仅本部门 3=仅本人 */
    private Integer dataScope;
}
