package com.yolen.api.service;

import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色RPC服务
 **/
public interface SysRoleRpcService {

    /**
     * 获取用户权限集合（Dubbo RPC 远程调用）
     *
     * @param userId 用户 ID
     * @return 权限标识集合
     */
    Set<String> getUserPermissions(Long userId);
}
