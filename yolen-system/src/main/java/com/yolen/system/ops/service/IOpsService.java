package com.yolen.system.ops.service;

import com.yolen.system.ops.vo.ServerInfoVO;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 系统运维服务接口 — 获取服务器运行状态
 **/
public interface IOpsService {

    /**
     * 获取服务器运维信息（操作系统 / CPU / 内存 / 磁盘）
     */
    ServerInfoVO getServerInfo();
}
