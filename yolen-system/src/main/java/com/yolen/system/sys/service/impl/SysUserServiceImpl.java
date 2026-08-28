package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserPageQuery;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.enums.UserStatusEnum;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.common.response.PageResult;
import com.yolen.common.util.BCryptUtils;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.framework.util.RequestUtils;
import com.yolen.system.sys.dto.SysUserProfileDTO;
import com.yolen.system.sys.dto.SysUserRegisterDTO;
import com.yolen.system.sys.entity.SysMenuEntity;
import com.yolen.system.sys.entity.SysRoleEntity;
import com.yolen.system.sys.entity.SysRoleMenuEntity;
import com.yolen.system.sys.entity.SysUserEntity;
import com.yolen.system.sys.entity.SysUserRoleEntity;
import com.yolen.system.sys.enums.RoleStatusEnum;
import com.yolen.system.sys.mapper.SysMenuMapper;
import com.yolen.system.sys.mapper.SysRoleMenuMapper;
import com.yolen.system.sys.mapper.SysUserMapper;
import com.yolen.system.sys.mapper.SysUserRoleMapper;
import com.yolen.system.sys.service.ISysRoleService;
import com.yolen.system.sys.service.ISysUserRoleService;
import com.yolen.system.sys.service.ISysUserService;
import com.yolen.framework.config.properties.CacheProperties;
import com.yolen.framework.util.RedisUtils;
import com.yolen.system.sys.vo.SysUserExportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 系统用户服务实现 — 用户CRUD / 角色分配 / 权限查询
 **/
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUserEntity> implements ISysUserService {

    /** 普通用户角色ID（注册默认分配） */
    private static final long DEFAULT_ROLE_ID = 4L;

    /** 用户角色 Mapper */
    private final SysUserRoleMapper sysUserRoleMapper;

    /** 用户角色服务 */
    private final ISysUserRoleService sysUserRoleService;

    /** 角色菜单 Mapper */
    private final SysRoleMenuMapper sysRoleMenuMapper;

    /** 菜单 Mapper */
    private final SysMenuMapper sysMenuMapper;

    /** 角色服务 */
    private final ISysRoleService sysRoleService;

    /** Redis 工具类 */
    private final RedisUtils redisUtils;

    /** 缓存配置 */
    private final CacheProperties cacheProperties;

    // ==================== 用户标准CRUD ====================

    /**
     * 根据 ID 查询用户详情
     * @param id 用户ID
     * @return 用户信息
     */
    @Override
    @Transactional(readOnly = true)
    public SysUserRpcVO getUserById(Long id) {
        SysUserEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysUserRpcVO.class);
    }

    /**
     * 分页查询用户列表，支持用户名模糊匹配与状态过滤
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<SysUserRpcVO> pageUsers(SysUserPageQuery query) {
        LambdaQueryWrapper<SysUserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(query.getUsername())) {
            wrapper.like(SysUserEntity::getUsername, query.getUsername());
        }
        if (query.getStatus() != null) {
            Arrays.stream(UserStatusEnum.values())
                    .filter(e -> e.getCode() == query.getStatus())
                    .findFirst()
                    .ifPresent(status -> wrapper.eq(SysUserEntity::getStatus, status));
        }
        // 按 ID 倒序，保证分页数据稳定（避免新增数据时分页错乱/重复）
        wrapper.orderByDesc(SysUserEntity::getId);
        Page<SysUserEntity> page = this.page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        List<SysUserRpcVO> records = BeanConvertUtils.convertList(page.getRecords(), SysUserRpcVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增用户，校验用户名唯一性，密码 BCrypt 加密
     * @param dto 用户新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUserAddRpcDTO dto) {
        // 用户名唯一性校验
        if (this.count(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, dto.getUsername())) > 0) {
            throw new BadRequestException("用户名已存在");
        }
        SysUserEntity entity = BeanConvertUtils.convert(dto, SysUserEntity.class);
        entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        this.save(entity);
    }

    /**
     * 更新用户信息，密码非空时重新加密
     * @param dto 用户更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUserUpdateRpcDTO dto) {
        SysUserEntity entity = BeanConvertUtils.convert(dto, SysUserEntity.class);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getPassword())) {
            entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        } else {
            entity.setPassword(null);
        }
        this.updateById(entity);
    }

    /**
     * 删除用户
     * @param id 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        this.removeById(id);
    }

    // ==================== 用户业务 ====================

    /**
     * 个人中心：更新当前登录用户的个人信息（昵称、手机、邮箱、密码）
     * @param dto 个人中心更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(SysUserProfileDTO dto) {
        String currentUserId = RequestUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("未获取到当前用户信息");
        }
        SysUserEntity entity = this.getById(Long.valueOf(currentUserId));
        if (entity == null) {
            throw new BadRequestException("用户不存在");
        }
        // 只更新允许修改的字段
        if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getNickname())) {
            entity.setNickname(dto.getNickname());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getPassword())) {
            entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        }
        if (dto.getAvatar() != null) {
            entity.setAvatar(dto.getAvatar());
        }
        this.updateById(entity);
    }

    /**
     * 用户注册：创建用户（默认启用）+ 自动分配普通用户角色
     * @param dto 注册参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(SysUserRegisterDTO dto) {
        // 用户名唯一性校验
        if (this.count(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, dto.getUsername())) > 0) {
            throw new BadRequestException("用户名已存在");
        }
        SysUserEntity entity = new SysUserEntity();
        entity.setUsername(dto.getUsername());
        entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        entity.setStatus(UserStatusEnum.ENABLED);
        this.save(entity);
        // 自动分配普通用户角色
        SysUserRoleEntity userRole = new SysUserRoleEntity();
        userRole.setUserId(entity.getId());
        userRole.setRoleId(DEFAULT_ROLE_ID);
        sysUserRoleMapper.insert(userRole);
    }

    /**
     * 为用户分配角色，先全量删除再批量插入（原子性）
     * @param userId  用户 ID
     * @param roleIds 角色 ID 列表，为空时仅清空
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleEntity>()
                .eq(SysUserRoleEntity::getUserId, userId));
        if (roleIds != null && !roleIds.isEmpty()) {
            List<SysUserRoleEntity> entities = roleIds.stream().map(roleId -> {
                SysUserRoleEntity entity = new SysUserRoleEntity();
                entity.setUserId(userId);
                entity.setRoleId(roleId);
                return entity;
            }).collect(Collectors.toList());
            sysUserRoleService.saveBatch(entities);
        }
        // 清理该用户的权限缓存，下次请求时重新从 DB 加载
        redisUtils.delete(cacheProperties.getPermsKey() + userId);
    }

    // ==================== 导出 ====================

    /**
     * 导出用户列表，手机号和邮箱脱敏处理
     * @return 用户导出 VO 列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysUserExportVO> exportUsers() {
        List<SysUserEntity> list = this.list();
        List<SysUserExportVO> vos = BeanConvertUtils.convertList(list, SysUserExportVO.class);
        vos.forEach(v -> {
            v.setPhone(StringUtils.maskMobile(v.getPhone()));
            v.setEmail(StringUtils.maskEmail(v.getEmail()));
        });
        return vos;
    }

    /**
     * 获取用户权限标识集合，查询链路：用户→角色→菜单权限标识
     * @param userId 用户 ID
     * @return 权限标识集合，无权限时返回空集合
     */
    @Override
    @Transactional(readOnly = true)
    public Set<String> getUserPermissions(Long userId) {
        // 1. 查用户角色关联
        List<SysUserRoleEntity> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleEntity>()
                        .eq(SysUserRoleEntity::getUserId, userId));
        if (CollectionUtils.isEmpty(userRoles)) {
            return Collections.emptySet();
        }

        List<Long> roleIds = userRoles.stream()
                .map(SysUserRoleEntity::getRoleId)
                .collect(Collectors.toList());

        // 2. 过滤已禁用的角色
        List<SysRoleEntity> roles = sysRoleService.listByIds(roleIds);
        Set<Long> enabledRoleIds = roles.stream()
                .filter(r -> RoleStatusEnum.ENABLED.equals(r.getStatus()))
                .map(SysRoleEntity::getId)
                .collect(Collectors.toSet());

        if (enabledRoleIds.isEmpty()) {
            return Collections.emptySet();
        }

        // 3. 查角色菜单关联
        List<SysRoleMenuEntity> roleMenus = sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenuEntity>()
                        .in(SysRoleMenuEntity::getRoleId, enabledRoleIds));
        if (CollectionUtils.isEmpty(roleMenus)) {
            return Collections.emptySet();
        }

        // 4. 查菜单权限标识
        List<Long> menuIds = roleMenus.stream()
                .map(SysRoleMenuEntity::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        List<SysMenuEntity> menus = sysMenuMapper.selectByIds(menuIds);
        return menus.stream()
                .map(SysMenuEntity::getPermission)
                .filter(Objects::nonNull)
                .filter(p -> !p.isEmpty())
                .collect(Collectors.toSet());
    }
}
