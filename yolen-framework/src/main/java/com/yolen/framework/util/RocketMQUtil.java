package com.yolen.framework.util;

import com.yolen.common.util.JsonUtil;
import com.yolen.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/02 10:00
 * @Describe: RocketMQ消息工具 — 同步/异步/延迟/顺序/事务
 */
@Slf4j
@Component
@ConditionalOnBean(RocketMQTemplate.class)
@RequiredArgsConstructor
public class RocketMQUtil {

    private final RocketMQTemplate rocketMQTemplate;

    // ==================== 同步发送 ====================

    /**
     * 同步发送普通消息
     *
     * @param topic   主题
     * @param payload 消息体（任意对象，自动序列化为JSON）
     * @return 发送结果
     */
    public SendResult syncSend(String topic, Object payload) {
        SendResult result = rocketMQTemplate.syncSend(topic, payload);
        log.debug("RocketMQ sync send → topic={}, msgId={}", topic, result.getMsgId());
        return result;
    }

    /**
     * 同步发送带 Tag 的消息
     *
     * @param topic   主题
     * @param tag     标签（格式 topic:tag 拼到 destination）
     * @param payload 消息体
     * @return 发送结果
     */
    public SendResult syncSend(String topic, String tag, Object payload) {
        String destination = topic + StringUtils.COLON + tag;
        SendResult result = rocketMQTemplate.syncSend(destination, payload);
        log.debug("RocketMQ sync send → destination={}, msgId={}", destination, result.getMsgId());
        return result;
    }

    /**
     * 同步发送带Key的消息（用于顺序消费/去重）
     *
     * @param topic   主题
     * @param tag     标签
     * @param payload 消息体
     * @param key     业务Key（如订单ID，相同Key保证发送到同一队列实现顺序）
     * @return 发送结果
     */
    public SendResult syncSend(String topic, String tag, Object payload, String key) {
        String destination = topic + StringUtils.COLON + tag;
        Message<?> message = MessageBuilder.withPayload(payload)
                .setHeader("KEYS", key)
                .build();
        SendResult result = rocketMQTemplate.syncSend(destination, message);
        log.debug("RocketMQ sync send → destination={}, key={}, msgId={}", destination, key, result.getMsgId());
        return result;
    }

    // ==================== 异步发送 ====================

    /**
     * 异步发送消息（不阻塞，结果通过回调获取）
     *
     * @param topic    主题
     * @param payload  消息体
     * @param callback 发送结果回调
     */
    public void asyncSend(String topic, Object payload, SendCallback callback) {
        rocketMQTemplate.asyncSend(topic, payload, callback);
        log.debug("RocketMQ async send → topic={}", topic);
    }

    /**
     * 异步发送带 Tag 和回调的消息
     *
     * @param topic    主题
     * @param tag      标签
     * @param payload  消息体
     * @param callback 发送结果回调
     */
    public void asyncSend(String topic, String tag, Object payload, SendCallback callback) {
        String destination = topic + StringUtils.COLON + tag;
        rocketMQTemplate.asyncSend(destination, payload, callback);
        log.debug("RocketMQ async send → destination={}", destination);
    }

    // ==================== 单向发送（不关心结果，最高吞吐） ====================

    /**
     * 单向发送（不等待Broker响应，最高效率）<br/>
     * 适用场景：日志收集、不重要的通知等对可靠性要求不高的场景
     *
     * @param topic   主题
     * @param payload 消息体
     */
    public void sendOneWay(String topic, Object payload) {
        rocketMQTemplate.sendOneWay(topic, payload);
        log.debug("RocketMQ one-way send → topic={}", topic);
    }

    /**
     * 单向发送带 Tag
     *
     * @param topic   主题
     * @param tag     标签
     * @param payload 消息体
     */
    public void sendOneWay(String topic, String tag, Object payload) {
        String destination = topic + StringUtils.COLON + tag;
        rocketMQTemplate.sendOneWay(destination, payload);
        log.debug("RocketMQ one-way send → destination={}", destination);
    }

    // ==================== 延迟消息 ====================

