package com.yolen.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 统一响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    SUCCESS(200, "操作成功"),
    CREATED(201, "已创建"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "资源冲突"),
    PAYLOAD_TOO_LARGE(413, "上传文件超过大小限制"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),
    UNPROCESSABLE_ENTITY(422, "请求无法处理"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用");

    /** 状态码 */
    private final int code;

    /** 提示信息 */
    private final String msg;
}
