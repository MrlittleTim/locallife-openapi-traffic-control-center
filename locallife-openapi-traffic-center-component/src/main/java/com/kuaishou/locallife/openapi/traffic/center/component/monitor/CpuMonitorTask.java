package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * CPU监控使用示例
 * 演示如何使用CpuUtilizationMonitor组件
 *
 * @author system
 */
@Slf4j
@Component
public class CpuMonitorTask {

    @Autowired
    private CpuUtilizationMonitor cpuMonitor;

    private final List<CpuUtilization> cpuUtilizationList = new ArrayList<>();

    public void monitorCpuUsage() {
        try {
            // 获取当前进程CPU使用率
            double processCpuUsage = cpuMonitor.getCurrentProcessCpuUsage();

            // 记录当前时间的进程CPU使用率
            cpuUtilizationList.add(CpuUtilization.builder()
                    .timestamp(System.currentTimeMillis())
                    .processCpuUsage(processCpuUsage)
                    .build());

            // 获取系统CPU使用率
            double systemCpuUsage = cpuMonitor.getSystemCpuUsage();

            // 获取CPU核心数
            int processors = cpuMonitor.getAvailableProcessors();

            // 获取系统负载
            double loadAverage = cpuMonitor.getSystemLoadAverage();

            // 记录监控信息
            log.info("CPU监控报告 - 进程CPU: {}%, 系统CPU: {}%, CPU核心数: {}, 系统负载: {}",
                    processCpuUsage, systemCpuUsage, processors, loadAverage);

            // 处理高CPU使用率的情况
            if (processCpuUsage > 80) {
                handleHighCpuUsage(processCpuUsage);
            }

        } catch (Exception e) {
            log.error("CPU监控过程中发生异常", e);
        }
    }

    public List<CpuUtilization> getCpuUtilizationList() {
        return cpuUtilizationList;
    }

    /**
     * 处理高CPU使用率的情况
     *
     * @param cpuUsage 当前CPU使用率
     */
    private void handleHighCpuUsage(double cpuUsage) {
        // 可以在这里实现具体的处理逻辑，比如：
        // 1. 发送告警通知
        // 2. 触发流量控制
        // 3. 记录性能日志
        // 4. 启动降级策略等

        log.warn("执行高CPU使用率处理逻辑，当前CPU使用率: {}%", cpuUsage);

        // 示例：可以结合流量控制中心的其他组件
        // 比如暂停部分任务或调整QPS等
    }

    /**
     * 手动触发CPU监控检查
     * 可以通过接口调用此方法进行即时检查
     */
    public void performManualCheck() {
        log.info("开始手动CPU监控检查...");

        // 获取详细的CPU监控摘要
        String summary = cpuMonitor.getCpuMonitorSummary();
        log.info("CPU监控摘要: {}", summary);

        // 检查多个阈值
        double[] thresholds = {50.0, 70.0, 90.0};
        for (double threshold : thresholds) {
            boolean exceeds = cpuMonitor.isCpuUsageExceedsThreshold(threshold);
            log.info("CPU使用率是否超过{}%: {}", threshold, exceeds ? "是" : "否");
        }
    }

    /**
     * 获取当前CPU状态信息
     *
     * @return CPU状态描述字符串
     */
    public String getCurrentCpuStatus() {
        double processCpu = cpuMonitor.getCurrentProcessCpuUsage();
        double systemCpu = cpuMonitor.getSystemCpuUsage();

        String status;
        if (processCpu < 30) {
            status = "正常";
        } else if (processCpu < 70) {
            status = "中等";
        } else if (processCpu < 90) {
            status = "较高";
        } else {
            status = "过高";
        }

        return String.format("进程CPU状态: %s (%.2f%%), 系统CPU: %.2f%%",
                status, processCpu, systemCpu);
    }

    /**
     * 定时任务，每隔1秒采集一次CPU使用率
     * 采集结果会被添加到cpuUtilizationList列表中并记录到日志
     */
    @Scheduled(fixedRate = 500)
    public void scheduledCpuMonitoring() {
        log.info("执行定时CPU监控采集...");
        monitorCpuUsage();
    }

    @Data
    @Builder
    public static class CpuUtilization {
        private long timestamp;
        private double processCpuUsage;
    }
}
