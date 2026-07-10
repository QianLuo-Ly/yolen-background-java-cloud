package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yolen.framework.entity.BaseEntity;
import com.yolen.system.sys.enums.DictStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型实体
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDictEntity extends BaseEntity {

    /** 字典 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典名称 */
    private String dictName;

    /** 字典类型编码 */
    private String dictType;

    /** 状态 */
    private DictStatusEnum status;

    /** 备注 */
    private String remark;
}
