package com.yolen.api.service;

import com.yolen.api.dto.UserRpcDTO;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户RPC服务接口
 **/
public interface UserRpcService {

    /**
     * 根据用户 ID 查询用户信息（Dubbo RPC 远程调用）
     *
     * @param id 用户 ID
     * @return 用户传输对象
     */
    UserRpcDTO getById(Long id);
}
