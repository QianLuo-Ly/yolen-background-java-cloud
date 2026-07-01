package com.yolen.common.core.util;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 分页工具类
 **/
public class PageUtils {

    private PageUtils() {}

    /**
     * 构建 MyBatis-Plus 分页对象
     *
     * @param current 当前页码（从1开始）
     * @param size    每页条数
     * @param <T>     数据类型
     * @return 分页对象
     */
    public static <T> Page<T> build(int current, int size) {
        return new Page<>(current, size);
    }

    /**
     * 返回空分页对象（第1页，每页10条）
     *
     * @param <T> 数据类型
     * @return 默认分页对象
     */
    public static <T> Page<T> empty() {
        return new Page<>(1, 10);
    }
}
