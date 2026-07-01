package com.yolen.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.common.core.util.BeanConvertUtil;
import com.yolen.system.entity.SysMenuEntity;
import com.yolen.system.mapper.SysMenuMapper;
import com.yolen.system.service.ISysMenuService;
import com.yolen.system.vo.SysMenuVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单服务实现
 **/
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenuEntity> implements ISysMenuService {

    /**
     * 查询全部菜单并按排序字段升序返回 VO 列表
     *
     * @return 菜单 VO 列表
     */
    @Override
    public List<SysMenuVO> listAll() {
        List<SysMenuEntity> list = this.list(new LambdaQueryWrapper<SysMenuEntity>()
                .orderByAsc(SysMenuEntity::getSort));
        return BeanConvertUtil.toList(list, SysMenuVO.class);
    }

    /**
     * 根据菜单 ID 查询菜单并转为 VO 返回
     *
     * @param id 菜单 ID
     * @return 菜单 VO，不存在时返回 null
     */
    @Override
    public SysMenuVO getVOById(Long id) {
        SysMenuEntity entity = this.getById(id);
        return BeanConvertUtil.toVO(entity, SysMenuVO.class);
    }
}
