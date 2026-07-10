package com.yolen.system.sys.rpc;

import com.yolen.api.service.SysRoleRpcService;
import com.yolen.system.sys.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色权限RPC实现 — 向auth等服务暴露权限查询接口
 **/
@Component
@DubboService
@RequiredArgsConstructor
public class SysRoleRpcServiceImpl implements SysRoleRpcService {

    /** 用户服务 */
    private final ISysUserService sysUserService;

    /**
     * Dubbo RPC 实现：查询用户权限集合
     * @param userId 用户 ID
     * @return 权限标识集合
     */
    @Override
    public Set<String> getUserPermissions(Long userId) {
        return sysUserService.getUserPermissions(userId);
    }
}
