package com.yolen.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.entity.SysUserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户数据访问
 **/
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserEntity> {
}
