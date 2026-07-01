package com.yolen.system.service.impl;

import com.yolen.api.dto.UserRpcDTO;
import com.yolen.api.service.UserRpcService;
import com.yolen.system.service.ISysUserService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统用户服务实现 — 通过Dubbo调用auth服务获取用户
 **/
@Service
public class SysUserServiceImpl implements ISysUserService {

    @DubboReference
    private UserRpcService userRpcService;

    /**
     * 通过 Dubbo RPC 调用 auth 服务，根据用户 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户传输对象
     */
    @Override
    public UserRpcDTO getById(Long id) {
        return userRpcService.getById(id);
    }
}
