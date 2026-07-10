package com.yolen.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 字符串工具类（补充 commons-lang3 未覆盖的常用操作）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtils {

    // ==========================================
    // 常量定义
    // ==========================================

    /** 空字符串常量 */
    public static final String EMPTY = "";

    /** 下划线字符 */
    public static final char UNDERLINE = '_';

    /** 中划线字符 */
    public static final char DASH = '-';

    /** 点号字符 */
    public static final char DOT = '.';

    /** 冒号字符 */
    public static final char COLON = ':';

    /** 逗号字符 */
    public static final char COMMA = ',';

    /**
     * 中文正则表达式（匹配中文字符）
     */
    private static final Pattern CHINESE_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]");

    /**
     * 纯数字正则表达式
     */
    private static final Pattern DIGIT_PATTERN = Pattern.compile("^\\d+$");

    /**
     * 纯字母正则表达式（大小写）
     */
    private static final Pattern ALPHA_PATTERN = Pattern.compile("^[a-zA-Z]+$");

    /**
     * 字母+数字正则表达式
     */
    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    // ==========================================
    // 空值判断
    // ==========================================

    /**
     * 判断字符串是否为空（null 或 长度为0）
     * @param str str
     * @return 结果
     */
    public static boolean isEmpty(CharSequence str) {
        return str == null || str.isEmpty();
    }

    /**
     * 判断字符串是否不为空
     * @param str str
     * @return 结果
     */
    public static boolean isNotEmpty(CharSequence str) {
        return !isEmpty(str);
    }

    /**
     * 判断字符串是否为空白（null、空串、或全为空白字符）
     * @param str str
     * @return 结果
     */
    public static boolean isBlank(CharSequence str) {
        if (str == null || str.isEmpty()) {
            return true;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是否不为空白
     * @param str str
     * @return 结果
     */
    public static boolean isNotBlank(CharSequence str) {
        return !isBlank(str);
    }

    // ==========================================
    // 默认值处理
    // ==========================================

    /**
     * 如果字符串为空，返回默认值
     * @param str str
     * @param defaultValue defaultValue
     * @return 结果
     */
    public static String defaultIfEmpty(String str, String defaultValue) {
        return isEmpty(str) ? defaultValue : str;
    }

    /**
     * 如果字符串为空白，返回默认值
     * @param str str
     * @param defaultValue defaultValue
     * @return 结果
     */
    public static String defaultIfBlank(String str, String defaultValue) {
        return isBlank(str) ? defaultValue : str;
    }

    // ==========================================
    // 命名转换（驼峰 ↔ 下划线 ↔ 中划线）
    // ==========================================

    /**
     * 驼峰命名转下划线命名，示例：userName → user_name, UserInfo → user_info
     * @param camelCase 驼峰命名字符串
     * @return 下划线命名字符串
     */
    public static String toUnderlineCase(CharSequence camelCase) {
        if (isBlank(camelCase)) {
            return EMPTY;
        }
        StringBuilder result = new StringBuilder(camelCase.length() * 2);
        boolean prependUnderline = false;
        for (int i = 0; i < camelCase.length(); i++) {
            char c = camelCase.charAt(i);
            if (Character.isUpperCase(c)) {
                if (prependUnderline) {
                    result.append(UNDERLINE);
                }
                result.append(Character.toLowerCase(c));
                prependUnderline = true;
            } else {
                result.append(c);
                prependUnderline = !Character.isDigit(c);
            }
        }
        return result.toString();
    }

    /**
     * 下划线命名转驼峰命名（小驼峰），示例：user_name → userName
     * @param underlineCase 下划线命名字符串
     * @return 小驼峰命名字符串
     */
    public static String toCamelCase(CharSequence underlineCase) {
        return toCamelCase(underlineCase, UNDERLINE);
    }

    /**
     * 指定分隔符转驼峰命名（小驼峰），示例：user-name → userName（指定分隔符为中划线）
     * @param str        待转换字符串
     * @param delimiter  分隔符
     * @return 小驼峰命名字符串
     */
    public static String toCamelCase(CharSequence str, char delimiter) {
        if (isBlank(str)) {
            return EMPTY;
        }
        StringBuilder result = new StringBuilder(str.length());
        boolean upperCaseNext = false;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == delimiter) {
                upperCaseNext = true;
            } else {
                if (upperCaseNext) {
                    result.append(Character.toUpperCase(c));
                    upperCaseNext = false;
                } else {
                    result.append(c);
                }
            }
        }
        return result.toString();
    }

    /**
     * 下划线命名转大驼峰命名（帕斯卡命名），示例：user_name → UserName
     * @param underlineCase 下划线命名字符串
     * @return 帕斯卡命名字符串
     */
    public static String toPascalCase(CharSequence underlineCase) {
        String camelCase = toCamelCase(underlineCase);
        if (isEmpty(camelCase)) {
            return EMPTY;
        }
        return Character.toUpperCase(camelCase.charAt(0)) + camelCase.substring(1);
    }

    /**
     * 驼峰命名转中划线命名，示例：userName → user-name
     * @param camelCase 驼峰命名字符串
     * @return 中划线命名字符串
     */
    public static String toKebabCase(CharSequence camelCase) {
        String underline = toUnderlineCase(camelCase);
        return underline.replace(UNDERLINE, DASH);
    }

    // ==========================================
    // 首字母大小写
    // ==========================================

    /**
     * 首字母大写
     * @param str str
     * @return 结果
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isTitleCase(firstChar)) {
            return str;
        }
        return Character.toTitleCase(firstChar) + str.substring(1);
    }

    /**
     * 首字母小写
     * @param str str
     * @return 结果
     */
    public static String uncapitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isLowerCase(firstChar)) {
            return str;
        }
        return Character.toLowerCase(firstChar) + str.substring(1);
    }

    // ==========================================
    // 字符串内容判断
    // ==========================================

    /**
     * 判断字符串是否包含中文字符
     * @param str str
     * @return 结果
     */
    public static boolean containsChinese(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return CHINESE_PATTERN.matcher(str).find();
    }

    /**
     * 判断字符串是否为纯数字
     * @param str str
     * @return 结果
     */
    public static boolean isNumeric(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return DIGIT_PATTERN.matcher(str).matches();
    }

    /**
     * 判断字符串是否为纯字母
     * @param str str
     * @return 结果
     */
    public static boolean isAlpha(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return ALPHA_PATTERN.matcher(str).matches();
    }

    /**
     * 判断字符串是否为字母+数字组合
     * @param str str
     * @return 结果
     */
    public static boolean isAlphanumeric(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return ALPHANUMERIC_PATTERN.matcher(str).matches();
    }

    // ==========================================
    // 字符串截取与填充
    // ==========================================

    /**
     * 截断字符串，超出部分用省略号替代
     * @param str      字符串
     * @param maxLength 最大长度（包含省略号）
     * @return 截断后的字符串
     */
    public static String truncate(String str, int maxLength) {
        return truncate(str, maxLength, "...");
    }

    /**
     * 截断字符串，超出部分用指定后缀替代
     * @param str       字符串
     * @param maxLength  最大长度（包含后缀）
     * @param suffix     超出时的后缀
     * @return 截断后的字符串
     */
    public static String truncate(String str, int maxLength, String suffix) {
        if (str == null || maxLength <= 0) {
            return EMPTY;
        }
        if (str.length() <= maxLength) {
            return str;
        }
        String suffixStr = defaultIfEmpty(suffix, EMPTY);
        int prefixLength = maxLength - suffixStr.length();
        if (prefixLength <= 0) {
            return suffixStr.substring(0, Math.min(suffixStr.length(), maxLength));
        }
        return str.substring(0, prefixLength) + suffixStr;
    }

    /**
     * 左填充字符串到指定长度
     * @param str str
     * @param length length
     * @param padChar padChar
     * @return 结果
     */
    public static String padLeft(String str, int length, char padChar) {
        if (str == null) {
            str = EMPTY;
        }
        if (str.length() >= length) {
            return str;
        }
        StringBuilder sb = new StringBuilder(length);
        int padCount = length - str.length();
        sb.append(String.valueOf(padChar).repeat(padCount));
        sb.append(str);
        return sb.toString();
    }

    /**
     * 右填充字符串到指定长度
     * @param str str
     * @param length length
     * @param padChar padChar
     * @return 结果
     */
    public static String padRight(String str, int length, char padChar) {
        if (str == null) {
            str = EMPTY;
        }
        if (str.length() >= length) {
            return str;
        }
        StringBuilder sb = new StringBuilder(length);
        sb.append(str);
        int padCount = length - str.length();
        sb.append(String.valueOf(padChar).repeat(padCount));
        return sb.toString();
    }

    // ==========================================
    // 字符串拆分与合并
    // ==========================================

    /**
     * 拆分字符串为列表（自动去除空白项）
     * @param str str
     * @param delimiter delimiter
     * @return 结果
     */
    public static List<String> splitToList(String str, String delimiter) {
        if (isEmpty(str)) {
            return Collections.emptyList();
        }
        Objects.requireNonNull(delimiter, "分隔符不能为null");
        return Arrays.stream(str.split(delimiter))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());
    }

    /**
     * 拆分字符串为整数列表
     * @param str str
     * @param delimiter delimiter
     * @return 结果
     */
    public static List<Integer> splitToIntList(String str, String delimiter) {
        if (isEmpty(str)) {
            return Collections.emptyList();
        }
        Objects.requireNonNull(delimiter, "分隔符不能为null");
        return Arrays.stream(str.split(delimiter))
                .map(String::trim)
                .filter(StringUtils::isNumeric)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /**
     * 拆分字符串为长整数列表
     * @param str str
     * @param delimiter delimiter
     * @return 结果
     */
    public static List<Long> splitToLongList(String str, String delimiter) {
        if (isEmpty(str)) {
            return Collections.emptyList();
        }
        Objects.requireNonNull(delimiter, "分隔符不能为null");
        return Arrays.stream(str.split(delimiter))
                .map(String::trim)
                .filter(StringUtils::isNumeric)
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    /**
     * 合并集合为字符串
     * @param list list
     * @param delimiter delimiter
     * @return 结果
     */
    public static String join(List<?> list, String delimiter) {
        if (list == null || list.isEmpty()) {
            return EMPTY;
        }
        return list.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.joining(defaultIfEmpty(delimiter, EMPTY)));
    }

    // ==========================================
    // 脱敏处理（后台管理系统常用）
    // ==========================================

    /**
     * 手机号脱敏：保留前3后4，示例：13812345678 → 138****5678
     * @param mobile 手机号字符串
     * @return 脱敏后的手机号
     */
    public static String maskMobile(String mobile) {
        if (isEmpty(mobile) || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }

    /**
     * 邮箱脱敏：保留前2字符和@后的域名，示例：zhangsan@qq.com → zh****@qq.com
     * @param email 邮箱字符串
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) {
            return email;
        }
        return email.substring(0, 2) + "****" + email.substring(atIndex);
    }

    /**
     * 身份证号脱敏：保留前4后4，示例：110101199001011234 → 1101********1234
     * @param idCard 身份证号字符串
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (isEmpty(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 4) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 姓名脱敏：保留姓，名用*替代，示例：张三 → 张*，欧阳锋 → 欧阳*
     * @param name 姓名字符串
     * @return 脱敏后的姓名
     */
    public static String maskName(String name) {
        if (isEmpty(name) || name.length() == 1) {
            return name;
        }
        int surnameLength = (name.length() >= 3 && isCompoundSurname(name.substring(0, 2))) ? 2 : 1;
        String surname = name.substring(0, surnameLength);
        return surname + "*".repeat(name.length() - surnameLength);
    }

    /**
     * 银行卡号脱敏：保留前4后4，示例：6222021234567890 → 6222********7890
     * @param bankCard 银行卡号字符串
     * @return 脱敏后的银行卡号
     */
    public static String maskBankCard(String bankCard) {
        return maskIdCard(bankCard);
    }

    /**
     * 通用脱敏：保留前prefixLen后suffixLen，中间用****替代
     * @param str str
     * @param prefixLen prefixLen
     * @param suffixLen suffixLen
     * @return 结果
     */
    public static String mask(String str, int prefixLen, int suffixLen) {
        if (isEmpty(str) || str.length() <= prefixLen + suffixLen) {
            return str;
        }
        return str.substring(0, prefixLen) + "****" + str.substring(str.length() - suffixLen);
    }

    // ==========================================
    // 随机字符串生成
    // ==========================================

    /**
     * 生成UUID（去掉横线，32位小写）
     * @return 结果
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成指定长度的随机字符串（包含大小写字母和数字）
     * @param length length
     * @return 结果
     */
    public static String randomString(int length) {
        return randomString(length, "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789");
    }

    /**
     * 生成指定长度的随机字符串（仅大写字母和数字）
     * @param length length
     * @return 结果
     */
    public static String randomAlphanumericUpper(int length) {
        return randomString(length, "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789");
    }

    /**
     * 生成指定长度的纯数字随机字符串
     * @param length length
     * @return 结果
     */
    public static String randomNumeric(int length) {
        return randomString(length, "0123456789");
    }

    /**
     * 从指定字符集中生成随机字符串
     * @param length length
     * @param charSet charSet
     * @return 结果
     */
    public static String randomString(int length, String charSet) {
        if (length <= 0 || isEmpty(charSet)) {
            return EMPTY;
        }
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(charSet.length());
            sb.append(charSet.charAt(index));
        }
        return sb.toString();
    }

    // ==========================================
    // 字符串字节数计算
    // ==========================================

    /**
     * 获取字符串的字节长度（UTF-8编码），中文字符占3字节，英文占1字节
     * @param str 字符串
     * @return 字节长度
     */
    public static int byteLength(String str) {
        if (isEmpty(str)) {
            return 0;
        }
        return str.getBytes(StandardCharsets.UTF_8).length;
    }

    // ==========================================
    // 字符串重复与格式化
    // ==========================================

    /**
     * 重复字符串
     * @param str str
     * @param repeat repeat
     * @return 结果
     */
    public static String repeat(String str, int repeat) {
        if (isEmpty(str) || repeat <= 0) {
            return EMPTY;
        }
        return str.repeat(repeat);
    }

    /**
     * 格式化字符串模板（使用 {} 占位符），示例：format("Hello {}, today is {}", "World", "Monday")
     * @param template 模板字符串（使用 {} 作为占位符）
     * @param args     占位符对应的参数
     * @return 格式化后的字符串
     */
    public static String format(String template, Object... args) {
        if (isEmpty(template) || args == null || args.length == 0) {
            return template;
        }
        StringBuilder sb = new StringBuilder(template.length() + 50);
        int argIndex = 0;
        int i = 0;
        while (i < template.length()) {
            char c = template.charAt(i);
            if (c == '{' && i + 1 < template.length() && template.charAt(i + 1) == '}') {
                if (argIndex < args.length) {
                    sb.append(args[argIndex] != null ? args[argIndex] : "null");
                    argIndex++;
                } else {
                    sb.append("{}");
                }
                i += 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // ==========================================
    // 字符串匹配
    // ==========================================

    /**
     * 通配符匹配（支持 * 和 ? 通配符），* 匹配任意数量字符，? 匹配单个字符
     * @param text    待匹配文本
     * @param pattern 通配符模式
     * @return 是否匹配
     */
    public static boolean wildcardMatch(String text, String pattern) {
        if (text == null || pattern == null) {
            return false;
        }
        return wildcardMatchInternal(text, pattern, 0, 0);
    }

    /**
     * 通配符匹配递归实现
     * @param text text
     * @param pattern pattern
     * @param textIdx textIdx
     * @param patternIdx patternIdx
     * @return 结果
     */
    private static boolean wildcardMatchInternal(String text, String pattern, int textIdx, int patternIdx) {
        while (patternIdx < pattern.length()) {
            char p = pattern.charAt(patternIdx);
            if (p == '*') {
                while (patternIdx < pattern.length() && pattern.charAt(patternIdx) == '*') {
                    patternIdx++;
                }
                if (patternIdx == pattern.length()) {
                    return true;
                }
                for (int i = textIdx; i <= text.length(); i++) {
                    if (wildcardMatchInternal(text, pattern, i, patternIdx)) {
                        return true;
                    }
                }
                return false;
            } else {
                if (textIdx >= text.length()) {
                    return false;
                }
                if (p != '?' && p != text.charAt(textIdx)) {
                    return false;
                }
                textIdx++;
                patternIdx++;
            }
        }
        return textIdx == text.length();
    }

    // ==========================================
    // 其他常用
    // ==========================================

    /**
     * 去除字符串中的所有空白字符（包括空格、制表符、换行等）
     * @param str str
     * @return 结果
     */
    public static String removeAllWhitespace(String str) {
        if (isEmpty(str)) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length());
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                sb.append(str.charAt(i));
            }
        }
        return sb.toString();
    }

    /**
     * 计算子字符串出现次数
     * @param str str
     * @param sub sub
     * @return 结果
     */
    public static int countOccurrences(String str, String sub) {
        if (isEmpty(str) || isEmpty(sub)) {
            return 0;
        }
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(sub, index)) != -1) {
            count++;
            index += sub.length();
        }
        return count;
    }

    /**
     * 反转字符串
     * @param str str
     * @return 结果
     */
    public static String reverse(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return new StringBuilder(str).reverse().toString();
    }

    // ==========================================
    // 私有辅助方法
    // ==========================================

    /**
     * 判断是否为常见复姓
     * @param twoChars twoChars
     * @return 结果
     */
    private static boolean isCompoundSurname(String twoChars) {
        List<String> compoundSurnames = List.of(
                "欧阳", "司马", "上官", "诸葛", "司徒", "司空",
                "令狐", "宇文", "长孙", "慕容", "东方", "西门",
                "南宫", "独孤", "皇甫", "尉迟", "公孙", "端木"
        );
        return compoundSurnames.contains(twoChars);
    }
}
