package com.yolen.system.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.sys.entity.SysLoginLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/07
 * @Describe: 登录日志数据访问
 **/
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLogEntity> {
}
