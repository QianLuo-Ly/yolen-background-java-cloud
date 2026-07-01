package com.yolen.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.entity.SysUserRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户角色关联Mapper
 **/
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRoleEntity> {
}
