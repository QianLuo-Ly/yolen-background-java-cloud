package com.yolen.common.util;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 日期时间工具类（基于 Hutool DateUtil + Java 8+ 时间API，优先委托 Hutool 实现）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DateUtils {

    /** 日期格式：yyyy-MM-dd */
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    /** 文件路径日期格式：yyyy/MM/dd */
    public static final String FILE_DATE_PATTERN = "yyyy/MM/dd";
    /** 时间格式：HH:mm:ss */
    public static final String TIME_PATTERN = "HH:mm:ss";
    /** 日期时间格式：yyyy-MM-dd HH:mm:ss */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 完整日期时间格式（含毫秒）：yyyy-MM-dd HH:mm:ss.SSS */
    public static final String DATETIME_MS_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    // ==================== 获取当前时间 ====================

    /** 当前日期（对象） */
    public static LocalDate nowDate() {
        return LocalDate.now();
    }

    /** 当前时间（对象） */
    public static LocalTime nowTime() {
        return LocalTime.now();
    }

    /** 当前日期时间（对象），基于 Hutool DateUtil.date() */
    public static LocalDateTime nowDateTime() {
        return DateUtil.date().toLocalDateTime();
    }

    /** 当前日期字符串：yyyy-MM-dd，基于 Hutool DateUtil.today() */
    public static String getCurrentDate() {
        return DateUtil.today();
    }

    /** 当前时间字符串：HH:mm:ss，基于 Hutool DateUtil.format */
    public static String getCurrentTime() {
        return DateUtil.format(DateUtil.date(), TIME_PATTERN);
    }

    /** 当前日期时间字符串：yyyy-MM-dd HH:mm:ss，基于 Hutool DateUtil.formatLocalDateTime */
    public static String getCurrentDateTime() {
        return DateUtil.formatLocalDateTime(LocalDateTime.now());
    }

    /** 当前毫秒时间戳，基于 Hutool DateUtil.current() */
    public static long currentTimeMillis() {
        return DateUtil.current();
    }

    /** 当前 java.util.Date，基于 Hutool DateUtil.date() */
    public static Date nowUtilDate() {
        return DateUtil.date();
    }

    // ==================== 转换 ====================

    /** 毫秒时间戳 → Date，基于 Hutool DateUtil.date(long) */
    public static Date toDate(long epochMilli) {
        return DateUtil.date(epochMilli);
    }

    /** LocalDateTime → Date，基于 Hutool DateUtil.date(TemporalAccessor) */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return DateUtil.date(localDateTime);
    }

    /** Date → LocalDateTime，基于 Hutool DateUtil.toLocalDateTime */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtil.toLocalDateTime(date);
    }

    /** LocalDateTime → 毫秒时间戳，基于 Hutool DateUtil.date().getTime() */
    public static long toEpochMilli(LocalDateTime ldt) {
        if (ldt == null) {
            return 0L;
        }
        return DateUtil.date(ldt).getTime();
    }

    // ==================== 格式化 ====================

    /** LocalDate → 字符串，基于 Hutool DateUtil.format */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return null;
        }
        return DateUtil.format(DateUtil.date(date), pattern);
    }

    /** LocalDateTime → 字符串（formatDateTime 别名） */
    public static String format(LocalDateTime dateTime, String pattern) {
        return formatDateTime(dateTime, pattern);
    }

    /** LocalDateTime → 字符串，基于 Hutool DateUtil.format */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        return DateUtil.format(dateTime, pattern);
    }

    /** LocalDateTime → 字符串（默认 yyyy-MM-dd HH:mm:ss），基于 Hutool DateUtil.formatLocalDateTime */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return DateUtil.formatLocalDateTime(dateTime);
    }

    /** Date → 字符串，基于 Hutool DateUtil.format */
    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return DateUtil.format(date, pattern);
    }

    /** Date → 字符串（默认格式），基于 Hutool DateUtil.formatDateTime */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtil.formatDateTime(date);
    }

    // ==================== 解析 ====================

    /** 字符串 → LocalDate，基于 Hutool DateUtil.parse */
    public static LocalDate parseDate(String dateStr, String pattern) {
        if (isEmpty(dateStr)) {
            return null;
        }
        return DateUtil.parse(dateStr, pattern).toLocalDateTime().toLocalDate();
    }

    /** 字符串 → LocalDate（默认格式），基于 Hutool DateUtil.parseDate */
    public static LocalDate parseDate(String dateStr) {
        if (isEmpty(dateStr)) {
            return null;
        }
        return DateUtil.parseDate(dateStr).toLocalDateTime().toLocalDate();
    }

    /** 字符串 → LocalDateTime，基于 Hutool DateUtil.parse */
    public static LocalDateTime parseDateTime(String dateTimeStr, String pattern) {
        if (isEmpty(dateTimeStr)) {
            return null;
        }
        return DateUtil.parse(dateTimeStr, pattern).toLocalDateTime();
    }

    /** 字符串 → LocalDateTime（默认格式），基于 Hutool DateUtil.parseLocalDateTime */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (isEmpty(dateTimeStr)) {
            return null;
        }
        return DateUtil.parseLocalDateTime(dateTimeStr);
    }

    // ==================== 计算 ====================

    /** 两个日期之间的天数差（绝对值），基于 Hutool DateUtil.between */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        return DateUtil.between(DateUtil.date(startDate), DateUtil.date(endDate), DateUnit.DAY);
    }

    /** 两个日期时间之间的小时差（绝对值），基于 Hutool DateUtil.between */
    public static long hoursBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return DateUtil.between(DateUtil.date(startDateTime), DateUtil.date(endDateTime), DateUnit.HOUR);
    }

    /** 日期加减天数，基于 Hutool DateUtil.offsetDay */
    public static LocalDate addDays(LocalDate date, long days) {
        return DateUtil.offsetDay(DateUtil.date(date), (int) days).toLocalDateTime().toLocalDate();
    }

    /** 日期时间加减分钟，基于 Hutool DateUtil.offsetMinute */
    public static LocalDateTime addMinutes(LocalDateTime dateTime, long minutes) {
        return DateUtil.offsetMinute(DateUtil.date(dateTime), (int) minutes).toLocalDateTime();
    }

    /** 日期时间加减小时，基于 Hutool DateUtil.offsetHour */
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        return DateUtil.offsetHour(DateUtil.date(dateTime), (int) hours).toLocalDateTime();
    }

    // ==================== 边界 ====================

    /** 某个日期的开始时间 00:00:00，基于 Hutool DateUtil.beginOfDay */
    public static LocalDateTime getStartOfDay(LocalDate date) {
        return DateUtil.beginOfDay(DateUtil.date(date)).toLocalDateTime();
    }

    /** 某个日期的结束时间 23:59:59.999，基于 Hutool DateUtil.endOfDay */
    public static LocalDateTime getEndOfDay(LocalDate date) {
        return DateUtil.endOfDay(DateUtil.date(date)).toLocalDateTime();
    }

    // ==================== 快捷查询 ====================

    /** 是否为闰年，基于 Hutool DateUtil.isLeapYear */
    public static boolean isLeapYear(int year) {
        return DateUtil.isLeapYear(year);
    }

    /** 当前年份 */
    public static int getCurrentYear() {
        return LocalDate.now().getYear();
    }

    /** 当前月份（1-12） */
    public static int getCurrentMonth() {
        return LocalDate.now().getMonthValue();
    }

    /** 当前日（1-31） */
    public static int getCurrentDay() {
        return LocalDate.now().getDayOfMonth();
    }

    // ==================== 耗时 ====================

    /** 格式化启动耗时：毫秒 → "X分X秒" */
    public static String formatUptime(long uptimeMillis) {
        Duration d = Duration.ofMillis(uptimeMillis);
        return String.format("%d分%d秒", d.toMinutes(), d.toSecondsPart());
    }

    /** 计算耗时（毫秒），基于 Hutool DateUtil.current() */
    public static long elapsedMillis(long startMillis) {
        return DateUtil.current() - startMillis;
    }

    // ==================== 私有方法 ====================

    private static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }
}
