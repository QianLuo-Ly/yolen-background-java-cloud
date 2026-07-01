package com.yolen.api.dto;

import com.yolen.common.core.enums.UserStatusEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证用传输对象（含密码哈希，仅供auth模块RPC调用）
 **/
@Data
public class SysUserAuthRpcDTO implements Serializable {

    private Long id;

    private String username;

    /** BCrypt 密码哈希，仅供登录校验 */
    private String password;

    private String nickname;

    private UserStatusEnum status;
}
