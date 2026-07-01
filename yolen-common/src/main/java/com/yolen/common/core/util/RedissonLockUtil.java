package com.yolen.common.core.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: Redisson分布式锁工具 — 阻塞锁 / 尝试锁 / Lambda风格
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonLockUtil {

    private final RedissonClient redissonClient;

    /**
     * 阻塞加锁，直到获取成功才执行业务<br/>
     * 注意：无超时控制，高并发下可能长时间等待
     *
     * @param key     锁的 Redis Key
     * @param runnable 加锁后执行的业务逻辑
     */
    public void lock(String key, Runnable runnable) {
        RLock lock = redissonClient.getLock(key);
        lock.lock();
        try {
            runnable.run();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 阻塞加锁（带返回值）
     *
     * @param key      锁的 Redis Key
     * @param supplier 加锁后执行的业务逻辑
     * @param <T>      返回类型
     * @return 业务执行结果
     */
    public <T> T lock(String key, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(key);
        lock.lock();
        try {
            return supplier.get();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 尝试加锁，超时返回 false（推荐使用此方法替代阻塞锁）
     *
     * @param waitTime  等待获取锁的最大时间
     * @param leaseTime 持有锁的最长时间（到期自动释放，防止死锁）
     * @param unit      时间单位
     * @param runnable  加锁后执行的业务逻辑
     * @return true=成功获取并执行，false=未获取到锁
     */
    public boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit unit, Runnable runnable) {
        RLock lock = redissonClient.getLock(key);
        try {
            if (lock.tryLock(waitTime, leaseTime, unit)) {
                try {
                    runnable.run();
                    return true;
                } finally {
                    lock.unlock();
                }
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 判断锁是否被任意线程持有
     *
     * @param key 锁的 Redis Key
     * @return true=已被持有
     */
    public boolean isLocked(String key) {
        return redissonClient.getLock(key).isLocked();
    }
}
