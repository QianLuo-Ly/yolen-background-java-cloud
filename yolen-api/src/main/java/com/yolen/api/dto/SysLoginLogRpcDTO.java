package com.yolen.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/07 10:00
 * @Describe: 登录日志RPC传输对象 — auth登录成功后通过RPC写入system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLoginLogRpcDTO implements Serializable {

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 登录IP */
    private String ip;

    /** 登录位置（省市区街道） */
    private String location;

    /** 纬度 */
    private String latitude;

    /** 经度 */
    private String longitude;

    /** 登录时间 */
    private LocalDateTime loginTime;
}
