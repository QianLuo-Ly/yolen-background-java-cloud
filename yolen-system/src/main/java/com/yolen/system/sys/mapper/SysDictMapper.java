package com.yolen.system.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.sys.entity.SysDictEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型 Mapper
 **/
@Mapper
public interface SysDictMapper extends BaseMapper<SysDictEntity> {
}
