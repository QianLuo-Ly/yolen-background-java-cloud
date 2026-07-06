package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色菜单关联实体
 **/
@Data
@TableName("sys_role_menu")
public class SysRoleMenuEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    /** ID */
    private Long id;

    /** 角色ID */
    private Long roleId;

    /** 菜单ID */
    private Long menuId;
}
