package com.yolen.middleware.util;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.DeleteIndexResponse;
import co.elastic.clients.transport.endpoints.BooleanResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 14:00
 * @Describe: Elasticsearch 工具类 — 索引管理 / 文档CRUD / 搜索
 */
@Slf4j
@Component
@ConditionalOnBean(ElasticsearchClient.class)
@RequiredArgsConstructor
public class ElasticsearchUtil {

    private final ElasticsearchClient client;

    // ==================== 索引管理 ====================

    /**
     * 创建索引
     * @param index 索引名
     * @return 创建结果
     */
    public boolean createIndex(String index) throws IOException {
        CreateIndexResponse response = client.indices().create(c -> c.index(index));
        log.debug("ES create index → {}, acknowledged={}", index, response.acknowledged());
        return response.acknowledged();
    }

    /**
     * 删除索引
     * @param index 索引名
     * @return 删除结果
     */
    public boolean deleteIndex(String index) throws IOException {
        DeleteIndexResponse response = client.indices().delete(d -> d.index(index));
        log.debug("ES delete index → {}, acknowledged={}", index, response.acknowledged());
        return response.acknowledged();
    }

    /**
     * 判断索引是否存在
     * @param index 索引名
     * @return 是否存在
     */
    public boolean indexExists(String index) throws IOException {
        BooleanResponse response = client.indices().exists(e -> e.index(index));
        return response.value();
    }

    // ==================== 文档 CRUD ====================

    /**
     * 新增/覆盖文档（指定ID）
     * @param index   索引名
     * @param id      文档ID
     * @param document 文档对象
     * @return 文档ID
     */
    public String index(String index, String id, Object document) throws IOException {
        IndexResponse response = client.index(i -> i
                .index(index)
                .id(id)
                .document(document)
        );
        log.debug("ES index → {}, id={}, version={}", index, response.id(), response.version());
        return response.id();
    }

    /**
     * 新增文档（自动生成ID）
     * @param index    索引名
     * @param document 文档对象
     * @return 文档ID
     */
    public String index(String index, Object document) throws IOException {
        IndexResponse response = client.index(i -> i
                .index(index)
                .document(document)
        );
        log.debug("ES index → {}, id={}", index, response.id());
        return response.id();
    }

    /**
     * 根据ID获取文档
     * @param index 索引名
     * @param id    文档ID
     * @param clazz 文档类型
     * @return 文档对象，不存在返回null
     */
    public <T> T get(String index, String id, Class<T> clazz) throws IOException {
        GetResponse<T> response = client.get(g -> g
                .index(index)
                .id(id),
                clazz
        );
        return response.found() ? response.source() : null;
    }

    /**
     * 根据ID删除文档
     * @param index 索引名
     * @param id    文档ID
     * @return 删除结果
     */
    public String delete(String index, String id) throws IOException {
        DeleteResponse response = client.delete(d -> d
                .index(index)
                .id(id)
        );
        log.debug("ES delete → {}, id={}, result={}", index, response.id(), response.result());
        return response.result().jsonValue();
    }

    /**
     * 更新文档（部分更新）
     * @param index  索引名
     * @param id     文档ID
     * @param update 更新内容（Map或对象）
     */
    public void update(String index, String id, Object update) throws IOException {
        client.update(u -> u
                        .index(index)
                        .id(id)
                        .doc(update),
                Map.class
        );
        log.debug("ES update → {}, id={}", index, id);
    }

    /**
     * 判断文档是否存在
     * @param index 索引名
     * @param id    文档ID
     * @return 是否存在
     */
    public boolean exists(String index, String id) throws IOException {
        BooleanResponse response = client.exists(e -> e
                .index(index)
                .id(id)
        );
        return response.value();
    }

    // ==================== 搜索 ====================

    /**
     * 搜索全部（分页）
     * @param index 索引名
     * @param clazz 文档类型
     * @param from  起始位置
     * @param size  每页数量
     * @return 搜索结果列表
     */
    public <T> List<T> searchAll(String index, Class<T> clazz, int from, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                        .index(index)
                        .from(from)
                        .size(size),
                clazz
        );
        return extractHits(response);
    }

    /**
     * 关键字搜索（单字段 match）
     * @param index 索引名
     * @param field 搜索字段
     * @param value 搜索值
     * @param clazz 文档类型
     * @param from  起始位置
     * @param size  每页数量
     * @return 搜索结果列表
     */
    public <T> List<T> search(String index, String field, String value, Class<T> clazz, int from, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                        .index(index)
                        .query(q -> q.match(m -> m.field(field).query(value)))
                        .from(from)
                        .size(size),
                clazz
        );
        return extractHits(response);
    }

    /**
     * 自定义查询搜索
     * @param index     索引名
     * @param queryFn   查询构建函数
     * @param clazz     文档类型
     * @param from      起始位置
     * @param size      每页数量
     * @param <T>       文档类型
     * @return 搜索结果列表
     */
    public <T> List<T> search(String index, Function<Query.Builder, Query.Builder> queryFn,
                              Class<T> clazz, int from, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                        .index(index)
                        .query(q -> queryFn.apply(q))
                        .from(from)
                        .size(size),
                clazz
        );
        return extractHits(response);
    }

    /**
     * 聚合搜索（计数、分组等）
     * @param index  索引名
     * @param query  查询条件
     * @param clazz  文档类型
     * @return 搜索结果（包含聚合）
     */
    public <T> SearchResponse<T> searchWithAggs(String index, Query query, Class<T> clazz) throws IOException {
        return client.search(s -> s
                        .index(index)
                        .query(query),
                clazz
        );
    }

    // ==================== 批量操作 ====================

    /**
     * 批量写入文档（Bulk）
     * @param index  索引名
     * @param docs   文档列表（Map 格式）
     * @return Bulk 响应
     */
    public BulkResponse bulkIndex(String index, List<Map<String, Object>> docs) throws IOException {
        BulkRequest.Builder br = new BulkRequest.Builder();
        for (Map<String, Object> doc : docs) {
            br.operations(op -> op.index(idx -> idx.index(index).document(doc)));
        }
        BulkResponse response = client.bulk(br.build());
        log.debug("ES bulk index → {}, total={}", index, docs.size());
        return response;
    }

    // ==================== 内部方法 ====================

    /**
     * 从 SearchResponse 中提取 source 列表
     * @param response SearchResponse
     * @return source 列表
     */
    private <T> List<T> extractHits(SearchResponse<T> response) {
        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }
}
