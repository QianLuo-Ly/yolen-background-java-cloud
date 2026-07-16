package com.yolen.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 操作审计日志实体（不继承 BaseEntity，审计日志无需逻辑删除）
 */
@Data
@TableName("sys_audit_log")
@Schema(description = "操作审计日志")
public class SysAuditLogEntity implements Serializable {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    /** 操作类型 */
    @Schema(description = "操作类型 INSERT/UPDATE/DELETE")
    private String operation;

    /** 表名 */
    @Schema(description = "表名")
    private String tableName;

    /** 记录 ID */
    @Schema(description = "记录ID")
    private String recordId;

    /** SQL 语句 */
    @Schema(description = "SQL语句")
    private String sqlText;

    /** 参数 */
    @Schema(description = "参数")
    private String params;

    /** 耗时 */
    @Schema(description = "耗时(毫秒)")
    private Long costMs;

    /** 操作人 */
    @Schema(description = "操作人")
    private String operator;

    /** 请求 URL */
    @Schema(description = "请求URL")
    private String requestUrl;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
