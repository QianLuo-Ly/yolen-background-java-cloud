package com.yolen.system.ops.service;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 更新日志服务接口 — 读取 classpath 下的 markdown 文档
 **/
public interface IChangelogService {

    /**
     * 获取更新日志 Markdown 原文
     *
     * @return 更新日志内容
     */
    String getChangelog();
}
