package com.yolen.common.core.util;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 11:00
 * @Describe: HTTP客户端工具类（基于OkHttp3）—— 超时读yml中 okhttp.connect-timeout 等配置
 */
@Slf4j
public final class HttpUtil {

    private HttpUtil() {}

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static volatile OkHttpClient okHttpClient;

    private static OkHttpClient client() {
        if (okHttpClient == null) {
            synchronized (HttpUtil.class) {
                if (okHttpClient == null) {
                    okHttpClient = new OkHttpClient.Builder()
                            .connectTimeout(getIntProp("okhttp.connect-timeout", 10), TimeUnit.SECONDS)
                            .readTimeout(getIntProp("okhttp.read-timeout", 30), TimeUnit.SECONDS)
                            .writeTimeout(getIntProp("okhttp.write-timeout", 30), TimeUnit.SECONDS)
                            .build();
                }
            }
        }
        return okHttpClient;
    }

    private static int getIntProp(String key, int defaultValue) {
        String val = SpringContextUtil.getProperty(key);
        if (val != null && !val.isEmpty()) {
            try { return Integer.parseInt(val); } catch (NumberFormatException ignored) {}
        }
        return defaultValue;
    }

    // ==================== GET ====================

    /**
     * GET 请求
     *
     * @param url 请求地址
     * @return 响应体字符串
     */
    public static String get(String url) {
        return get(url, null, null);
    }

    /**
     * GET 请求（带参数）
     *
     * @param url    请求地址
     * @param params URL 查询参数
     * @return 响应体字符串
     */
    public static String get(String url, Map<String, String> params) {
        return get(url, params, null);
    }

    /**
     * GET 请求（带参数和自定义 Header）
     *
     * @param url     请求地址
     * @param params  URL 查询参数
     * @param headers 自定义请求头
     * @return 响应体字符串
     */
    public static String get(String url, Map<String, String> params, Map<String, String> headers) {
        HttpUrl httpUrl = HttpUrl.parse(url);
        if (httpUrl == null) {
            throw new IllegalArgumentException("无效的URL: " + url);
        }
        try {
            HttpUrl.Builder urlBuilder = httpUrl.newBuilder();
            if (params != null && !params.isEmpty()) {
                params.forEach(urlBuilder::addQueryParameter);
            }
            Request.Builder reqBuilder = new Request.Builder().url(urlBuilder.build()).get();
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(reqBuilder::addHeader);
            }
            try (Response resp = client().newCall(reqBuilder.build()).execute()) {
                return handleResponse(resp);
            }
        } catch (IOException e) {
            log.error("GET请求异常: {}", url, e);
            throw new RuntimeException("GET请求失败", e);
        }
    }

    // ==================== POST JSON ====================

    /**
     * POST 请求，Content-Type 为 application/json
     *
     * @param url  请求地址
     * @param json JSON 请求体
     * @return 响应体字符串
     */
    public static String postJson(String url, String json) {
        return postJson(url, json, null);
    }

    /**
     * POST JSON 请求（带自定义 Header）
     *
     * @param url     请求地址
     * @param json    JSON 请求体
     * @param headers 自定义请求头
     * @return 响应体字符串
     */
    public static String postJson(String url, String json, Map<String, String> headers) {
        try {
            Request.Builder reqBuilder = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(json, JSON));
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(reqBuilder::addHeader);
            }
            try (Response resp = client().newCall(reqBuilder.build()).execute()) {
                return handleResponse(resp);
            }
        } catch (IOException e) {
            log.error("POST JSON异常: {}", url, e);
            throw new RuntimeException("POST JSON失败", e);
        }
    }

    // ==================== POST Form ====================

    /**
     * POST 表单请求，Content-Type 为 application/x-www-form-urlencoded
     *
     * @param url    请求地址
     * @param params 表单参数
     * @return 响应体字符串
     */
    public static String postForm(String url, Map<String, String> params) {
        return postForm(url, params, null);
    }

    /**
     * POST 表单请求（带自定义 Header）
     *
     * @param url     请求地址
     * @param params  表单参数
     * @param headers 自定义请求头
     * @return 响应体字符串
     */
    public static String postForm(String url, Map<String, String> params, Map<String, String> headers) {
        try {
            FormBody.Builder formBuilder = new FormBody.Builder(StandardCharsets.UTF_8);
            if (params != null && !params.isEmpty()) {
                params.forEach(formBuilder::add);
            }
            Request.Builder reqBuilder = new Request.Builder().url(url).post(formBuilder.build());
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(reqBuilder::addHeader);
            }
            try (Response resp = client().newCall(reqBuilder.build()).execute()) {
                return handleResponse(resp);
            }
        } catch (IOException e) {
            log.error("POST Form异常: {}", url, e);
            throw new RuntimeException("POST Form失败", e);
        }
    }

    // ==================== 异步 ====================

    /**
     * 异步 GET 请求，结果通过 Callback 回调
     *
     * @param url      请求地址
     * @param callback OkHttp 回调
     */
    public static void getAsync(String url, Callback callback) {
        client().newCall(new Request.Builder().url(url).get().build()).enqueue(callback);
    }

    /**
     * 异步 POST JSON 请求
     *
     * @param url      请求地址
     * @param json     JSON 请求体
     * @param callback OkHttp 回调
     */
    public static void postJsonAsync(String url, String json, Callback callback) {
        RequestBody body = RequestBody.create(json, JSON);
        client().newCall(new Request.Builder().url(url).post(body).build()).enqueue(callback);
    }

    // ==================== 兜底 ====================

    private static String handleResponse(Response resp) throws IOException {
        if (!resp.isSuccessful()) {
            log.warn("HTTP请求非200: {} {}", resp.code(), resp.message());
        }
        return resp.body() != null ? resp.body().string() : null;
    }
}
