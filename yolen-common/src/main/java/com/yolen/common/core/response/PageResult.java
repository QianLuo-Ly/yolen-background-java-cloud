package com.yolen.common.core.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 分页结果封装
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页结果")
public class PageResult<T> implements Serializable {

    @Schema(description = "总数")
    private long total;

    @Schema(description = "当前页")
    private long current;

    @Schema(description = "每页大小")
    private long size;

    @Schema(description = "数据列表")
    private List<T> records;

    /**
     * 返回空分页结果（total=0, current=1, size=10）
     *
     * @param <T> 数据类型
     * @return 空分页
     */
    public static <T> PageResult<T> empty() {
        return new PageResult<>(0L, 1L, 10L, Collections.emptyList());
    }

    /**
     * 构建分页结果
     *
     * @param total   总记录数
     * @param current 当前页码
     * @param size    每页大小
     * @param records 当前页数据
     * @param <T>     数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(long total, long current, long size, List<T> records) {
        return new PageResult<>(total, current, size, records);
    }
}
