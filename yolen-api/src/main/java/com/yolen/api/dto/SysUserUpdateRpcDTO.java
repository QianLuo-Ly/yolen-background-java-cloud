package com.yolen.api.dto;

import com.yolen.common.enums.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 更新用户请求（密码为空则不修改）
 */
@Data
@Schema(description = "更新用户")
public class SysUserUpdateRpcDTO implements Serializable {

    /** 用户 ID */
    @NotNull
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 手机号 */
    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 邮箱 */
    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    /** 状态 */
    @Schema(description = "状态 0=启用 1=禁用")
    private UserStatusEnum status;

    /** 新密码 */
    @Schema(description = "新密码(明文，不传则不修改)")
    private String password;
}
