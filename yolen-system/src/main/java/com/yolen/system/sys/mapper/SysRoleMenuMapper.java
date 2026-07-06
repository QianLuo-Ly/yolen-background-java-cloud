package com.yolen.system.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.sys.entity.SysRoleMenuEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色菜单关联Mapper
 **/
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenuEntity> {
}
