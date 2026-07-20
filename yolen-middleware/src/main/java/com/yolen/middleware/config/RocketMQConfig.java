package com.yolen.middleware.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: RocketMQ 连接检测 — 启动时探测 NameServer 端口
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "rocketmq.name-server")
public class RocketMQConfig {

    @Value("${rocketmq.name-server:127.0.0.1:9876}")
    private String nameServer;

    // ==================== 启动时检测 ====================

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        boolean ok = checkConnection();
        if (ok) {
            log.info("✅ RocketMQ 连接正常 → nameServer={}", nameServer);
        } else {
            log.warn("❌ RocketMQ 连接失败 → nameServer={}，请检查 NameServer 是否已启动", nameServer);
        }
    }

    // ==================== TCP 探测 NameServer ====================

    private boolean checkConnection() {
        String[] parts = nameServer.split(";");
        for (String addr : parts) {
            String[] hostPort = addr.trim().split(":");
            if (hostPort.length != 2) {
                continue;
            }
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(hostPort[0], Integer.parseInt(hostPort[1])), 3000);
                return true;
            } catch (Exception ignored) {
                // 当前地址不通，尝试下一个
            }
        }
        return false;
    }
}
