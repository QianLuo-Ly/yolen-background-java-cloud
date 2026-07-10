package com.yolen.system.sys.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yolen.common.enums.UserStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/08
 * @Describe: 用户导出 VO
 **/
@Data
public class SysUserExportVO implements Serializable {

    /** 用户 ID */
    @ExcelProperty("用户ID")
    private Long id;

    /** 用户名 */
    @ExcelProperty("用户名")
    private String username;

    /** 昵称 */
    @ExcelProperty("昵称")
    private String nickname;

    /** 手机号 */
    @ExcelProperty("手机号")
    private String phone;

    /** 邮箱 */
    @ExcelProperty("邮箱")
    private String email;

    /** 状态 */
    @ExcelProperty("状态")
    private UserStatusEnum status;

    /** 创建时间 */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
