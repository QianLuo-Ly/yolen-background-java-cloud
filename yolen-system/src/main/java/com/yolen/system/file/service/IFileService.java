package com.yolen.system.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.common.response.PageResult;
import com.yolen.system.file.entity.SysFileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/15 16:00
 * @Describe: 文件管理 Service 接口
 */
public interface IFileService extends IService<SysFileEntity> {

    /**
     * 上传文件：存磁盘 + 入库
     * @param file 上传的文件
     * @return 文件实体
     */
    SysFileEntity upload(MultipartFile file) throws IOException;

    /**
     * 分页查询文件列表，支持按文件名模糊搜索
     * @param page    当前页码
     * @param size    每页大小
     * @param keyword 搜索关键词（匹配原始文件名）
     * @return 分页结果
     */
    PageResult<SysFileEntity> pageFiles(int page, int size, String keyword);

    /**
     * 删除文件（逻辑删除 + 物理删除磁盘文件）
     * @param id 文件ID
     */
    void deleteFile(Long id);

    /**
     * 批量删除文件
     * @param ids 文件ID列表
     */
    void deleteBatch(List<Long> ids);
}
