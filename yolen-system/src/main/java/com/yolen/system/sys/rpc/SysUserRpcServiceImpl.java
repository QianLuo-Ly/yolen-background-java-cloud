package com.yolen.system.sys.rpc;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserPageQuery;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.dto.SysUserAuthRpcDTO;
import com.yolen.api.dto.SysUserRpcDTO;
import com.yolen.api.dto.SysLoginLogRpcDTO;
import com.yolen.api.service.SysUserRpcService;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
import com.yolen.common.util.BCryptUtils;
import com.yolen.framework.util.BeanConvertUtils;
import org.apache.commons.lang3.StringUtils;
import com.yolen.system.sys.entity.SysUserEntity;
import com.yolen.system.sys.mapper.SysUserMapper;
import com.yolen.system.sys.entity.SysLoginLogEntity;
import com.yolen.system.sys.service.ISysLoginLogService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户RPC服务实现 — 供auth等服务通过Dubbo操作用户数据
 */
@Component
@DubboService
@RequiredArgsConstructor
public class SysUserRpcServiceImpl implements SysUserRpcService {

    /** 用户 Mapper */
    private final SysUserMapper sysUserMapper;

    /** 登录日志服务 */
    private final ISysLoginLogService sysLoginLogService;

    /**
     * 根据用户 ID 查询用户信息
     * @param id 用户ID
     * @return 用户信息，不存在返回null
     */
    @Override
    public SysUserRpcDTO getById(Long id) {
        SysUserEntity entity = sysUserMapper.selectById(id);
        return BeanConvertUtils.convert(entity, SysUserRpcDTO.class);
    }

    /**
     * 分页查询用户列表
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<SysUserRpcVO> pageUsers(SysUserPageQuery query) {
        Page<SysUserEntity> page = sysUserMapper.selectPage(new Page<>(query.getCurrent(), query.getSize()), null);
        List<SysUserRpcVO> records = BeanConvertUtils.convertList(page.getRecords(), SysUserRpcVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增用户，密码 BCrypt 加密后入库
     * @param dto 用户新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUserAddRpcDTO dto) {
        SysUserEntity entity = BeanConvertUtils.convert(dto, SysUserEntity.class);
        entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        sysUserMapper.insert(entity);
    }

    /**
     * 更新用户信息，密码非空时重新加密
     * @param dto 用户更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUserUpdateRpcDTO dto) {
        SysUserEntity entity = BeanConvertUtils.convert(dto, SysUserEntity.class);
        if (StringUtils.isNotBlank(dto.getPassword())) {
            entity.setPassword(BCryptUtils.encode(dto.getPassword()));
        } else {
            entity.setPassword(null);
        }
        sysUserMapper.updateById(entity);
    }

    /**
     * 删除用户
     * @param id 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 根据用户名查询用户认证信息
     * @param username 用户名
     * @return 用户认证信息，不存在返回null
     */
    @Override
    public SysUserAuthRpcDTO getByUsernameForAuth(String username) {
        SysUserEntity entity = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUserEntity>().eq(SysUserEntity::getUsername, username));
        return BeanConvertUtils.convert(entity, SysUserAuthRpcDTO.class);
    }

    /**
     * 记录登录日志
     * @param dto 登录日志参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordLoginLog(SysLoginLogRpcDTO dto) {
        SysLoginLogEntity entity = BeanConvertUtils.convert(dto, SysLoginLogEntity.class);
        sysLoginLogService.save(entity);
    }
}
