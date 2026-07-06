package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.system.sys.entity.SysRoleMenuEntity;
import com.yolen.system.sys.mapper.SysRoleMenuMapper;
import com.yolen.system.sys.service.ISysRoleMenuService;
import org.springframework.stereotype.Service;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色菜单关联服务实现
 **/
@Service
public class SysRoleMenuServiceImpl extends ServiceImpl<SysRoleMenuMapper, SysRoleMenuEntity> implements ISysRoleMenuService {
}
