package com.yolen.framework.util;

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
        log.debug("ES delete → {}, id={}, result={}", index, id, response.result());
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
     * 多字段关键字搜索（multi_match）
     * @param index  索引名
     * @param fields 搜索字段列表
     * @param value  搜索值
     * @param clazz  文档类型
     * @param from   起始位置
     * @param size   每页数量
     * @return 搜索结果列表
     */
    public <T> List<T> searchMulti(String index, List<String> fields, String value, Class<T> clazz, int from, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                .index(index)
                .query(q -> q.multiMatch(m -> m.fields(fields).query(value)))
                .from(from)
                .size(size),
                clazz
        );
        return extractHits(response);
    }

    /**
     * 自定义查询（完全灵活的查询构建器）
     * @param index         索引名
     * @param queryBuilder  查询构建函数
     * @param clazz         文档类型
     * @param from          起始位置
     * @param size          每页数量
     * @return 搜索结果列表
     */
    public <T> List<T> search(String index, Function<Query.Builder, Query.Builder> queryBuilder, Class<T> clazz, int from, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                .index(index)
                .query(queryBuilder.apply(new Query.Builder()).build())
                .from(from)
                .size(size),
                clazz
        );
        return extractHits(response);
    }

    /**
     * 搜索并返回总数
     * @param index 索引名
     * @param field 搜索字段
     * @param value 搜索值
     * @return 匹配的文档总数
     */
    public long count(String index, String field, String value) throws IOException {
        CountResponse response = client.count(c -> c
                .index(index)
                .query(q -> q.match(m -> m.field(field).query(value)))
        );
        return response.count();
    }

    // ==================== 批量操作 ====================

    /**
     * 批量索引文档
     * @param index     索引名
     * @param documents 文档Map（key=文档ID, value=文档对象）
     * @return 是否有错误
     */
    public boolean bulkIndex(String index, Map<String, ?> documents) throws IOException {
        BulkRequest.Builder builder = new BulkRequest.Builder();
        documents.forEach((id, doc) -> builder.operations(op -> op
                .index(idx -> idx.index(index).id(id).document(doc))
        ));
        BulkResponse response = client.bulk(builder.build());
        if (response.errors()) {
            response.items().stream()
                    .filter(item -> item.error() != null)
                    .forEach(item -> log.warn("ES bulk index error → id={}, error={}", item.id(), item.error().reason()));
        }
        return response.errors();
    }

    /**
     * 批量删除文档
     * @param index 索引名
     * @param ids   文档ID列表
     * @return 是否有错误
     */
    public boolean bulkDelete(String index, List<String> ids) throws IOException {
        BulkRequest.Builder builder = new BulkRequest.Builder();
        ids.forEach(id -> builder.operations(op -> op
                .delete(d -> d.index(index).id(id))
        ));
        BulkResponse response = client.bulk(builder.build());
        return response.errors();
    }

    // ==================== 内部方法 ====================

    private <T> List<T> extractHits(SearchResponse<T> response) {
        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }
}
