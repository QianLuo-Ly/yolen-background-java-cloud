package com.yolen.auth.service.impl;

import com.yolen.api.dto.SysLoginLogRpcDTO;
import com.yolen.api.service.SysUserRpcService;
import com.yolen.framework.util.AmapGeoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/07 10:34
 * @Describe: 登录日志异步记录 — 不影响登录主流程
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginLogAsyncService {

    /** 用户 RPC 服务 */
    @DubboReference
    private SysUserRpcService sysUserRpcService;

    /** 高德地图工具类 */
    private final AmapGeoUtil amapGeoUtil;

    /**
     * 异步记录登录日志，不影响登录主流程
     * @param userId   用户ID
     * @param username 用户名
     * @param ip       客户端 IP
     * @param lng      经度（可为 null）
     * @param lat      纬度（可为 null）
     */
    @Async("loginLogExecutor")
    public void recordLoginLog(Long userId, String username, String ip, String lng, String lat) {
        try {
            // 有经纬度则调用高德逆地理编码获取位置
            String location = null;
            if (lng != null && lat != null && !lng.isBlank() && !lat.isBlank()) {
                location = amapGeoUtil.getLocation(lng, lat);
            }

            SysLoginLogRpcDTO logDTO = SysLoginLogRpcDTO.builder()
                    .userId(userId)
                    .username(username)
                    .ip(ip)
                    .location(location)
                    .latitude(lat)
                    .longitude(lng)
                    .loginTime(LocalDateTime.now())
                    .build();

            sysUserRpcService.recordLoginLog(logDTO);
        } catch (Exception e) {
            log.warn("异步记录登录日志失败: userId={}, username={}", userId, username, e);
        }
    }
}
