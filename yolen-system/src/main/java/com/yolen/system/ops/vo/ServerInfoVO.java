package com.yolen.system.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 服务器运维信息
 **/
@Data
@Builder
@Schema(description = "服务器运行状态")
public class ServerInfoVO {

    /** 操作系统 */
    @Schema(description = "操作系统")
    private OsInfo os;

    /** CPU 信息 */
    @Schema(description = "CPU 信息")
    private CpuInfo cpu;

    /** 内存信息 */
    @Schema(description = "内存信息")
    private MemInfo mem;

    /** 磁盘信息 */
    @Schema(description = "磁盘信息")
    private List<DiskInfo> disks;

    @Data
    @Builder
    @Schema(description = "操作系统信息")
    public static class OsInfo {
        /** 系统名称 */
        private String name;

        /** 系统架构 */
        private String arch;

        /** 系统版本 */
        private String version;
    }

    @Data
    @Builder
    @Schema(description = "CPU 信息")
    public static class CpuInfo {
        /** CPU 核心数 */
        private int cores;

        /** CPU 负载 */
        private double load;
    }

    @Data
    @Builder
    @Schema(description = "内存信息")
    public static class MemInfo {
        /** 总内存 */
        private double total;

        /** 已用内存 */
        private double used;

        /** 空闲内存 */
        private double free;
    }

    @Data
    @Builder
    @Schema(description = "磁盘信息")
    public static class DiskInfo {
        /** 挂载点 */
        private String mount;

        /** 总容量 */
        private double total;

        /** 已用空间 */
        private double used;

        /** 空闲空间 */
        private double free;
    }
}
