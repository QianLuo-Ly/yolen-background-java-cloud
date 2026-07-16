package com.yolen.framework.util;

import com.yolen.common.util.JsonUtil;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.config.properties.AmapProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/07 10:22
 * @Describe: 高德逆地理编码工具 — 根据经纬度获取省市区街道
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AmapGeoUtil {

    private static final String AMAP_REVERSE_GEO_URL = "https://restapi.amap.com/v3/geocode/regeo";

    private final AmapProperties amapProperties;

    /**
     * 根据经纬度获取位置描述（省市区街道）
     * @param lng 经度，如 113.92282
     * @param lat 纬度，如 22.51679
     * @return 位置描述，例如"广东省深圳市南山区粤海街道"；解析失败返回 null
     * @example getLocation("113.92282", "22.51679") → "广东省深圳市南山区粤海街道"
     */
    public String getLocation(String lng, String lat) {
        if (lng == null || lat == null || lng.isBlank() || lat.isBlank()) {
            return null;
        }

        try {
            RestClient client = RestClient.create();
            String json = client.get()
                    .uri(AMAP_REVERSE_GEO_URL + "?key={key}&location={location}&extensions=base",
                            amapProperties.getKey(), lng + "," + lat)
                    .retrieve()
                    .body(String.class);

            Map<String, Object> result = JsonUtil.fromJsonToMap(json);
            if (result == null || !"1".equals(String.valueOf(result.get("status")))) {
                log.warn("高德逆地理编码请求失败: {}", result != null ? result.get("info") : "响应为空");
                return null;
            }

            if (!(result.get("regeocode") instanceof Map<?, ?> regeocode)
                    || !(regeocode.get("addressComponent") instanceof Map<?, ?> addrComp)) {
                return null;
            }

            // 拼接省市区街道
            String province = nullSafeStr(addrComp.get("province"));
            String city = nullSafeStr(addrComp.get("city"));
            String district = nullSafeStr(addrComp.get("district"));
            String township = nullSafeStr(addrComp.get("township"));

            StringBuilder sb = new StringBuilder();
            if (!province.isEmpty()) {
                sb.append(province);
            }
            if (!city.isEmpty() && !city.equals(province)) {
                sb.append(city);
            }
            if (!district.isEmpty()) {
                sb.append(district);
            }
            if (!township.isEmpty()) {
                sb.append(township);
            }

            return sb.isEmpty() ? null : sb.toString();
        } catch (Exception e) {
            log.error("高德逆地理编码调用异常: lng={}, lat={}", lng, lat, e);
            return null;
        }
    }

    /**
     * 空安全的字符串转换，null返回空串，否则返回trim后的值
     * @param obj 原始对象
     * @return 处理后的字符串
     */
    private static String nullSafeStr(Object obj) {
        return obj == null ? StringUtils.EMPTY : obj.toString().trim();
    }
}
