package com.yolen.api.dto;

import com.yolen.common.enums.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户传输对象
 */
@Data
@Schema(description = "用户信息")
public class SysUserRpcDTO implements Serializable {

    /** 用户 ID */
    @Schema(description = "用户ID")
    private Long id;

    /** 用户名 */
    @Schema(description = "用户名")
    private String username;

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 手机号 */
    @Schema(description = "手机号")
    private String phone;

    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email;

    /** 状态 */
    @Schema(description = "状态")
    private UserStatusEnum status;

    /** 头像URL */
    @Schema(description = "头像URL")
    private String avatar;
}
