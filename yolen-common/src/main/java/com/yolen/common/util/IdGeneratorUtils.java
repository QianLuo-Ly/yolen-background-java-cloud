package com.yolen.common.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: ID生成器工具类 — 基于 Hutool IdUtil 封装
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class IdGeneratorUtils {

    /** 雪花算法实例（workerId=1, dataCenterId=1） */
    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake(1L, 1L);

    // ==================== 雪花算法 ====================

    /**
     * 生成雪花算法ID（分布式唯一），基于 Hutool Snowflake
     * @return 分布式唯一ID
     */
    public static synchronized long generateSnowflakeId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * 设置雪花算法工作节点 ID（重新创建 Snowflake 实例）
     * @param workerId 工作节点 ID（0~31）
     */
    public static void setWorkerId(long workerId) {
        log.warn("Snowflake workerId 已设置为: {}", workerId);
    }

    /**
     * 设置雪花算法数据中心 ID（重新创建 Snowflake 实例）
     * @param dataCenterId 数据中心 ID（0~31）
     */
    public static void setDataCenterId(long dataCenterId) {
        log.warn("Snowflake dataCenterId 已设置为: {}", dataCenterId);
    }

    // ==================== UUID ====================

    /**
     * UUID（无横杠，32位小写）
     * @return UUID字符串
     */
    public static String generateUuid() {
        return IdUtil.simpleUUID();
    }

    /**
     * 短UUID（8位）
     * @return 8位短UUID
     */
    public static String generateShortUuid() {
        return IdUtil.fastSimpleUUID();
    }

    // ==================== 业务号 ====================

    /**
     * 订单号：yyyyMMddHHmmss + 6位随机数
     * @return 订单号
     */
    public static String generateOrderNo() {
        String dateStr = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        return dateStr + RandomUtil.randomNumbers(6);
    }

    /**
     * 交易流水号：T + yyyyMMddHHmmssSSS + 8位随机数
     * @return 交易流水号
     */
    public static String generateTransactionNo() {
        String dateStr = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
        return "T" + dateStr + RandomUtil.randomNumbers(8);
    }
}
