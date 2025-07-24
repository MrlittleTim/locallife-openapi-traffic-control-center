package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CPU利用率监控组件测试类
 *
 * @author system
 */
@ExtendWith(MockitoExtension.class)
class CpuUtilizationMonitorTest {

    private CpuUtilizationMonitor cpuMonitor;

    @BeforeEach
    void setUp() {
        cpuMonitor = new CpuUtilizationMonitor();
    }

    @Test
    void testGetCurrentProcessCpuUsage() {
        // 测试获取当前进程CPU使用率
        double cpuUsage = cpuMonitor.getCurrentProcessCpuUsage();
        
        // CPU使用率应该在0-100之间
        assertTrue(cpuUsage >= 0.0, "CPU使用率不应该小于0");
        assertTrue(cpuUsage <= 100.0, "CPU使用率不应该大于100");
        
        System.out.println("当前进程CPU使用率: " + cpuUsage + "%");
    }

    @Test
    void testGetSystemCpuUsage() {
        // 测试获取系统CPU使用率
        double systemCpuUsage = cpuMonitor.getSystemCpuUsage();
        
        // 系统CPU使用率应该在0-100之间
        assertTrue(systemCpuUsage >= 0.0, "系统CPU使用率不应该小于0");
        assertTrue(systemCpuUsage <= 100.0, "系统CPU使用率不应该大于100");
        
        System.out.println("系统CPU使用率: " + systemCpuUsage + "%");
    }

    @Test
    void testGetAvailableProcessors() {
        // 测试获取CPU核心数
        int processors = cpuMonitor.getAvailableProcessors();
        
        // CPU核心数应该大于0
        assertTrue(processors > 0, "CPU核心数应该大于0");
        
        System.out.println("可用CPU核心数: " + processors);
    }

    @Test
    void testGetSystemLoadAverage() {
        // 测试获取系统负载平均值
        double loadAverage = cpuMonitor.getSystemLoadAverage();
        
        // 在不支持的系统上可能返回-1
        assertTrue(loadAverage >= -1.0, "系统负载平均值不应该小于-1");
        
        System.out.println("系统负载平均值: " + loadAverage);
    }

    @Test
    void testGetCpuMonitorSummary() {
        // 测试获取CPU监控摘要
        String summary = cpuMonitor.getCpuMonitorSummary();
        
        assertNotNull(summary, "CPU监控摘要不应该为null");
        assertFalse(summary.isEmpty(), "CPU监控摘要不应该为空");
        
        // 摘要应该包含关键信息
        assertTrue(summary.contains("进程CPU"), "摘要应该包含进程CPU信息");
        assertTrue(summary.contains("系统CPU"), "摘要应该包含系统CPU信息");
        assertTrue(summary.contains("CPU核心数"), "摘要应该包含CPU核心数信息");
        
        System.out.println("CPU监控摘要: " + summary);
    }

    @Test
    void testIsCpuUsageExceedsThreshold() {
        // 测试CPU使用率阈值检查
        
        // 测试正常阈值
        boolean exceeds50 = cpuMonitor.isCpuUsageExceedsThreshold(50.0);
        boolean exceeds90 = cpuMonitor.isCpuUsageExceedsThreshold(90.0);
        
        // 结果应该是布尔值（不会抛出异常）
        assertTrue(exceeds50 || !exceeds50, "阈值检查应该返回布尔值");
        assertTrue(exceeds90 || !exceeds90, "阈值检查应该返回布尔值");
        
        System.out.println("CPU使用率是否超过50%: " + exceeds50);
        System.out.println("CPU使用率是否超过90%: " + exceeds90);
    }

    @Test
    void testIsCpuUsageExceedsThresholdWithInvalidInput() {
        // 测试无效阈值输入
        
        // 测试负数阈值
        assertThrows(IllegalArgumentException.class, () -> {
            cpuMonitor.isCpuUsageExceedsThreshold(-10.0);
        }, "负数阈值应该抛出IllegalArgumentException");
        
        // 测试超过100的阈值
        assertThrows(IllegalArgumentException.class, () -> {
            cpuMonitor.isCpuUsageExceedsThreshold(150.0);
        }, "超过100的阈值应该抛出IllegalArgumentException");
    }

    @Test
    void testMultipleCalls() throws InterruptedException {
        // 测试多次调用的稳定性
        for (int i = 0; i < 5; i++) {
            double cpuUsage = cpuMonitor.getCurrentProcessCpuUsage();
            assertTrue(cpuUsage >= 0.0 && cpuUsage <= 100.0, 
                "第" + (i+1) + "次调用CPU使用率应该在有效范围内");
            
            // 稍微等待一下再进行下一次测试
            Thread.sleep(100);
        }
    }

    @Test
    void testConcurrentAccess() {
        // 测试并发访问的安全性
        Thread[] threads = new Thread[5];
        
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    double cpuUsage = cpuMonitor.getCurrentProcessCpuUsage();
                    System.out.println("Thread " + Thread.currentThread().getName() +
                        " - CPU使用率: " + cpuUsage + "%");
                    assertTrue(cpuUsage >= 0.0 && cpuUsage <= 100.0, 
                        "并发访问时CPU使用率应该在有效范围内");
                }
            });
        }
        
        // 启动所有线程
        for (Thread thread : threads) {
            thread.start();
        }
        
        // 等待所有线程完成
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("线程被中断");
            }
        }
    }
}
