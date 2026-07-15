package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.system.sys.entity.SysFileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件管理 Service
 *
 * @author YoLen
 */
public interface IFileService extends IService<SysFileEntity> {

    /**
     * 上传文件：存磁盘 + 入库
     *
     * @param file 上传的文件
     * @return 文件实体
     */
    SysFileEntity upload(MultipartFile file) throws IOException;

    /**
     * 分页查询文件列表，支持按文件名模糊搜索
     *
     * @param page    当前页码
     * @param size    每页大小
     * @param keyword 搜索关键词（匹配原始文件名）
     * @return 分页结果
     */
    Page<SysFileEntity> pageFiles(int page, int size, String keyword);

    /**
     * 删除文件（逻辑删除 + 物理删除磁盘文件）
     *
     * @param id 文件ID
     * @return 是否成功
     */
    boolean deleteFile(Long id);
}
