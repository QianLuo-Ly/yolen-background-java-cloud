package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserPageQuery;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
import com.yolen.system.sys.dto.SysUserProfileDTO;
import com.yolen.system.sys.dto.SysUserRegisterDTO;
import com.yolen.system.sys.entity.SysUserEntity;
import com.yolen.system.sys.vo.SysUserExportVO;

import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统用户服务接口 — 用户CRUD / 角色分配 / 权限查询
 **/
public interface ISysUserService extends IService<SysUserEntity> {

    // ==================== 用户标准CRUD ====================

    /** 根据ID查询用户 */
    SysUserRpcVO getUserById(Long id);

    /** 分页查询用户 */
    PageResult<SysUserRpcVO> pageUsers(SysUserPageQuery query);

    /** 新增用户（Dubbo RPC 调用 auth，密码自动加密） */
    void addUser(SysUserAddRpcDTO dto);

    /** 更新用户（Dubbo RPC 调用 auth，密码为空不修改） */
    void updateUser(SysUserUpdateRpcDTO dto);

    /** 逻辑删除用户（Dubbo RPC 调用 auth） */
    void deleteUser(Long id);

    // ==================== 用户业务 ====================

    /** 个人中心：更新当前登录用户的个人信息 */
    void updateProfile(SysUserProfileDTO dto);

    /** 用户注册（自动分配普通用户角色） */
    void register(SysUserRegisterDTO dto);

    /**
     * 为用户分配角色，先全量删除再批量插入（原子性）
     * @param userId  用户 ID
     * @param roleIds 角色 ID 列表，为空时仅清空
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户权限标识集合，查询链路：用户→角色→菜单权限标识
     * @param userId 用户 ID
     * @return 权限标识集合
     */
    Set<String> getUserPermissions(Long userId);

    // ==================== 导出 ====================

    /** 导出用户列表 */
    List<SysUserExportVO> exportUsers();
}
