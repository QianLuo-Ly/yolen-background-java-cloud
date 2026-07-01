package com.yolen.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.entity.SysMenuEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单数据访问
 **/
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuEntity> {
}
