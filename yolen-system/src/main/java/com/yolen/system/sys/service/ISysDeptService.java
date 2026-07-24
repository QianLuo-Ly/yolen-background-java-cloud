package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.system.sys.dto.SysDeptAddDTO;
import com.yolen.system.sys.dto.SysDeptUpdateDTO;
import com.yolen.system.sys.entity.SysDeptEntity;
import com.yolen.system.sys.vo.SysDeptVO;

import java.util.List;

/**
 * 部门服务接口
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
public interface ISysDeptService extends IService<SysDeptEntity> {

    /** 查询部门树 */
    List<SysDeptVO> listTree();

    /** 根据ID查询部门 */
    SysDeptVO getDeptById(Long id);

    /** 新增部门 */
    void addDept(SysDeptAddDTO dto);

    /** 更新部门 */
    void updateDept(SysDeptUpdateDTO dto);

    /** 删除部门（如果有子部门则禁止删除） */
    void deleteDept(Long id);
}
