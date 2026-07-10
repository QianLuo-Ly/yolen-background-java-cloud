package com.yolen.api.dto;

import com.yolen.common.enums.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 新增用户请求
 */
@Data
@Schema(description = "新增用户")
public class SysUserAddRpcDTO implements Serializable {

    /** 用户名 */
    @NotBlank
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /** 密码 */
    @NotBlank
    @Schema(description = "密码(明文，后端自动BCrypt加密)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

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
}
