package com.yolen.api.dto;

import com.yolen.common.enums.UserStatusEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证用传输对象（含密码哈希，仅供auth模块RPC调用）
 */
@Data
public class SysUserAuthRpcDTO implements Serializable {

    /** 用户 ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** BCrypt 密码哈希，仅供登录校验 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 状态 */
    private UserStatusEnum status;
}
