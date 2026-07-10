package com.yolen.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 日期时间工具类（基于 Java 8+ LocalDate/LocalDateTime）
 */
@Slf4j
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

    /**
     * 当前日期（对象）
     * @return 结果
     */
    public static LocalDate nowDate() {
        return LocalDate.now();
    }

    /**
     * 当前时间（对象）
     * @return 结果
     */
    public static LocalTime nowTime() {
        return LocalTime.now();
    }

    /**
     * 当前日期时间（对象）
     * @return 结果
     */
    public static LocalDateTime nowDateTime() {
        return LocalDateTime.now();
    }

    /**
     * 当前日期字符串：yyyy-MM-dd
     * @return 结果
     */
    public static String getCurrentDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_PATTERN));
    }

    /**
     * 当前时间字符串：HH:mm:ss
     * @return 结果
     */
    public static String getCurrentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern(TIME_PATTERN));
    }

    /**
     * 当前日期时间字符串：yyyy-MM-dd HH:mm:ss
     * @return 结果
     */
    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATETIME_PATTERN));
    }

    /**
     * 当前毫秒时间戳（替代 System.currentTimeMillis()）
     * @return 结果
     */
    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    /**
     * 当前 java.util.Date
     * @return 结果
     */
    public static Date nowUtilDate() {
        return new Date();
    }

    // ==================== 转换 ====================

    /**
     * 毫秒时间戳 → Date
     * @param epochMilli epochMilli
     * @return 结果
     */
    public static Date toDate(long epochMilli) {
        return new Date(epochMilli);
    }

    /**
     * LocalDateTime → Date
     * @param localDateTime localDateTime
     * @return 结果
     */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Date → LocalDateTime
     * @param date date
     * @return 结果
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * LocalDateTime → 毫秒时间戳
     * @param ldt ldt
     * @return 结果
     */
    public static long toEpochMilli(LocalDateTime ldt) {
        if (ldt == null) {
            return 0L;
        }
        return ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    // ==================== 格式化 ====================

    /**
     * LocalDate → 字符串
     * @param date date
     * @param pattern pattern
     * @return 结果
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * LocalDateTime → 字符串（formatDateTime 别名）
     * @param dateTime dateTime
     * @param pattern pattern
     * @return 结果
     */
    public static String format(LocalDateTime dateTime, String pattern) {
        return formatDateTime(dateTime, pattern);
    }

    /**
     * LocalDateTime → 字符串
     * @param dateTime dateTime
     * @param pattern pattern
     * @return 结果
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * LocalDateTime → 字符串（默认 yyyy-MM-dd HH:mm:ss）
     * @param dateTime dateTime
     * @return 结果
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DATETIME_PATTERN);
    }

    /**
     * Date → 字符串
     * @param date date
     * @param pattern pattern
     * @return 结果
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return formatDateTime(toLocalDateTime(date), pattern);
    }

    /**
     * Date → 字符串（默认格式）
     * @param date date
     * @return 结果
     */
    public static String formatDate(Date date) {
        return formatDate(date, DATETIME_PATTERN);
    }

    // ==================== 解析 ====================

    /**
     * 字符串 → LocalDate
     * @param dateStr dateStr
     * @param pattern pattern
     * @return 结果
     */
    public static LocalDate parseDate(String dateStr, String pattern) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 字符串 → LocalDate（默认格式）
     * @param dateStr dateStr
     * @return 结果
     */
    public static LocalDate parseDate(String dateStr) {
        return parseDate(dateStr, DATE_PATTERN);
    }

    /**
     * 字符串 → LocalDateTime
     * @param dateTimeStr dateTimeStr
     * @param pattern pattern
     * @return 结果
     */
    public static LocalDateTime parseDateTime(String dateTimeStr, String pattern) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 字符串 → LocalDateTime（默认格式）
     * @param dateTimeStr dateTimeStr
     * @return 结果
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return parseDateTime(dateTimeStr, DATETIME_PATTERN);
    }

    // ==================== 计算 ====================

    /**
     * 两个日期之间的天数差
     * @param startDate startDate
     * @param endDate endDate
     * @return 结果
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * 两个日期时间之间的小时差
     * @param startDateTime startDateTime
     * @param endDateTime endDateTime
     * @return 结果
     */
    public static long hoursBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return ChronoUnit.HOURS.between(startDateTime, endDateTime);
    }

    /**
     * 日期加减天数
     * @param date date
     * @param days days
     * @return 结果
     */
    public static LocalDate addDays(LocalDate date, long days) {
        return date.plusDays(days);
    }

    /**
     * 日期时间加减分钟
     * @param dateTime dateTime
     * @param minutes minutes
     * @return 结果
     */
    public static LocalDateTime addMinutes(LocalDateTime dateTime, long minutes) {
        return dateTime.plusMinutes(minutes);
    }

    /**
     * 日期时间加减小时
     * @param dateTime dateTime
     * @param hours hours
     * @return 结果
     */
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        return dateTime.plusHours(hours);
    }

    // ==================== 边界 ====================

    /**
     * 某个日期的开始时间 00:00:00
     * @param date date
     * @return 结果
     */
    public static LocalDateTime getStartOfDay(LocalDate date) {
        return date.atStartOfDay();
    }

    /**
     * 某个日期的结束时间 23:59:59.999
     * @param date date
     * @return 结果
     */
    public static LocalDateTime getEndOfDay(LocalDate date) {
        return date.atTime(LocalTime.MAX);
    }

    // ==================== 快捷查询 ====================

    /**
     * 是否为闰年
     * @param year year
     * @return 结果
     */
    public static boolean isLeapYear(int year) {
        return Year.isLeap(year);
    }

    /**
     * 当前年份
     * @return 结果
     */
    public static int getCurrentYear() {
        return LocalDate.now().getYear();
    }

    /**
     * 当前月份（1-12）
     * @return 结果
     */
    public static int getCurrentMonth() {
        return LocalDate.now().getMonthValue();
    }

    /**
     * 当前日（1-31）
     * @return 结果
     */
    public static int getCurrentDay() {
        return LocalDate.now().getDayOfMonth();
    }

    // ==================== 耗时（当前项目特有） ====================

    /**
     * 格式化启动耗时：毫秒 → "X分X秒"
     * @param uptimeMillis uptimeMillis
     * @return 结果
     */
    public static String formatUptime(long uptimeMillis) {
        Duration d = Duration.ofMillis(uptimeMillis);
        return String.format("%d分%d秒", d.toMinutes(), d.toSecondsPart());
    }

    /**
     * 计算耗时（毫秒），配合 currentTimeMillis() 使用
     * @param startMillis startMillis
     * @return 结果
     */
    public static long elapsedMillis(long startMillis) {
        return System.currentTimeMillis() - startMillis;
    }
}
