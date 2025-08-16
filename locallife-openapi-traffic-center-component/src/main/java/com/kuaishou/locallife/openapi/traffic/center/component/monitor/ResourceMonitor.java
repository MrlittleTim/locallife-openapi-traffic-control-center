package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 容器/进程资源监控（容器优先，失败降级到进程级）
 */
@Slf4j
@Component
public class ResourceMonitor {

    private static final String CGROUP_V1_MEM_USAGE = "/sys/fs/cgroup/memory/memory.usage_in_bytes";
    private static final String CGROUP_V1_MEM_LIMIT = "/sys/fs/cgroup/memory/memory.limit_in_bytes";
    private static final String CGROUP_V2_MEM_USAGE = "/sys/fs/cgroup/memory.current";
    private static final String CGROUP_V2_MEM_LIMIT = "/sys/fs/cgroup/memory.max";

    private final OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

    @Getter
    public static class ResourceStats {
        private final double cpuProcessUsagePercent;
        private final double memUsagePercent;

        public ResourceStats(double cpuProcessUsagePercent, double memUsagePercent) {
            this.cpuProcessUsagePercent = round(cpuProcessUsagePercent);
            this.memUsagePercent = round(memUsagePercent);
        }
    }

    public ResourceStats sample() {
        double cpu = 0.0;
        try {
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sun = (com.sun.management.OperatingSystemMXBean) osBean;
                cpu = sun.getProcessCpuLoad() * 100.0;
            }
        } catch (Throwable t) {
            log.debug("sample cpu failed", t);
        }

        double memPercent = readContainerMemPercent();
        if (memPercent < 0) {
            memPercent = readProcessMemPercentFallback();
        }
        return new ResourceStats(cpu, memPercent);
    }

    private double readContainerMemPercent() {
        try {
            Long usage = readFirstLongIfExists(CGROUP_V2_MEM_USAGE);
            Long limit = readMemoryMax(CGROUP_V2_MEM_LIMIT);
            if (usage != null && limit != null && limit > 0) {
                return (usage * 100.0) / limit;
            }
        } catch (Throwable ignore) {
        }
        try {
            Long usage = readFirstLongIfExists(CGROUP_V1_MEM_USAGE);
            Long limit = readFirstLongIfExists(CGROUP_V1_MEM_LIMIT);
            if (usage != null && limit != null && limit > 0) {
                return (usage * 100.0) / limit;
            }
        } catch (Throwable ignore) {
        }
        return -1;
    }

    private Long readMemoryMax(String path) {
        String v = readFirstLine(path);
        if (v == null) { return null; }
        if ("max".equalsIgnoreCase(v.trim())) { return null; }
        try { return Long.parseLong(v.trim()); } catch (Exception e) { return null; }
    }

    private Long readFirstLongIfExists(String path) {
        String v = readFirstLine(path);
        if (v == null) { return null; }
        try { return Long.parseLong(v.trim()); } catch (Exception e) { return null; }
    }

    private String readFirstLine(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) { return null; }
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                return br.readLine();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private double readProcessMemPercentFallback() {
        // 无容器信息时不精确估算，返回 -1 表示不可用
        return -1;
    }

    private static double round(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}


