package com.yolen.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 登录请求DTO
 */
@Data
@Schema(description = "登录请求")
public class AuthLoginDTO {

    /** 用户名 */
    @NotBlank
    @Schema(description = "用户名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /** 密码 */
    @NotBlank
    @Schema(description = "密码", example = "admin123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    /** 经度 */
    @Schema(description = "经度（前端浏览器定位获取，为空则仅记录IP）", example = "113.92282")
    private String longitude;

    /** 纬度 */
    @Schema(description = "纬度（前端浏览器定位获取，为空则仅记录IP）", example = "22.51679")
    private String latitude;
}
