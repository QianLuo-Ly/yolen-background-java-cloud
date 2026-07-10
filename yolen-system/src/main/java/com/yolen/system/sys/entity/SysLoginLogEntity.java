package com.yolen.system.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/07
 * @Describe: 登录日志实体
 **/
@Data
@TableName("sys_login_log")
public class SysLoginLogEntity {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 登录IP */
    private String ip;

    /** 登录位置（省市区街道） */
    private String location;

    /** 纬度 */
    private String latitude;

    /** 经度 */
    private String longitude;

    /** 登录时间 */
    private LocalDateTime loginTime;

    /** 记录时间 */
    private LocalDateTime createTime;
}
