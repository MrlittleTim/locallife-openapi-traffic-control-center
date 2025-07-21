package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.springframework.stereotype.Component;

import com.kuaishou.locallife.openapi.traffic.center.component.constants.NumberConstants;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 系统监控器
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Slf4j
@Component
public class SystemMonitor {

    private final OperatingSystemMXBean osBean;
    private final Runtime runtime;
    private final ScheduledExecutorService scheduler;

    private final AtomicReference<SystemMetrics> currentMetrics;

    public SystemMonitor() {
        this.osBean = ManagementFactory.getOperatingSystemMXBean();
        this.runtime = Runtime.getRuntime();
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SystemMonitor");
            t.setDaemon(true);
            return t;
        });
        this.currentMetrics = new AtomicReference<>(new SystemMetrics());
    }

    @PostConstruct
    public void init() {
        // 每5秒更新一次系统指标
        scheduler.scheduleAtFixedRate(this::updateMetrics, 0, NumberConstants.SYSTEM_METRICS_UPDATE_INTERVAL_SECONDS, TimeUnit.SECONDS);
        log.info("System monitor started");
    }

    @PreDestroy
    public void destroy() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(NumberConstants.THREAD_POOL_SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("System monitor stopped");
    }

    /**
     * 更新系统指标
     */
    private void updateMetrics() {
        try {
            SystemMetrics metrics = new SystemMetrics();

            // CPU负载
            double systemLoadAverage = osBean.getSystemLoadAverage();
            int availableProcessors = osBean.getAvailableProcessors();
            metrics.setCpuLoad(systemLoadAverage > 0
                    ? (int) Math.min(NumberConstants.PERCENTAGE_MAX, (systemLoadAverage / availableProcessors) * NumberConstants.PERCENTAGE_MAX) : 0);

            // 内存使用
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            long maxMemory = runtime.maxMemory();

            metrics.setMemoryUsed(usedMemory);
            metrics.setMemoryTotal(maxMemory);
            metrics.setMemoryUsagePercent((int) ((usedMemory * NumberConstants.PERCENTAGE_MAX) / maxMemory));

            // 系统整体负载评估
            int systemLoad = calculateSystemLoad(metrics);
            metrics.setSystemLoad(systemLoad);

            currentMetrics.set(metrics);

            log.debug("System metrics updated: CPU={}%, Memory={}%, SystemLoad={}%",
                    metrics.getCpuLoad(), metrics.getMemoryUsagePercent(), systemLoad);

        } catch (Exception e) {
            log.error("Failed to update system metrics", e);
        }
    }

    /**
     * 计算系统整体负载
     */
    private int calculateSystemLoad(SystemMetrics metrics) {
        // 综合CPU和内存使用情况计算系统负载
        // 权重：CPU 60%, Memory 40%
        return (int) (metrics.getCpuLoad() * NumberConstants.SYSTEM_LOAD_CPU_WEIGHT + metrics.getMemoryUsagePercent()
                * NumberConstants.SYSTEM_LOAD_MEMORY_WEIGHT);
    }

    /**
     * 获取当前系统指标
     */
    public SystemMetrics getCurrentMetrics() {
        return currentMetrics.get();
    }

    /**
     * 获取系统负载百分比
     */
    public int getSystemLoad() {
        return getCurrentMetrics().getSystemLoad();
    }

    /**
     * 获取CPU负载百分比
     */
    public int getCpuLoad() {
        return getCurrentMetrics().getCpuLoad();
    }

    /**
     * 获取内存使用百分比
     */
    public int getMemoryUsagePercent() {
        return getCurrentMetrics().getMemoryUsagePercent();
    }

    /**
     * 判断系统是否过载
     */
    public boolean isSystemOverloaded() {
        return getSystemLoad() >= NumberConstants.SYSTEM_OVERLOAD_THRESHOLD;
    }

    /**
     * 判断系统是否高负载
     */
    public boolean isSystemHighLoad() {
        return getSystemLoad() >= NumberConstants.SYSTEM_HIGH_LOAD_THRESHOLD;
    }

    /**
     * 判断系统是否低负载
     */
    public boolean isSystemLowLoad() {
        return getSystemLoad() <= NumberConstants.SYSTEM_LOW_LOAD_THRESHOLD;
    }

    /**
     * 系统指标数据类
     */
    @Data
    public static class SystemMetrics {
        private int cpuLoad;              // CPU负载百分比
        private long memoryUsed;          // 已使用内存（字节）
        private long memoryTotal;         // 总内存（字节）
        private int memoryUsagePercent;   // 内存使用百分比
        private int systemLoad;           // 系统整体负载百分比
        private long timestamp;           // 时间戳

        public SystemMetrics() {
            this.timestamp = System.currentTimeMillis();
        }

        /**
         * 获取可用内存
         */
        public long getAvailableMemory() {
            return memoryTotal - memoryUsed;
        }

        /**
         * 格式化内存大小
         */
        public String formatMemorySize(long bytes) {
            long kb = bytes / NumberConstants.MEMORY_UNIT_CONVERSION_BASE;
            long mb = kb / NumberConstants.MEMORY_UNIT_CONVERSION_BASE;
            long gb = mb / NumberConstants.MEMORY_UNIT_CONVERSION_BASE;

            if (gb > 0) {
                return gb + "GB";
            } else if (mb > 0) {
                return mb + "MB";
            } else {
                return kb + "KB";
            }
        }
    }
}
