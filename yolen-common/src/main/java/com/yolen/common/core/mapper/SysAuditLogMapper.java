package com.yolen.common.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.common.core.entity.SysAuditLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 审计日志数据访问
 **/
@Mapper
public interface SysAuditLogMapper extends BaseMapper<SysAuditLogEntity> {
}
