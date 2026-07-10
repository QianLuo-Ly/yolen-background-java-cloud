package com.yolen.framework.listener;

import com.yolen.common.util.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 服务启动横幅
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupBanner implements ApplicationListener<ApplicationReadyEvent> {

    private final Environment env;

    /**
     * 应用启动完成后打印服务信息横幅
     * @param event 应用就绪事件
     */
    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        String appName = env.getProperty("spring.application.name", "Unknown");
        String port = env.getProperty("server.port", env.getProperty("local.server.port", "?"));
        long uptime = ManagementFactory.getRuntimeMXBean().getUptime();
        String time = DateUtils.formatUptime(uptime);
        boolean isReactive = "reactive".equalsIgnoreCase(env.getProperty("spring.main.web-application-type"));
        String docUrl = isReactive ? "无" : "http://localhost:" + port + env.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html");

        log.info("""
                        
                        ╔══════════════════════════════════════════════════╗
                        ║  🚀 {} 启动成功！                              \s
                        ╠══════════════════════════════════════════════════╣
                        ║  服务名称 : {}
                        ║  启动端口 : {}
                        ║  启动耗时 : {}                              \s
                        ║  接口文档 : {}          \s
                        ╚══════════════════════════════════════════════════╝""",
                appName, appName, port, time, docUrl);
    }
}
