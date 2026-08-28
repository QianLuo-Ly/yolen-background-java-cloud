package com.yolen.gateway.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: XSS防护过滤器，清洗请求参数中的危险脚本注入
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class XssFilter implements GlobalFilter, Ordered {

    /** 匹配 <script>...</script> 标签（大小写不敏感） */
    private static final Pattern SCRIPT_TAG = Pattern.compile("<\\s*script[^>]*>.*?</\\s*script[^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    /** 匹配 javascript: 协议 */
    private static final Pattern JS_PROTOCOL = Pattern.compile("javascript\\s*:",
            Pattern.CASE_INSENSITIVE);

    /** 匹配内联事件 onxxx= */
    private static final Pattern EVENT_HANDLER = Pattern.compile("\\bon[a-z]+\\s*=",
            Pattern.CASE_INSENSITIVE);

    /** 匹配 eval( 调用 */
    private static final Pattern EVAL_CALL = Pattern.compile("\\beval\\s*\\(",
            Pattern.CASE_INSENSITIVE);

    /** 匹配 expression( 调用 */
    private static final Pattern EXPRESSION = Pattern.compile("\\bexpression\\s*\(",
            Pattern.CASE_INSENSITIVE);
    
    /** 请求体清洗大小上限（字节），超过则跳过清洗（防御超大 Body 占满内存） */
    private static final int MAX_BODY_BYTES = 10 * 1024 * 1024;

    /**
     * 过滤器执行优先级，在鉴权之前执行
     * @return 优先级数值
     */
    @Override
    public int getOrder() {
        return -150;
    }

    /**
     * 对 Query 参数执行 XSS 清洗，脏数据重建 URI 后转发
     * @param exchange 当前请求上下文
     * @param chain 过滤器链
     * @return Mono信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // 清洗 Query 参数
        MultiValueMap<String, String> params = request.getQueryParams();
        if (!params.isEmpty()) {
            boolean dirty = false;
            Map<String, String> cleaned = new LinkedHashMap<>();

            for (Map.Entry<String, List<String>> entry : params.entrySet()) {
                String key = clean(entry.getKey());
                List<String> values = entry.getValue();
                if (values != null && !values.isEmpty()) {
                    String raw = values.getFirst();
                    String cleanedVal = clean(raw);
                    if (!raw.equals(cleanedVal)) {
                        dirty = true;
                    }
                    cleaned.put(key, cleanedVal);
                }
            }

            if (dirty) {
                // 重建 URI
                URI newUri = UriComponentsBuilder.fromUri(request.getURI())
                        .replaceQueryParams(mapToMultiValueMap(cleaned))
                        .build(true)
                        .toUri();

                ServerHttpRequest mutated = request.mutate().uri(newUri).build();
                log.warn("XSS过滤: path={}，Query 参数已清洗", request.getURI().getPath());
                exchange = exchange.mutate().request(mutated).build();
            }
        }

        // 清洗 JSON 请求体
        return cleanJsonBody(exchange, chain);
    }

    /**
     * 清洗 JSON 请求体（仅处理 POST/PUT/PATCH 且 Content-Type 为 JSON 的请求）
     * multipart/form-data 不处理（清洗会破坏 multipart 边界）
     * @param exchange 当前请求上下文
     * @param chain 过滤器链
     * @return Mono信号
     */
    private Mono<Void> cleanJsonBody(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        HttpMethod method = request.getMethod();
        MediaType contentType = request.getHeaders().getContentType();
        if (method == null || !isJsonBodyMethod(method)
                || contentType == null || !isJsonContentType(contentType)) {
            return chain.filter(exchange);
        }

        // 读取完整请求体后清洗，空 Body 直接放行
        return DataBufferUtils.join(request.getBody())
                .flatMap(dataBuffer -> {
                    int size = dataBuffer.readableByteCount();
                    byte[] bytes = new byte[size];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);

                    if (size > MAX_BODY_BYTES) {
                        log.warn("XSS过滤: path={}，请求体超过 {} 字节，跳过清洗",
                                request.getURI().getPath(), MAX_BODY_BYTES);
                        return chain.filter(exchange);
                    }

                    String body = new String(bytes, StandardCharsets.UTF_8);
                    String cleaned = cleanText(body);
                    if (body.equals(cleaned)) {
                        return chain.filter(exchange);
                    }

                    log.warn("XSS过滤: path={}，请求体已清洗", request.getURI().getPath());
                    return chain.filter(exchange.mutate().request(rewriteBody(request, cleaned)).build());
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    /**
     * 重建带新 Body 的请求（同步更新 Content-Length 头）
     * @param request 原始请求
     * @param newBody 清洗后的请求体
     * @return 重建后的请求
     */
    private ServerHttpRequest rewriteBody(ServerHttpRequest request, String newBody) {
        byte[] bytes = newBody.getBytes(StandardCharsets.UTF_8);
        return new ServerHttpRequestDecorator(request) {
            @Override
            public HttpHeaders getHeaders() {
                HttpHeaders headers = HttpHeaders.writableHttpHeaders(super.getHeaders());
                headers.setContentLength(bytes.length);
                return headers;
            }

            @Override
            public Flux<DataBuffer> getBody() {
                return Flux.just(request.getBufferFactory().wrap(bytes));
            }
        };
    }

    /**
     * 判断请求方法是否可能携带 JSON Body
     * @param method 请求方法
     * @return true=是
     */
    private static boolean isJsonBodyMethod(HttpMethod method) {
        return HttpMethod.POST.equals(method)
                || HttpMethod.PUT.equals(method)
                || HttpMethod.PATCH.equals(method);
    }

    /**
     * 判断 Content-Type 是否为 JSON（含 application/*+json 扩展类型）
     * @param contentType 内容类型
     * @return true=是
     */
    private static boolean isJsonContentType(MediaType contentType) {
        return MediaType.APPLICATION_JSON.isCompatibleWith(contentType)
                || ("application".equals(contentType.getType())
                    && contentType.getSubtype() != null
                    && contentType.getSubtype().endsWith("+json"));
    }

    /**
     * 清洗单个字符串值，先 URL 解码再移除危险内容（Query 参数用）
     * @param value 原始值
     * @return 清洗后的安全值
     */
    private String clean(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        // 先 URL 解码再清洗，防止编码绕过
        try {
            value = URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
        return cleanText(value);
    }

    /**
     * 清洗单个字符串值，移除危险内容（JSON 请求体用，不做 URL 解码避免破坏 JSON）
     * @param value 原始值
     * @return 清洗后的安全值
     */
    private String cleanText(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        value = SCRIPT_TAG.matcher(value).replaceAll("");
        value = JS_PROTOCOL.matcher(value).replaceAll("");
        value = EVENT_HANDLER.matcher(value).replaceAll("_on_=");
        value = EVAL_CALL.matcher(value).replaceAll("");
        value = EXPRESSION.matcher(value).replaceAll("");
        return value;
    }

    /**
     * 将 Map 转换为 Spring MultiValueMap
     * @param map 源 Map
     * @return MultiValueMap 实例
     */
    private static MultiValueMap<String, String> mapToMultiValueMap(Map<String, String> map) {
        LinkedMultiValueMap<String, String> result = new LinkedMultiValueMap<>();
        map.forEach(result::add);
        return result;
    }
}
