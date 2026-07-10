package com.yolen.system.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 15:42
 * @Describe: 用户注册请求（注册后默认普通用户）
 */
@Data
@Schema(description = "用户注册")
public class SysUserRegisterDTO implements Serializable {

    /** 用户名 */
    @NotBlank
    @Size(min = 3, max = 20, message = "用户名长度 3~20 位")
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /** 密码 */
    @NotBlank
    @Size(min = 6, max = 30, message = "密码长度 6~30 位")
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
