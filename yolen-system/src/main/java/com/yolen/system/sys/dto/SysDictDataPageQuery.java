package com.yolen.system.sys.dto;

import com.yolen.common.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典数据分页查询参数
 *
 * @Author: YoLen
 * @Date: 2026/07/24
 */
@Getter
@Setter
@Schema(description = "字典数据分页查询参数")
public class SysDictDataPageQuery extends PageQuery {

    /** 字典类型编码（可选筛选条件） */
    @Schema(description = "字典类型编码", example = "sys_status")
    private String dictType;
}
