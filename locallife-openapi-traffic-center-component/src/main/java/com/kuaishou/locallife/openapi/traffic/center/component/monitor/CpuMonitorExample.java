package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * CPU监控使用示例
 * 演示如何使用CpuUtilizationMonitor组件
 *
 * @author system
 */
@Slf4j
@Component
public class CpuMonitorExample {

    @Autowired
    private CpuUtilizationMonitor cpuMonitor;

    /**
     * 定时监控CPU使用率（每30秒执行一次）
     * 可以根据需要调整执行频率
     */
    @Scheduled(fixedRate = 30000) // 30秒
    public void monitorCpuUsage() {
        try {
            // 获取当前进程CPU使用率
            double processCpuUsage = cpuMonitor.getCurrentProcessCpuUsage();
            
            // 获取系统CPU使用率
            double systemCpuUsage = cpuMonitor.getSystemCpuUsage();
            
            // 获取CPU核心数
            int processors = cpuMonitor.getAvailableProcessors();
            
            // 获取系统负载
            double loadAverage = cpuMonitor.getSystemLoadAverage();
            
            // 记录监控信息
            log.info("CPU监控报告 - 进程CPU: {}%, 系统CPU: {}%, CPU核心数: {}, 系统负载: {}", 
                processCpuUsage, systemCpuUsage, processors, loadAverage);
            
            // 检查是否超过阈值（例如80%）
            if (cpuMonitor.isCpuUsageExceedsThreshold(80.0)) {
                log.warn("警告：当前进程CPU使用率过高！当前值: {}%", processCpuUsage);
                // 这里可以添加告警逻辑，如发送通知、触发降级等
                handleHighCpuUsage(processCpuUsage);
            }
            
        } catch (Exception e) {
            log.error("CPU监控过程中发生异常", e);
        }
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
}
