package com.yolen.common.core.util;

import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: ID生成器工具类 — 雪花算法 / UUID / 业务号
 */
@Slf4j
public class IdGeneratorUtils {

    private IdGeneratorUtils() {}

    // ==================== 雪花算法 ====================

    private static final long EPOCH = 1700000000000L;
    private static final long WORKER_ID_BITS = 5L;
    private static final long DATA_CENTER_ID_BITS = 5L;
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_DATA_CENTER_ID = ~(-1L << DATA_CENTER_ID_BITS);
    private static final long SEQUENCE_BITS = 12L;
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATA_CENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATA_CENTER_ID_BITS;
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private static long workerId = 1L;
    private static long dataCenterId = 1L;
    private static long sequence = 0L;
    private static long lastTimestamp = -1L;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /** 生成雪花算法ID（分布式唯一） */
    public static synchronized long generateSnowflakeId() {
        long timestamp = DateUtils.currentTimeMillis();
        if (timestamp < lastTimestamp) {
            throw new RuntimeException("时钟回拨，拒绝生成ID");
        }
        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                timestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = timestamp;
        return ((timestamp - EPOCH) << TIMESTAMP_LEFT_SHIFT)
                | (dataCenterId << DATA_CENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    private static long waitNextMillis(long lastTimestamp) {
        long timestamp = DateUtils.currentTimeMillis();
        while (timestamp <= lastTimestamp) {
            timestamp = DateUtils.currentTimeMillis();
        }
        return timestamp;
    }

    public static void setWorkerId(long workerId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException("工作节点ID必须在0-" + MAX_WORKER_ID + "之间");
        }
        IdGeneratorUtils.workerId = workerId;
    }

    public static void setDataCenterId(long dataCenterId) {
        if (dataCenterId < 0 || dataCenterId > MAX_DATA_CENTER_ID) {
            throw new IllegalArgumentException("数据中心ID必须在0-" + MAX_DATA_CENTER_ID + "之间");
        }
        IdGeneratorUtils.dataCenterId = dataCenterId;
    }

    // ==================== UUID ====================

    /** UUID（无横杠），委托给 StringUtils */
    public static String generateUuid() {
        return StringUtils.uuid();
    }

    /** 短UUID（8位） */
    public static String generateShortUuid() {
        return StringUtils.uuid().substring(0, 8);
    }

    // ==================== 业务号 ====================

    /** 订单号：yyyyMMddHHmmss + 6位随机数 */
    public static String generateOrderNo() {
        String dateStr = DateUtils.format(DateUtils.nowDateTime(), "yyyyMMddHHmmss");
        int randomNum = SECURE_RANDOM.nextInt(900000) + 100000;
        return dateStr + randomNum;
    }

    /** 交易流水号：T + yyyyMMddHHmmssSSS + 8位随机数 */
    public static String generateTransactionNo() {
        String dateStr = DateUtils.format(DateUtils.nowDateTime(), "yyyyMMddHHmmssSSS");
        int randomNum = SECURE_RANDOM.nextInt(90000000) + 10000000;
        return "T" + dateStr + randomNum;
    }
}
