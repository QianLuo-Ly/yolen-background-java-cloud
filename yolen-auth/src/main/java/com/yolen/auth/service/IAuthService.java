package com.yolen.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.auth.entity.SysUserEntity;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证服务接口
 **/
public interface IAuthService extends IService<SysUserEntity> {

    /**
     * 用户登录：校验用户名密码 → 生成 JWT → 缓存权限 → 返回 token
     *
     * @param username 用户名
     * @param password 明文密码
     * @return token、userId、username、nickname
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户退出：清除 Redis 中的 token 和权限缓存
     *
     * @param userId 用户 ID
     */
    void logout(Long userId);
}
