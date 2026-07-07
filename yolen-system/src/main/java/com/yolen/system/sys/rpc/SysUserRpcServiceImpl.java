package com.yolen.system.sys.rpc;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.dto.SysUserAuthRpcDTO;
import com.yolen.api.dto.SysUserRpcDTO;
import com.yolen.api.dto.SysLoginLogRpcDTO;
import com.yolen.api.service.SysUserRpcService;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
import com.yolen.common.util.BCryptUtil;
import com.yolen.framework.util.BeanConvertUtil;
import com.yolen.common.util.StringUtils;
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

    private final SysUserMapper sysUserMapper;
    private final ISysLoginLogService sysLoginLogService;

    @Override
    public SysUserRpcDTO getById(Long id) {
        SysUserEntity entity = sysUserMapper.selectById(id);
        return BeanConvertUtil.convert(entity, SysUserRpcDTO.class);
    }

    @Override
    public PageResult<SysUserRpcVO> pageUsers(int current, int size) {
        Page<SysUserEntity> page = sysUserMapper.selectPage(new Page<>(current, size), null);
        List<SysUserRpcVO> records = BeanConvertUtil.convertList(page.getRecords(), SysUserRpcVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUserAddRpcDTO dto) {
        SysUserEntity entity = BeanConvertUtil.convert(dto, SysUserEntity.class);
        entity.setPassword(BCryptUtil.encode(dto.getPassword()));
        sysUserMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUserUpdateRpcDTO dto) {
        SysUserEntity entity = BeanConvertUtil.convert(dto, SysUserEntity.class);
        if (StringUtils.isNotBlank(dto.getPassword())) {
            entity.setPassword(BCryptUtil.encode(dto.getPassword()));
        } else {
            entity.setPassword(null);
        }
        sysUserMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    public SysUserAuthRpcDTO getByUsernameForAuth(String username) {
        SysUserEntity entity = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUserEntity>().eq(SysUserEntity::getUsername, username));
        return BeanConvertUtil.convert(entity, SysUserAuthRpcDTO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordLoginLog(SysLoginLogRpcDTO dto) {
        SysLoginLogEntity entity = BeanConvertUtil.convert(dto, SysLoginLogEntity.class);
        sysLoginLogService.save(entity);
    }
}
