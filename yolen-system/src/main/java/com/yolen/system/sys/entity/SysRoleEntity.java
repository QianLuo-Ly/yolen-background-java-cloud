package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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

    /** 角色 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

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
}
