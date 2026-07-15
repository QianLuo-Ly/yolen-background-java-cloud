package com.yolen.system.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.system.file.entity.SysFileEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: YoLen
 * @Date: 2026/07/15 16:00
 * @Describe: 文件管理 Mapper
 */
@Mapper
public interface SysFileMapper extends BaseMapper<SysFileEntity> {
}
