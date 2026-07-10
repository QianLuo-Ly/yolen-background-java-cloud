package com.yolen.framework.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.yolen.framework.annotation.Mask;
import com.yolen.common.enums.MaskTypeEnum;
import com.yolen.common.util.StringUtils;

import java.io.IOException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 数据脱敏 Jackson 序列化器，配合 @Mask 注解使用
 */
public class MaskSerializer extends JsonSerializer<String> implements ContextualSerializer {

    /** 默认脱敏类型 */
    private static final MaskTypeEnum DEFAULT_TYPE = MaskTypeEnum.MOBILE;
    /** 默认保留前3位 */
    private static final int DEFAULT_PREFIX_LEN = 3;
    /** 默认保留后4位 */
    private static final int DEFAULT_SUFFIX_LEN = 4;
    /** 地址最短脱敏长度 */
    private static final int ADDRESS_MIN_LEN = 10;
    /** 地址保留前6位 */
    private static final int ADDRESS_PREFIX_LEN = 6;
    /** 地址保留后4位 */
    private static final int ADDRESS_SUFFIX_LEN = 4;

    private final MaskTypeEnum type;
    private final int prefixLen;
    private final int suffixLen;

    /**
     * Jackson 反序列化需要的无参构造
     */
    public MaskSerializer() {
        this.type = DEFAULT_TYPE;
        this.prefixLen = DEFAULT_PREFIX_LEN;
        this.suffixLen = DEFAULT_SUFFIX_LEN;
    }

    /**
     * 指定脱敏参数的私有构造
     * @param type 脱敏类型
     * @param prefixLen 保留前缀长度
     * @param suffixLen 保留后缀长度
     */
    private MaskSerializer(MaskTypeEnum type, int prefixLen, int suffixLen) {
        this.type = type;
        this.prefixLen = prefixLen;
        this.suffixLen = suffixLen;
    }

    /**
     * 序列化时对字符串值执行脱敏处理
     * @param value 原始值
     * @param gen JSON生成器
     * @param serializers 序列化器提供者
     * @throws IOException IO异常
     */
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || value.isEmpty()) {
            gen.writeString(value);
            return;
        }
        gen.writeString(doMask(value));
    }

    /**
     * 根据属性上的 @Mask 注解创建上下文序列化器
     * @param prov 序列化器提供者
     * @param property Bean属性
     * @return 上下文序列化器
     * @throws JsonMappingException 映射异常
     */
    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        if (property == null) {
            return this;
        }
        Mask mask = property.getAnnotation(Mask.class);
        if (mask == null) {
            mask = property.getContextAnnotation(Mask.class);
        }
        if (mask == null) {
            return this;
        }
        return new MaskSerializer(mask.type(), mask.prefixLen(), mask.suffixLen());
    }

    /**
     * 根据脱敏类型执行对应的脱敏操作
     * @param value 原始值
     * @return 脱敏后的值
     */
    private String doMask(String value) {
        return switch (type) {
            case MOBILE -> StringUtils.maskMobile(value);
            case EMAIL -> StringUtils.maskEmail(value);
            case ID_CARD -> StringUtils.maskIdCard(value);
            case NAME -> StringUtils.maskName(value);
            case BANK_CARD -> StringUtils.maskBankCard(value);
            case ADDRESS -> maskAddress(value);
            case CUSTOM -> StringUtils.mask(value, prefixLen, suffixLen);
        };
    }

    /**
     * 地址脱敏：保留前6后4，中间替换为****
     * @param address 地址字符串
     * @return 脱敏后的地址
     */
    private String maskAddress(String address) {
        if (StringUtils.isEmpty(address) || address.length() <= ADDRESS_MIN_LEN) {
            return address;
        }
        return address.substring(0, ADDRESS_PREFIX_LEN) + "****" + address.substring(address.length() - ADDRESS_SUFFIX_LEN);
    }
}
