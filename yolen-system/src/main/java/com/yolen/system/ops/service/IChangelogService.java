package com.yolen.system.ops.service;

/**
 * @Author: YoLen
 * @Date: 2026/07/06 16:57
 * @Describe: 更新日志服务接口
 **/
public interface IChangelogService {

    /** 获取更新日志 Markdown 原文 */
    String getChangelog();

}
