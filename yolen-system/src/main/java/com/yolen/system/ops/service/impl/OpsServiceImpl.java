package com.yolen.system.ops.service.impl;

import com.yolen.system.ops.service.IOpsService;
import com.yolen.system.ops.vo.ServerInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 系统运维服务实现 — 采集服务器运行时数据
 */
@Slf4j
@Service
public class OpsServiceImpl implements IOpsService {

    @Override
    public ServerInfoVO getServerInfo() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        com.sun.management.OperatingSystemMXBean sunOsBean =
                (com.sun.management.OperatingSystemMXBean) osBean;

        // 操作系统
        ServerInfoVO.OsInfo os = ServerInfoVO.OsInfo.builder()
                .name(osBean.getName())
                .arch(osBean.getArch())
                .version(osBean.getVersion())
                .build();

        // CPU
        ServerInfoVO.CpuInfo cpu = ServerInfoVO.CpuInfo.builder()
                .cores(osBean.getAvailableProcessors())
                .load(round(sunOsBean.getCpuLoad() * 100))
                .build();

        // 内存（GB）
        long totalMem = sunOsBean.getTotalMemorySize();
        long freeMem = sunOsBean.getFreeMemorySize();
        long usedMem = totalMem - freeMem;
        ServerInfoVO.MemInfo mem = ServerInfoVO.MemInfo.builder()
                .total(toGb(totalMem))
                .used(toGb(usedMem))
                .free(toGb(freeMem))
                .build();

        // 磁盘
        List<ServerInfoVO.DiskInfo> disks = new ArrayList<>();
        for (File root : File.listRoots()) {
            long total = root.getTotalSpace();
            long free = root.getFreeSpace();
            long used = total - free;
            disks.add(ServerInfoVO.DiskInfo.builder()
                    .mount(root.getPath())
                    .total(toGb(total))
                    .used(toGb(used))
                    .free(toGb(free))
                    .build());
        }

        return ServerInfoVO.builder()
                .os(os)
                .cpu(cpu)
                .mem(mem)
                .disks(disks)
                .build();
    }

    private static double toGb(long bytes) {
        return round((double) bytes / (1024 * 1024 * 1024));
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
