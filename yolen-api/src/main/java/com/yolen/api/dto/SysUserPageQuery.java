package com.yolen.api.dto;

import com.yolen.common.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户分页查询参数
 *
 * @Author: YoLen
 * @Date: 2026/07/24
 */
@Getter
@Setter
@Schema(description = "用户分页查询参数")
public class SysUserPageQuery extends PageQuery {

    /** 用户名（模糊匹配） */
    @Schema(description = "用户名（模糊匹配）", example = "admin")
    private String username;

    /** 用户状态：0-正常 1-禁用 */
    @Schema(description = "用户状态：0-正常 1-禁用", example = "0")
    private Integer status;
}
