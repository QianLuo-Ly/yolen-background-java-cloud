package com.yolen.system.file.dto;

import com.yolen.common.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 文件分页查询参数
 *
 * @Author: YoLen
 * @Date: 2026/07/24
 */
@Getter
@Setter
@Schema(description = "文件分页查询参数")
public class SysFilePageQuery extends PageQuery {

    /** 搜索关键词（匹配原始文件名） */
    @Schema(description = "搜索关键词", example = "报告")
    private String keyword;
}
