package com.yolen.framework.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: Redis工具类 — 覆盖全部数据结构（String/List/Set/Hash/ZSet/Geo/HyperLogLog/Bitmap）
 */
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate redisTemplate;

    // ==================== String 字符串 ====================

    /**
     * 存入字符串（永不过期）
     *
     * @param key   Redis Key
     * @param value 字符串值
     */
    public void set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 存入字符串并设置过期时间
     *
     * @param key     Redis Key
     * @param value   字符串值
     * @param timeout 过期时长
     * @param unit    时间单位
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 获取字符串
     *
     * @param key Redis Key
     * @return 字符串值，key 不存在时返回 null
     */
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 自增 1（计数器 / 分布式 ID 生成）
     *
     * @param key Redis Key
     * @return 自增后的值
     */
    public Long incr(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 自增指定值
     *
     * @param key   Redis Key
     * @param delta 增量（可为负数）
     * @return 自增后的值
     */
    public Long incrBy(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 自减 1
     *
     * @param key Redis Key
     * @return 自减后的值
     */
    public Long decr(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    /**
     * 自减指定值
     *
     * @param key   Redis Key
     * @param delta 减量（可为负数）
     * @return 自减后的值
     */
    public Long decrBy(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    // ==================== Key 通用 ====================

    /**
     * 删除键
     *
     * @param key Redis Key
     * @return true=删除成功
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /**
     * 批量删除键
     *
     * @param keys Redis Key 集合
     * @return 成功删除的数量
     */
    public Long delete(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }

    /**
     * 判断键是否存在
     *
     * @param key Redis Key
     * @return true=存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 设置过期时间
     *
     * @param key     Redis Key
     * @param timeout 过期时长
     * @param unit    时间单位
     */
    public void expire(String key, long timeout, TimeUnit unit) {
        redisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获取剩余过期时间
     *
     * @param key  Redis Key
     * @param unit 时间单位
     * @return 剩余时长，-1 表示永不过期，-2 表示 key 不存在
     */
    public Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }

    /**
     * 模糊匹配查找键（生产慎用，会阻塞 Redis）
     *
     * @param pattern 匹配模式（如 user:*）
     * @return 匹配的 Key 集合
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    // ==================== Bitmap 位图 ====================

    /**
     * 设置位（签到、布隆过滤等场景）
     *
     * @param key    Redis Key
     * @param offset 位偏移量
     * @param value  true=1, false=0
     * @return 该位原来的值
     */
    public Boolean setBit(String key, long offset, boolean value) {
        return redisTemplate.opsForValue().setBit(key, offset, value);
    }

    /**
     * 获取位值
     *
     * @param key    Redis Key
     * @param offset 位偏移量
     * @return true=1, false=0
     */
    public Boolean getBit(String key, long offset) {
        return redisTemplate.opsForValue().getBit(key, offset);
    }

    /**
     * 统计位图中 1 的个数
     *
     * @param key Redis Key
     * @return 1 的个数
     */
    public Long bitCount(String key) {
        byte[] rawKey = redisTemplate.getStringSerializer().serialize(key);
        if (rawKey == null) {
            return 0L;
        }
        return redisTemplate.execute(connection -> connection.stringCommands().bitCount(rawKey), true);
    }

    // ==================== List 列表 ====================

    /**
     * 左侧入队（头插）
     *
     * @param key   Redis Key
     * @param value 元素值
     * @return 列表当前长度
     */
    public Long lPush(String key, String value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 批量左侧入队
     *
     * @param key    Redis Key
     * @param values 元素集合
     * @return 列表当前长度
     */
    public Long lPushAll(String key, Collection<String> values) {
        return redisTemplate.opsForList().leftPushAll(key, values);
    }

    /**
     * 右侧入队（尾插）
     *
     * @param key   Redis Key
     * @param value 元素值
     * @return 列表当前长度
     */
    public Long rPush(String key, String value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 批量右侧入队
     *
     * @param key    Redis Key
     * @param values 元素集合
     * @return 列表当前长度
     */
    public Long rPushAll(String key, Collection<String> values) {
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    /**
     * 左侧出队（头部弹出）
     *
     * @param key Redis Key
     * @return 弹出的元素，列表为空时返回 null
     */
    public String lPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    /**
     * 右侧出队（尾部弹出）
     *
     * @param key Redis Key
     * @return 弹出的元素，列表为空时返回 null
     */
    public String rPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }

    /**
     * 按索引范围查询（0 起始，-1 表示最后一个）
     *
     * @param key   Redis Key
     * @param start 起始索引
     * @param end   结束索引
     * @return 元素列表
     */
    public List<String> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /**
     * 获取列表长度
     *
     * @param key Redis Key
     * @return 元素个数
     */
    public Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    /**
     * 按索引获取元素
     *
     * @param key   Redis Key
     * @param index 索引（0 起始，负数从尾部倒数）
     * @return 元素值，越界时返回 null
     */
    public String lIndex(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    // ==================== Set 集合 ====================

    /**
     * 添加元素（自动去重）
     *
     * @param key    Redis Key
     * @param values 元素数组
     * @return 成功添加的元素个数
     */
    public Long sAdd(String key, String... values) {
        return redisTemplate.opsForSet().add(key, values);
    }

    /**
     * 获取全部成员
     *
     * @param key Redis Key
     * @return 成员集合
     */
    public Set<String> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 判断是否为集合成员
     *
     * @param key   Redis Key
     * @param value 待检查元素
     * @return true=是成员
     */
    public Boolean sIsMember(String key, String value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }

    /**
     * 获取集合大小
     *
     * @param key Redis Key
     * @return 元素个数
     */
    public Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    /**
     * 移除元素
     *
     * @param key    Redis Key
     * @param values 待移除元素
     * @return 成功移除的个数
     */
    public Long sRemove(String key, Object... values) {
        return redisTemplate.opsForSet().remove(key, values);
    }

    /**
     * 求交集
     *
     * @param key      Redis Key
     * @param otherKey 另一个 Key
     * @return 交集集合
     */
    public Set<String> sIntersect(String key, String otherKey) {
        return redisTemplate.opsForSet().intersect(key, otherKey);
    }

    /**
     * 求并集
     *
     * @param key      Redis Key
     * @param otherKey 另一个 Key
     * @return 并集集合
     */
    public Set<String> sUnion(String key, String otherKey) {
        return redisTemplate.opsForSet().union(key, otherKey);
    }

    /**
     * 求差集（key - otherKey）
     *
     * @param key      Redis Key
     * @param otherKey 另一个 Key
     * @return 差集集合
     */
    public Set<String> sDiff(String key, String otherKey) {
        return redisTemplate.opsForSet().difference(key, otherKey);
    }

    // ==================== Hash 哈希 ====================

    /**
     * 设置单个字段
     *
     * @param key   Redis Key
     * @param field 字段名
     * @param value 字段值
     */
    public void hSet(String key, String field, String value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * 批量设置字段
     *
     * @param key Redis Key
     * @param map 字段键值对
     */
    public void hSetAll(String key, Map<String, String> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 获取单个字段值
     *
     * @param key   Redis Key
     * @param field 字段名
     * @return 字段值，不存在时返回 null
     */
    public String hGet(String key, String field) {
        return (String) redisTemplate.opsForHash().get(key, field);
    }

    /**
     * 获取全部字段及值
     *
     * @param key Redis Key
     * @return 所有字段的键值对
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 删除指定字段
     *
     * @param key    Redis Key
     * @param fields 字段名数组
     * @return 成功删除的字段数
     */
    public Long hDelete(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }

    /**
     * 判断字段是否存在
     *
     * @param key   Redis Key
     * @param field 字段名
     * @return true=存在
     */
    public Boolean hHasKey(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    /**
     * 获取 Hash 字段数量
     *
     * @param key Redis Key
     * @return 字段个数
     */
    public Long hSize(String key) {
        return redisTemplate.opsForHash().size(key);
    }

    /**
     * 字段值自增
     *
     * @param key   Redis Key
     * @param field 字段名
     * @param delta 增量
     * @return 自增后的值
     */
    public Long hIncrBy(String key, String field, long delta) {
        return redisTemplate.opsForHash().increment(key, field, delta);
    }

    /**
     * 获取全部字段的值（不含字段名）
     *
     * @param key Redis Key
     * @return 值列表
     */
    public List<Object> hValues(String key) {
        return redisTemplate.opsForHash().values(key);
    }

    // ==================== ZSet 有序集合 ====================

    /**
     * 添加元素并设置分数
     *
     * @param key   Redis Key
     * @param value 元素值
     * @param score 分数（用于排序）
     * @return true=添加成功
     */
    public Boolean zAdd(String key, String value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    /**
     * 移除元素
     *
     * @param key    Redis Key
     * @param values 待移除元素
     * @return 成功移除的个数
     */
    public Long zRemove(String key, String... values) {
        return redisTemplate.opsForZSet().remove(key, (Object[]) values);
    }

    /**
     * 获取元素分数
     *
     * @param key   Redis Key
     * @param value 元素值
     * @return 分数，不存在时返回 null
     */
    public Double zScore(String key, String value) {
        return redisTemplate.opsForZSet().score(key, value);
    }

    /**
     * 正序排名（从 0 开始，分数从小到大）
     *
     * @param key   Redis Key
     * @param value 元素值
     * @return 排名，不存在时返回 null
     */
    public Long zRank(String key, String value) {
        return redisTemplate.opsForZSet().rank(key, value);
    }

    /**
     * 倒序排名（从 0 开始，分数从大到小）
     *
     * @param key   Redis Key
     * @param value 元素值
     * @return 排名
     */
    public Long zReverseRank(String key, String value) {
        return redisTemplate.opsForZSet().reverseRank(key, value);
    }

    /**
     * 获取有序集合大小
     *
     * @param key Redis Key
     * @return 元素个数
     */
    public Long zSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }

    /**
     * 按排名范围正序获取（分数从小到大）
     *
     * @param key   Redis Key
     * @param start 起始排名（0 开始）
     * @param end   结束排名
     * @return 元素集合
     */
    public Set<String> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    /**
     * 按排名范围倒序获取（分数从大到小）
     *
     * @param key   Redis Key
     * @param start 起始排名
     * @param end   结束排名
     * @return 元素集合
     */
    public Set<String> zReverseRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    /**
     * 按分数范围获取元素
     *
     * @param key Redis Key
     * @param min 最小分数
     * @param max 最大分数
     * @return 分数范围内的元素集合
     */
    public Set<String> zRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    /**
     * 元素分数自增
     *
     * @param key   Redis Key
     * @param value 元素值
     * @param delta 增量
     * @return 自增后的分数
     */
    public Double zIncrBy(String key, String value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    /**
     * 按分数范围计数
     *
     * @param key Redis Key
     * @param min 最小分数
     * @param max 最大分数
     * @return 符合条件的元素个数
     */
    public Long zCount(String key, double min, double max) {
        return redisTemplate.opsForZSet().count(key, min, max);
    }

    // ==================== Geo 地理位置 ====================

    /**
     * 添加坐标点
     *
     * @param key    Redis Key
     * @param point  经纬度坐标
     * @param member 成员名称
     * @return 成功添加的个数
     */
    public Long geoAdd(String key, Point point, String member) {
        return redisTemplate.opsForGeo().add(key, point, member);
    }

    /**
     * 计算两点距离
     *
     * @param key     Redis Key
     * @param member1 成员 1
     * @param member2 成员 2
     * @param metric  距离单位（如 Metrics.KILOMETERS）
     * @return 两点间的距离
     */
    public Distance geoDist(String key, String member1, String member2, Metrics metric) {
        return redisTemplate.opsForGeo().distance(key, member1, member2, metric);
    }

    /**
     * 获取成员坐标
     *
     * @param key     Redis Key
     * @param members 成员名称数组
     * @return 坐标列表
     */
    public List<Point> geoPos(String key, String... members) {
        return redisTemplate.opsForGeo().position(key, members);
    }

    // ==================== HyperLogLog 基数统计 ====================

    /**
     * 添加元素（自动去重统计，适用于 UV 等场景）
     *
     * @param key    Redis Key
     * @param values 元素数组
     * @return 成功添加的个数
     */
    public Long pfAdd(String key, String... values) {
        return redisTemplate.opsForHyperLogLog().add(key, values);
    }

    /**
     * 估算基数（UV 统计等场景）
     *
     * @param keys Redis Key 数组
     * @return 估算的去重后元素总数
     */
    public Long pfCount(String... keys) {
        return redisTemplate.opsForHyperLogLog().size(keys);
    }

    /**
     * 合并多个 HyperLogLog
     *
     * @param destKey    目标 Key（合并结果存入此 key）
     * @param sourceKeys 源 Key 数组
     */
    public void pfMerge(String destKey, String... sourceKeys) {
        redisTemplate.opsForHyperLogLog().union(destKey, sourceKeys);
    }
}
