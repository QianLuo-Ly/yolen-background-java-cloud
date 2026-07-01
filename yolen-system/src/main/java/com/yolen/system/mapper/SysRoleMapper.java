package com.yolen.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.entity.SysRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色Mapper
 **/
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRoleEntity> {
}
