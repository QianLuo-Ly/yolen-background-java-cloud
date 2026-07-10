package com.yolen.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 分页结果封装（纯 POJO，无框架依赖）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    /** 总记录数 */
    private long total;

    /** 当前页码 */
    private long current;

    /** 每页大小 */
    private long size;

    /** 当前页数据 */
    private List<T> records;

    /**
     * 返回空分页结果（total=0, current=1, size=10）
     * @param <T> 数据类型
     * @return 空分页
     */
    public static <T> PageResult<T> empty() {
        return new PageResult<>(0L, 1L, 10L, Collections.emptyList());
    }

    /**
     * 构建分页结果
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
