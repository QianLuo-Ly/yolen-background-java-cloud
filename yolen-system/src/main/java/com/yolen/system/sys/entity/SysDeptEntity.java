package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yolen.framework.entity.BaseEntity;
import com.yolen.system.sys.enums.DeptStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDeptEntity extends BaseEntity {

    /** 父部门ID（0=顶级） */
    private Long parentId;

    /** 部门名称 */
    private String name;

    /** 排序 */
    private Integer sort;

    /** 负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 状态 0=正常 1=禁用 */
    private DeptStatusEnum status;
}
