package com.yolen.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yolen.framework.entity.SysFileEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件管理 Mapper
 *
 * @author YoLen
 */
@Mapper
public interface SysFileMapper extends BaseMapper<SysFileEntity> {
}