    /**
     * 发送延迟消息（秒级精度）
     *
     * @param topic       主题
     * @param payload     消息体
     * @param delaySeconds 延迟秒数（对应RocketMQ内置延迟等级：1s/5s/10s/30s/1m/2m/3m/4m/5m/6m/7m/8m/9m/10m/20m/30m/1h/2h）
     * @return 发送结果
     */
    public SendResult syncSendDelay(String topic, Object payload, int delaySeconds) {
        Message<?> message = MessageBuilder.withPayload(payload).build();
        SendResult result = rocketMQTemplate.syncSendDelayTimeSeconds(topic, message, delaySeconds);
        log.debug("RocketMQ delay send → topic={}, delay={}s, msgId={}", topic, delaySeconds, result.getMsgId());
        return result;
    }

    /**
     * 发送延迟消息带Tag（秒级精度）
     *
     * @param topic        主题
     * @param tag          标签
     * @param payload      消息体
     * @param delaySeconds 延迟秒数
     * @return 发送结果
     */
    public SendResult syncSendDelay(String topic, String tag, Object payload, int delaySeconds) {
        String destination = topic + StringUtils.COLON + tag;
        Message<?> message = MessageBuilder.withPayload(payload).build();
        SendResult result = rocketMQTemplate.syncSendDelayTimeSeconds(destination, message, delaySeconds);
        log.debug("RocketMQ delay send → destination={}, delay={}s, msgId={}", destination, delaySeconds, result.getMsgId());
        return result;
    }

    // ==================== 顺序消息 ====================

    /**
     * 同步发送顺序消息（同一queue内FIFO）<br/>
     * 使用hashKey保证相同key的消息进入同一队列，实现局部有序
     *
     * @param topic   主题
     * @param payload 消息体
     * @param hashKey 哈希Key（如订单ID，相同值进入同一队列）
     * @return 发送结果
     */
    public SendResult syncSendOrderly(String topic, Object payload, String hashKey) {
        SendResult result = rocketMQTemplate.syncSendOrderly(topic, payload, hashKey);
        log.debug("RocketMQ orderly send → topic={}, hashKey={}, msgId={}", topic, hashKey, result.getMsgId());
        return result;
    }

    /**
     * 同步发送顺序消息带Tag
     *
     * @param topic   主题
     * @param tag     标签
     * @param payload 消息体
     * @param hashKey 哈希Key
     * @return 发送结果
     */
    public SendResult syncSendOrderly(String topic, String tag, Object payload, String hashKey) {
        String destination = topic + StringUtils.COLON + tag;
        SendResult result = rocketMQTemplate.syncSendOrderly(destination, payload, hashKey);
        log.debug("RocketMQ orderly send → destination={}, hashKey={}, msgId={}", destination, hashKey, result.getMsgId());
        return result;
    }

    // ==================== 事务消息 ====================

    /**
     * 发送事务消息（同步，发送方本地事务 + 回查机制保证最终一致）<br/>
     * 注意：调用方需自行处理本地事务逻辑和回查（checkListener）
     *
     * @param topic   主题
     * @param payload 消息体
     * @param arg     事务参数（传给本地事务执行器和回查监听器）
     * @return 发送结果（COMMIT状态）
     */
    public SendResult sendInTransaction(String topic, Object payload, Object arg) {
        Message<?> message = MessageBuilder.withPayload(payload).build();
        SendResult result = rocketMQTemplate.sendMessageInTransaction(topic, message, arg);
        log.debug("RocketMQ transaction send → topic={}, msgId={}", topic, result.getMsgId());
        return result;
    }

    // ==================== 转换 ====================

    /**
     * 将RocketMQ Message转换为业务对象
     *
     * @param message RocketMQ消息
     * @param clazz   目标类型
     * @param <T>     泛型
     * @return 反序列化后的对象
     */
    public <T> T convert(Message<?> message, Class<T> clazz) {
        Object payload = message.getPayload();
        if (clazz.isInstance(payload)) {
            return clazz.cast(payload);
        }
        if (payload instanceof String) {
            return JsonUtil.fromJson((String) payload, clazz);
        }
        if (payload instanceof byte[]) {
            return JsonUtil.fromJson(new String((byte[]) payload), clazz);
        }
        throw new IllegalArgumentException("Unsupported payload type: " + payload.getClass());
    }

    /**
     * 构建带业务Key的消息体
     *
     * @param payload 消息体
     * @param key     业务Key
     * @param <T>     消息体类型
     * @return Spring Message对象
     */
    public <T> Message<T> buildMessage(T payload, String key) {
        return MessageBuilder.withPayload(payload)
                .setHeader("KEYS", key)
                .build();
    }
}
