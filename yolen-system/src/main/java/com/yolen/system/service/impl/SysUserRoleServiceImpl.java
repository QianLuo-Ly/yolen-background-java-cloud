package com.yolen.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.system.entity.SysUserRoleEntity;
import com.yolen.system.mapper.SysUserRoleMapper;
import com.yolen.system.service.ISysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户角色关联服务实现
 **/
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRoleEntity> implements ISysUserRoleService {
}
