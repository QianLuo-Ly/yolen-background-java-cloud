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

    @Schema(description = "操作系统")
    private OsInfo os;

    @Schema(description = "CPU 信息")
    private CpuInfo cpu;

    @Schema(description = "内存信息")
    private MemInfo mem;

    @Schema(description = "磁盘信息")
    private List<DiskInfo> disks;

    @Data
    @Builder
    @Schema(description = "操作系统信息")
    public static class OsInfo {
        private String name;
        private String arch;
        private String version;
    }

    @Data
    @Builder
    @Schema(description = "CPU 信息")
    public static class CpuInfo {
        private int cores;
        private double load;
    }

    @Data
    @Builder
    @Schema(description = "内存信息")
    public static class MemInfo {
        private double total;
        private double used;
        private double free;
    }

    @Data
    @Builder
    @Schema(description = "磁盘信息")
    public static class DiskInfo {
        private String mount;
        private double total;
        private double used;
        private double free;
    }
}
