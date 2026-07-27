package com.yolen.gateway.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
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
    private static final Pattern EXPRESSION = Pattern.compile("\\bexpression\\s*\\(",
            Pattern.CASE_INSENSITIVE);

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
        if (params.isEmpty()) {
            return chain.filter(exchange);
        }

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

        if (!dirty) {
            return chain.filter(exchange);
        }

        // 重建 URI
        URI newUri = UriComponentsBuilder.fromUri(request.getURI())
                .replaceQueryParams(mapToMultiValueMap(cleaned))
                .build(true)
                .toUri();

        ServerHttpRequest mutated = request.mutate().uri(newUri).build();
        log.warn("XSS过滤: path={}", request.getURI().getPath());
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    /**
     * 清洗单个字符串值，先 URL 解码再移除危险内容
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
