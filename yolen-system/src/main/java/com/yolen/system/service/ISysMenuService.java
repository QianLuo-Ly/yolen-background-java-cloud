package com.yolen.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.system.entity.SysMenuEntity;
import com.yolen.system.vo.SysMenuVO;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单服务接口
 **/
public interface ISysMenuService extends IService<SysMenuEntity> {

    /**
     * 查询全部菜单（按排序升序）
     *
     * @return 菜单 VO 列表
     */
    List<SysMenuVO> listAll();

    /**
     * 根据 ID 查询菜单视图对象
     *
     * @param id 菜单 ID
     * @return 菜单 VO
     */
    SysMenuVO getVOById(Long id);
}
