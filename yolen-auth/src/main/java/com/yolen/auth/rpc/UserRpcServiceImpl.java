package com.yolen.auth.rpc;

import com.yolen.api.dto.UserRpcDTO;
import com.yolen.api.service.UserRpcService;
import com.yolen.auth.entity.SysUserEntity;
import com.yolen.auth.mapper.SysUserMapper;
import com.yolen.common.core.util.BeanConvertUtil;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户RPC服务实现 — 供其他服务通过Dubbo查询用户
 */
@Component
@DubboService
@RequiredArgsConstructor
public class UserRpcServiceImpl implements UserRpcService {

    private final SysUserMapper sysUserMapper;

    /**
     * Dubbo RPC 实现：根据用户 ID 查询用户并转为 DTO 返回
     *
     * @param id 用户 ID
     * @return 用户传输对象
     */
    @Override
    public UserRpcDTO getById(Long id) {
        SysUserEntity entity = sysUserMapper.selectById(id);
        return BeanConvertUtil.toVO(entity, UserRpcDTO.class);
    }
}
