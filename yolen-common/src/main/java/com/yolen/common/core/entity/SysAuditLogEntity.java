package com.yolen.common.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yolen.common.core.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 操作审计日志实体
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_audit_log")
@Schema(description = "操作审计日志")
public class SysAuditLogEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "操作类型 INSERT/UPDATE/DELETE")
    private String operation;

    @Schema(description = "表名")
    private String tableName;

    @Schema(description = "记录ID")
    private String recordId;

    @Schema(description = "SQL语句")
    private String sqlText;

    @Schema(description = "参数")
    private String params;

    @Schema(description = "耗时(毫秒)")
    private Long costMs;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "请求URL")
    private String requestUrl;
}
