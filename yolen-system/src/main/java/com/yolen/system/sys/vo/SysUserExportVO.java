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

    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("用户名")
    private String username;

    @ExcelProperty("昵称")
    private String nickname;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("状态")
    private UserStatusEnum status;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
