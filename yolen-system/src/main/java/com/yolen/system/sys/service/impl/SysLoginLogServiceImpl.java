package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.system.sys.entity.SysLoginLogEntity;
import com.yolen.system.sys.mapper.SysLoginLogMapper;
import com.yolen.system.sys.service.ISysLoginLogService;
import org.springframework.stereotype.Service;

/**
 * @Author: YoLen
 * @Date: 2026/07/07
 * @Describe: 登录日志服务实现
 **/
@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLogEntity> implements ISysLoginLogService {
}
