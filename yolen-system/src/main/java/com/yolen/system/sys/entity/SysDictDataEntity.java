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
 * @Describe: 字典数据实体
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictDataEntity extends BaseEntity {

    /** 字典数据 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典类型编码 */
    private String dictType;

    /** 字典标签 */
    private String label;

    /** 字典值 */
    private String value;

    /** 排序 */
    private Integer sort;

    /** 状态 */
    private DictStatusEnum status;

    /** 备注 */
    private String remark;
}
