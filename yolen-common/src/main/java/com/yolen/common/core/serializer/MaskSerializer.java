package com.yolen.common.core.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.yolen.common.core.annotation.Mask;
import com.yolen.common.core.enums.MaskTypeEnum;
import com.yolen.common.core.util.StringUtils;

import java.io.IOException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 数据脱敏 Jackson 序列化器，配合 @Mask 注解使用
 * <p>
 * 实现 ContextualSerializer 以获取字段上的 @Mask 注解配置，
 * 在序列化时自动调用对应的 StringUtils 脱敏方法。
 * </p>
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

    /** Jackson 反序列化需要的无参构造 */
    public MaskSerializer() {
        this.type = DEFAULT_TYPE;
        this.prefixLen = DEFAULT_PREFIX_LEN;
        this.suffixLen = DEFAULT_SUFFIX_LEN;
    }

    private MaskSerializer(MaskTypeEnum type, int prefixLen, int suffixLen) {
        this.type = type;
        this.prefixLen = prefixLen;
        this.suffixLen = suffixLen;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || value.isEmpty()) {
            gen.writeString(value);
            return;
        }
        gen.writeString(doMask(value));
    }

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

    /** 根据脱敏类型执行对应的脱敏操作 */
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

    /** 地址脱敏：保留前6后4，中间替换为**** */
    private String maskAddress(String address) {
        if (StringUtils.isEmpty(address) || address.length() <= ADDRESS_MIN_LEN) {
            return address;
        }
        return address.substring(0, ADDRESS_PREFIX_LEN) + "****" + address.substring(address.length() - ADDRESS_SUFFIX_LEN);
    }
}
