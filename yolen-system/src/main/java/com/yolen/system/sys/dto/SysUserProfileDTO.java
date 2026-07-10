package com.yolen.system.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 15:37
 * @Describe: 个人中心更新请求（仅允许修改个人信息）
 */
@Data
@Schema(description = "个人中心更新")
public class SysUserProfileDTO implements Serializable {

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 手机号 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String phone;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱")
    private String email;

    /** 新密码（不传则不修改） */
    @Schema(description = "新密码(明文，不传则不修改)")
    private String password;

    /** 头像URL（先调文件上传接口拿到URL，再传入） */
    @Schema(description = "头像URL")
    private String avatar;
}
