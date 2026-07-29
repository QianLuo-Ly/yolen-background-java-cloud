package com.yolen.framework.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yolen.common.response.PageResult;
import com.yolen.framework.exception.BusinessException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: Bean 属性拷贝工具，语义化命名：convert 表示单个转换，convertList/Set/Page 表示集合转换
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BeanConvertUtils {

    /**
     * 单个对象转换，通过反射创建目标对象实例，使用 Spring BeanUtils 拷贝同名属性
     * @param source      源对象
     * @param targetClass 目标类
     * @param <S>         源类型
     * @param <T>         目标类型
     * @return 目标对象，source 为 null 时返回 null
     */
    public static <S, T> T convert(S source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            log.error("Bean转换失败: {} → {}", source.getClass().getSimpleName(), targetClass.getSimpleName(), e);
            throw new BusinessException("Bean转换失败", e);
        }
    }

    /**
     * 列表对象转换
     * @param sourceList  源列表
     * @param targetClass 目标元素类
     * @param <S>         源类型
     * @param <T>         目标类型
     * @return 目标列表，空列表返回 emptyList
     */
    public static <S, T> List<T> convertList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return Collections.emptyList();
        }
        return sourceList.stream()
                .map(s -> convert(s, targetClass))
                .collect(Collectors.toList());
    }

    /**
     * 列表转换（自定义转换器），用于复杂映射场景
     * @param sourceList  源列表
     * @param targetClass 目标元素类（仅用于类型声明）
     * @param converter   自定义转换函数
     * @param <S>         源类型
     * @param <T>         目标类型
     * @return 目标列表
     */
    public static <S, T> List<T> convertList(List<S> sourceList, Class<T> targetClass, Function<S, T> converter) {
        if (sourceList == null || sourceList.isEmpty()) {
            return Collections.emptyList();
        }
        return sourceList.stream().map(converter).collect(Collectors.toList());
    }

    /**
     * 列表转集合（去重）
     * @param sourceList  源列表
     * @param targetClass 目标元素类
     * @param <S>         源类型
     * @param <T>         目标类型
     * @return 目标集合
     */
    public static <S, T> Set<T> convertSet(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return Collections.emptySet();
        }
        return sourceList.stream()
                .map(s -> convert(s, targetClass))
                .collect(Collectors.toSet());
    }

    /**
     * 将 MyBatis-Plus 分页对象包装为统一分页结果
     * @param page MyBatis-Plus 分页对象
     * @param <T>  数据类型
     * @return 统一分页结果
     */
    public static <T> PageResult<T> wrap(IPage<T> page) {
        if (page == null) {
            return PageResult.empty();
        }
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    /**
     * 分页数据转换（先转为 VO 再包装分页）
     * @param page        MyBatis-Plus 分页对象
     * @param targetClass 目标 VO 类
     * @param <S>         源 entity 类型
     * @param <T>         目标 VO 类型
     * @return 转换后的统一分页结果
     */
    public static <S, T> PageResult<T> convertPage(IPage<S> page, Class<T> targetClass) {
        if (page == null) {
            return PageResult.empty();
        }
        List<T> records = convertList(page.getRecords(), targetClass);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }
}
