package com.yolen.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.system.entity.SysRoleEntity;

import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色服务接口
 **/
public interface ISysRoleService extends IService<SysRoleEntity> {

    /**
     * 分配菜单（先删后插，保证原子性）
     *
     * @param roleId  角色 ID
     * @param menuIds 菜单 ID 列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 分配角色（先删后插）
     *
     * @param userId  用户 ID
     * @param roleIds 角色 ID 列表
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户权限标识集合<br/>
     * 查询链路：用户 → 角色（过滤禁用） → 角色菜单关联 → 菜单权限标识
     *
     * @param userId 用户 ID
     * @return 权限标识集合
     */
    Set<String> getUserPermissions(Long userId);
}
