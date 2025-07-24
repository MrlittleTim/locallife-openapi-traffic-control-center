package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * CPU利用率监控组件
 * 提供获取当前进程CPU利用率的功能
 *
 * @author system
 */
@Slf4j
@Component
public class CpuUtilizationMonitor {

    private final OperatingSystemMXBean osBean;
    private final MBeanServer mbeanServer;
    private ObjectName objectName;

    public CpuUtilizationMonitor() {
        this.osBean = ManagementFactory.getOperatingSystemMXBean();
        this.mbeanServer = ManagementFactory.getPlatformMBeanServer();
        try {
            this.objectName = new ObjectName("java.lang:type=OperatingSystem");
        } catch (Exception e) {
            log.error("Failed to create ObjectName for OperatingSystem MBean", e);
        }
    }

    /**
     * 获取当前进程的CPU利用率（百分比）
     * 使用OperatingSystemMXBean获取进程CPU使用率
     *
     * @param normalized 是否将结果标准化为单核CPU使用率（默认为true）
     * @return CPU利用率百分比，范围0-100，保留2位小数。如果normalized=false，多核心系统可能返回>100%的值
     */
    public double getCurrentProcessCpuUsage(boolean normalized) {
        double cpuUsage = 0;
        try {
            // 方法1：使用com.sun.management.OperatingSystemMXBean (推荐)
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = 
                    (com.sun.management.OperatingSystemMXBean) osBean;
                cpuUsage = sunOsBean.getProcessCpuLoad();
                
                if (cpuUsage >= 0) {
                    // 转换为百分比
                    cpuUsage = cpuUsage * 100;
                    
                    // 如果需要标准化，除以CPU核心数
                    if (normalized) {
                        int processors = getAvailableProcessors();
                        if (processors > 0) {
                            cpuUsage = cpuUsage / processors;
                        }
                    }
                    
                    // 保留2位小数
                    BigDecimal result = new BigDecimal(cpuUsage)
                        .setScale(2, RoundingMode.HALF_UP);
                    cpuUsage = result.doubleValue();
                    log.debug("Current process CPU usage: {}%{}", cpuUsage, 
                              normalized ? " (normalized by core count)" : "");
                    return cpuUsage;
                }
            }
            
            // 方法2：使用MBeanServer获取（备用方案）
            return getCpuUsageViaMBean(normalized);
            
        } catch (Exception e) {
            log.warn("Failed to get process CPU usage, returning last known value: {}", cpuUsage, e);
            return cpuUsage;
        }
    }

    /**
     * 获取当前进程的CPU利用率（百分比）
     * 默认返回标准化后的结果（除以CPU核心数）
     *
     * @return 标准化的CPU利用率百分比，范围0-100，保留2位小数
     */
    public double getCurrentProcessCpuUsage() {
        return getCurrentProcessCpuUsage(true);
    }

    /**
     * 通过MBeanServer获取CPU使用率（备用方案）
     * 
     * @param normalized 是否将结果标准化为单核CPU使用率
     * @return CPU利用率百分比
     */
    private double getCpuUsageViaMBean(boolean normalized) {
        double cpuUsage = 0;
        try {
            if (objectName != null) {
                Object currentCpuUsage = mbeanServer.getAttribute(objectName, "ProcessCpuLoad");
                if (currentCpuUsage instanceof Double) {
                    double usage = (Double) currentCpuUsage;
                    if (usage >= 0) {
                        // 转换为百分比
                        usage = usage * 100;
                        
                        // 如果需要标准化，除以CPU核心数
                        if (normalized) {
                            int processors = getAvailableProcessors();
                            if (processors > 0) {
                                usage = usage / processors;
                            }
                        }
                        
                        // 保留2位小数
                        BigDecimal result = new BigDecimal(usage)
                            .setScale(2, RoundingMode.HALF_UP);
                        cpuUsage = result.doubleValue();
                        return cpuUsage;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Failed to get CPU usage via MBean", e);
        }
        return cpuUsage;
    }

    /**
     * 获取系统整体CPU利用率
     *
     * @param normalized 是否将结果标准化为单核CPU使用率（默认为true）
     * @return 系统CPU利用率百分比，范围0-100，保留2位小数。如果normalized=false，多核心系统可能返回>100%的值
     */
    public double getSystemCpuUsage(boolean normalized) {
        try {
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = 
                    (com.sun.management.OperatingSystemMXBean) osBean;
                double systemCpuUsage = sunOsBean.getSystemCpuLoad();
                
                if (systemCpuUsage >= 0) {
                    // 转换为百分比
                    systemCpuUsage = systemCpuUsage * 100;
                    
                    // 如果需要标准化，除以CPU核心数
                    if (normalized) {
                        int processors = getAvailableProcessors();
                        if (processors > 0) {
                            systemCpuUsage = systemCpuUsage / processors;
                        }
                    }
                    
                    // 保留2位小数
                    BigDecimal result = new BigDecimal(systemCpuUsage)
                        .setScale(2, RoundingMode.HALF_UP);
                    log.debug("System CPU usage: {}%{}", result.doubleValue(),
                              normalized ? " (normalized by core count)" : "");
                    return result.doubleValue();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to get system CPU usage", e);
        }
        return 0.0;
    }

    /**
     * 获取系统整体CPU利用率（标准化后的结果）
     *
     * @return 标准化的系统CPU利用率百分比，范围0-100，保留2位小数
     */
    public double getSystemCpuUsage() {
        return getSystemCpuUsage(true);
    }

    /**
     * 获取CPU核心数
     *
     * @return CPU核心数
     */
    public int getAvailableProcessors() {
        return osBean.getAvailableProcessors();
    }

    /**
     * 获取系统平均负载
     *
     * @return 系统平均负载，如果不可用返回-1
     */
    public double getSystemLoadAverage() {
        return osBean.getSystemLoadAverage();
    }

    /**
     * 获取CPU监控信息摘要
     *
     * @param normalized 是否将CPU使用率标准化为单核使用率
     * @return CPU监控信息字符串
     */
    public String getCpuMonitorSummary(boolean normalized) {
        double processCpu = getCurrentProcessCpuUsage(normalized);
        double systemCpu = getSystemCpuUsage(normalized);
        int processors = getAvailableProcessors();
        double loadAverage = getSystemLoadAverage();
        
        return String.format("CPU监控 - 进程CPU: %.2f%%, 系统CPU: %.2f%%, CPU核心数: %d, 系统负载: %.2f%s",
            processCpu, systemCpu, processors, loadAverage, 
            normalized ? " (已按核心数标准化)" : "");
    }
    
    /**
     * 获取CPU监控信息摘要（使用标准化CPU使用率）
     *
     * @return CPU监控信息字符串
     */
    public String getCpuMonitorSummary() {
        return getCpuMonitorSummary(true);
    }

    /**
     * 检查当前进程CPU使用率是否超过阈值
     *
     * @param threshold 阈值百分比 (0-100)
     * @param normalized 是否将CPU使用率标准化为单核使用率
     * @return true表示超过阈值
     */
    public boolean isCpuUsageExceedsThreshold(double threshold, boolean normalized) {
        if (threshold < 0 || threshold > 100) {
            throw new IllegalArgumentException("threshold must be between 0 and 100");
        }
        
        double currentUsage = getCurrentProcessCpuUsage(normalized);
        boolean exceeds = currentUsage > threshold;
        
        if (exceeds) {
            log.warn("Process CPU usage {}%{} exceeds threshold {}%", 
                    currentUsage, 
                    normalized ? " (normalized by core count)" : "",
                    threshold);
        }
        
        return exceeds;
    }
    
    /**
     * 检查当前进程CPU使用率是否超过阈值（使用标准化CPU使用率）
     *
     * @param threshold 阈值百分比 (0-100)
     * @return true表示超过阈值
     */
    public boolean isCpuUsageExceedsThreshold(double threshold) {
        return isCpuUsageExceedsThreshold(threshold, true);
    }
}
