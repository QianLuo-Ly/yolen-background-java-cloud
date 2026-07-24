package com.yolen.api.service;

import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserAuthRpcDTO;
import com.yolen.api.dto.SysLoginLogRpcDTO;
import com.yolen.api.dto.SysUserPageQuery;
import com.yolen.api.dto.SysUserRpcDTO;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户RPC服务接口 — 供system等服务通过Dubbo操作用户数据
 */
public interface SysUserRpcService {

    /** 根据用户 ID 查询用户信息 */
    SysUserRpcDTO getById(Long id);

    /** 分页查询用户 */
    PageResult<SysUserRpcVO> pageUsers(SysUserPageQuery query);

    /** 新增用户（密码已加密由调用方处理，此处直接落库） */
    void addUser(SysUserAddRpcDTO dto);

    /** 更新用户 */
    void updateUser(SysUserUpdateRpcDTO dto);

    /** 删除用户 */
    void deleteUser(Long id);

    /** 根据用户名查询（含密码哈希，仅供auth登录校验） */
    SysUserAuthRpcDTO getByUsernameForAuth(String username);

    /** 记录登录日志 */
    void recordLoginLog(SysLoginLogRpcDTO dto);
}
