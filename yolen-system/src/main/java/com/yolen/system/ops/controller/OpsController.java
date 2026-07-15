package com.yolen.system.ops.controller;

import com.yolen.common.response.Result;
import com.yolen.system.ops.service.IOpsService;
import com.yolen.system.ops.vo.ServerInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 运维监控控制器 — 服务器运行状态
 */
@RestController
@RequestMapping("/ops")
@RequiredArgsConstructor
@Tag(name = "ops-运维监控", description = "系统运维相关接口")
public class OpsController {

    /** 运维服务 */
    private final IOpsService opsService;

    /**
     * 获取服务器运行状态（CPU / 内存 / 磁盘）
     * @return 服务器状态信息
     */
    @GetMapping("/server-info")
    @Operation(summary = "获取服务器运行状态（CPU / 内存 / 磁盘）")
    public Result<ServerInfoVO> serverInfo() {
        return Result.ok(opsService.getServerInfo());
    }
}
