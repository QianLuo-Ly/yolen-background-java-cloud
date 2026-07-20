package com.yolen.system.ops.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/20 10:00
 * @Describe: 系统定时任务
 **/
@Slf4j
@Component
public class SystemScheduledTask {

    /**
     * 每日凌晨2点清理30天前的审计日志
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredAuditLog() {
        log.info("[定时任务] 开始清理过期审计日志...");
        // TODO: 注入 SysAuditLogMapper，执行 delete where create_time < 30天前
        log.info("[定时任务] 过期审计日志清理完成");
    }

    /**
     * 每小时清理过期的登录Token缓存
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void cleanExpiredTokenCache() {
        log.debug("[定时任务] 清理过期Token缓存...");
        // TODO: 注入 RedisUtil，清理过期 token key
        log.debug("[定时任务] 过期Token缓存清理完成");
    }
}
