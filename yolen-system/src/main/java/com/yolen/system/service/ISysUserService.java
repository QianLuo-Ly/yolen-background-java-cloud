package com.yolen.system.service;

import com.yolen.api.dto.UserRpcDTO;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统用户服务接口
 **/
public interface ISysUserService {

    UserRpcDTO getById(Long id);
}
