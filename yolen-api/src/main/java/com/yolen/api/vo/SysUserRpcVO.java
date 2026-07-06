package com.yolen.api.vo;

import com.yolen.common.enums.MaskTypeEnum;
import com.yolen.common.enums.UserStatusEnum;
import com.yolen.framework.annotation.Mask;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户视图对象
 **/
@Data
@Schema(description = "用户信息")
public class SysUserRpcVO implements Serializable {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    @Mask(type = MaskTypeEnum.MOBILE)
    private String phone;

    @Schema(description = "邮箱")
    @Mask(type = MaskTypeEnum.EMAIL)
    private String email;

    @Schema(description = "状态")
    private UserStatusEnum status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
