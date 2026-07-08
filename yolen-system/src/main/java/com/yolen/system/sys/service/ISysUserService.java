package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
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

    /** 分页查询用户（Dubbo RPC 调用 auth） */
    PageResult<SysUserRpcVO> pageUsers(int current, int size);

    /** 新增用户（Dubbo RPC 调用 auth，密码自动加密） */
    void addUser(SysUserAddRpcDTO dto);

    /** 更新用户（Dubbo RPC 调用 auth，密码为空不修改） */
    void updateUser(SysUserUpdateRpcDTO dto);

    /** 逻辑删除用户（Dubbo RPC 调用 auth） */
    void deleteUser(Long id);

    // ==================== 用户业务 ====================

    /**
     * 为用户分配角色<br/>
     * 先删除用户已有的所有角色关联，再批量插入新的关联（保证原子性）
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户权限标识集合<br/>
     * 查询链路：用户 → 角色关联 → 过滤启用角色 → 角色菜单关联 → 菜单权限标识
     */
    Set<String> getUserPermissions(Long userId);

    // ==================== 导出 ====================

    /** 导出用户列表 */
    List<SysUserExportVO> exportUsers();
}
