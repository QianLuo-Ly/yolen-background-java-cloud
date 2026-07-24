package com.yolen.common.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 分页查询抽象基类 — 所有分页查询 DTO 必须继承此类
 * <p>
 * 统一管理分页参数（当前页码、每页条数），避免在每个分页接口中重复定义 {@code current}/{@code size} 参数。
 * 子类可在此基础之上扩展业务特定的查询条件字段。
 * </p>
 *
 * @Author: YoLen
 * @Date: 2026/07/24
 */
@Getter
@Setter
public abstract class PageQuery implements Serializable {

    /** 当前页码，从 1 开始 */
    @Schema(description = "当前页码", example = "1")
    private int current = 1;

    /** 每页条数 */
    @Schema(description = "每页条数", example = "10")
    private int size = 10;
}
