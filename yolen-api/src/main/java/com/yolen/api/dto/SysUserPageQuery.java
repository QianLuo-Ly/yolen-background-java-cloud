package com.yolen.api.dto;

import com.yolen.common.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户分页查询参数
 *
 * @Author: YoLen
 * @Date: 2026/07/24
 */
@Schema(description = "用户分页查询参数")
public class SysUserPageQuery extends PageQuery {
}
