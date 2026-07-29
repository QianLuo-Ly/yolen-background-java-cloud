package com.yolen.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 11:00
 * @Describe: JSON处理工具类（基于Jackson）—— 对象↔字符串、List/Map/复杂类型互转
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // ==================== Object → JSON ====================

    /**
     * 对象序列化为 JSON 字符串
     * @param obj 任意对象
     * @return JSON 字符串，obj 为 null 时返回 null
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("对象转JSON失败", e);
            throw new RuntimeException("对象转JSON失败", e);
        }
    }

    /**
     * 对象序列化为格式化（带缩进）JSON 字符串，便于阅读
     * @param obj 任意对象
     * @return 格式化后的 JSON 字符串
     */
    public static String toPrettyJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("格式化JSON失败", e);
            throw new RuntimeException("格式化JSON失败", e);
        }
    }

    // ==================== JSON → Object ====================

    /**
     * JSON 字符串反序列化为指定类对象
     * @param json  JSON 字符串
     * @param clazz 目标类
     * @param <T>   目标类型
     * @return 反序列化对象，json 为空时返回 null
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败", e);
            throw new RuntimeException("JSON转对象失败", e);
        }
    }

    /**
     * JSON 数组字符串反序列化为 List
     * @param json        JSON 数组字符串
     * @param elementType 列表元素类型
     * @param <T>         元素类型
     * @return 反序列化列表
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> elementType) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json,
                    MAPPER.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (JsonProcessingException e) {
            log.error("JSON转List失败", e);
            throw new RuntimeException("JSON转List失败", e);
        }
    }

    /**
     * JSON 对象字符串反序列化为 Map
     * @param json JSON 对象字符串
     * @return Map 结构
     */
    public static Map<String, Object> fromJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.error("JSON转Map失败", e);
            throw new RuntimeException("JSON转Map失败", e);
        }
    }

    /**
     * JSON 字符串反序列化为复杂泛型类型（如 List&lt;User&gt;）
     * @param json    JSON 字符串
     * @param typeRef Jackson TypeReference 包装的泛型类型
     * @param <T>     目标类型
     * @return 反序列化对象
     */
    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            log.error("JSON转复杂类型失败", e);
            throw new RuntimeException("JSON转复杂类型失败", e);
        }
    }

    // ==================== 校验 ====================

    /**
     * 校验字符串是否为合法 JSON 格式
     * @param json 待校验字符串
     * @return true=合法 JSON
     */
    public static boolean isValid(String json) {
        if (json == null || json.isEmpty()) {
            return false;
        }
        try {
            MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }
}
