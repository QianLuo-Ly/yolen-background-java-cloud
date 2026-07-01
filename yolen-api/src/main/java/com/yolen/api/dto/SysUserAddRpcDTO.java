package com.yolen.api.dto;

import com.yolen.common.core.enums.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 新增用户请求
 **/
@Data
@Schema(description = "新增用户")
public class SysUserAddRpcDTO implements Serializable {

    @NotBlank
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank
    @Schema(description = "密码(明文，后端自动BCrypt加密)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "状态 0=启用 1=禁用")
    private UserStatusEnum status;
}
