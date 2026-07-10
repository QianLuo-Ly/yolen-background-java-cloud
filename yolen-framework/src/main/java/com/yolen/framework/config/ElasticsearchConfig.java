package com.yolen.framework.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import co.elastic.clients.transport.rest5_client.low_level.Rest5ClientBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpHost;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Base64;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 14:00
 * @Describe: Elasticsearch 配置 — 客户端创建 + 启动连接检测
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "elasticsearch.host")
public class ElasticsearchConfig {

    @Value("${elasticsearch.host:127.0.0.1}")
    private String host;

    @Value("${elasticsearch.port:9200}")
    private int port;

    @Value("${elasticsearch.scheme:http}")
    private String scheme;

    @Value("${elasticsearch.username:}")
    private String username;

    @Value("${elasticsearch.password:}")
    private String password;

    @Bean(destroyMethod = "close")
    public ElasticsearchClient elasticsearchClient() {
        Rest5ClientBuilder builder = Rest5Client.builder(new HttpHost(scheme, host, port));

        if (username != null && !username.isEmpty()) {
            String creds = Base64.getEncoder()
                    .encodeToString((username + ":" + password).getBytes());
            builder.setDefaultHeaders(new org.apache.hc.core5.http.Header[]{
                    new org.apache.hc.core5.http.message.BasicHeader("Authorization", "Basic " + creds)
            });
        }

        Rest5ClientTransport transport = new Rest5ClientTransport(builder.build(), new JacksonJsonpMapper());
        return new ElasticsearchClient(transport);
    }

    /**
     * @Author: YoLen
     * @Date: 2026/07/10 14:00
     * @Describe: 启动时检测 Elasticsearch 连接状态
     */
    @Slf4j
    @Component
    @ConditionalOnProperty(name = "elasticsearch.host")
    @RequiredArgsConstructor
    static class ElasticsearchStartupChecker {

        private final ElasticsearchClient esClient;

        @Value("${elasticsearch.host:127.0.0.1}")
        private String host;

        @Value("${elasticsearch.port:9200}")
        private int port;

        @Value("${elasticsearch.scheme:http}")
        private String scheme;

        @EventListener(ApplicationReadyEvent.class)
        public void onReady() {
            try {
                String clusterName = esClient.info().clusterName();
                log.info("✅ Elasticsearch 连接正常 → {}://{}:{}, cluster={}", scheme, host, port, clusterName);
            } catch (Exception e) {
                log.warn("❌ Elasticsearch 连接失败 → {}://{}:{} — {}", scheme, host, port, e.getMessage());
            }
        }
    }
}
