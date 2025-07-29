package com.kuaishou.locallife.openapi.traffic.center.component.monitor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * CPU监控任务测试类
 * 
 * @author system
 */
@ExtendWith(MockitoExtension.class)
class CpuMonitorTaskTest {

    @Mock
    private CpuUtilizationMonitor cpuMonitor;

    @InjectMocks
    private CpuMonitorTask cpuMonitorTask;

    @Test
    void testMonitorCpuUsage() {
        // 模拟CPU监控数据
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(25.5);
        when(cpuMonitor.getSystemCpuUsage()).thenReturn(65.8);
        when(cpuMonitor.getAvailableProcessors()).thenReturn(8);
        when(cpuMonitor.getSystemLoadAverage()).thenReturn(2.34);

        // 执行监控
        cpuMonitorTask.monitorCpuUsage();

        // 验证方法调用
        verify(cpuMonitor, times(1)).getCurrentProcessCpuUsage();
        verify(cpuMonitor, times(1)).getSystemCpuUsage();
        verify(cpuMonitor, times(1)).getAvailableProcessors();
        verify(cpuMonitor, times(1)).getSystemLoadAverage();
    }

    @Test
    void testScheduledCpuMonitoring() {
        // 模拟CPU监控数据
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(15.0);
        when(cpuMonitor.getSystemCpuUsage()).thenReturn(45.0);
        when(cpuMonitor.getAvailableProcessors()).thenReturn(4);
        when(cpuMonitor.getSystemLoadAverage()).thenReturn(1.5);

        // 执行定时任务
        cpuMonitorTask.scheduledCpuMonitoring();

        // 验证监控方法被调用
        verify(cpuMonitor, times(1)).getCurrentProcessCpuUsage();
    }

    @Test
    void testPerformManualCheck() {
        // 模拟监控摘要和阈值检查
        when(cpuMonitor.getCpuMonitorSummary()).thenReturn("CPU监控摘要测试");
        when(cpuMonitor.isCpuUsageExceedsThreshold(50.0)).thenReturn(false);
        when(cpuMonitor.isCpuUsageExceedsThreshold(70.0)).thenReturn(false);
        when(cpuMonitor.isCpuUsageExceedsThreshold(90.0)).thenReturn(false);

        // 执行手动检查
        cpuMonitorTask.performManualCheck();

        // 验证方法调用
        verify(cpuMonitor, times(1)).getCpuMonitorSummary();
        verify(cpuMonitor, times(1)).isCpuUsageExceedsThreshold(50.0);
        verify(cpuMonitor, times(1)).isCpuUsageExceedsThreshold(70.0);
        verify(cpuMonitor, times(1)).isCpuUsageExceedsThreshold(90.0);
    }

    @Test
    void testGetCurrentCpuStatus() {
        // 测试不同CPU使用率情况下的状态
        
        // 正常状态 (< 30%)
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(25.0);
        when(cpuMonitor.getSystemCpuUsage()).thenReturn(40.0);
        String status = cpuMonitorTask.getCurrentCpuStatus();
        assertTrue(status.contains("正常"));
        assertTrue(status.contains("25.00"));
        
        // 中等状态 (30-70%)
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(50.0);
        status = cpuMonitorTask.getCurrentCpuStatus();
        assertTrue(status.contains("中等"));
        
        // 较高状态 (70-90%)
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(80.0);
        status = cpuMonitorTask.getCurrentCpuStatus();
        assertTrue(status.contains("较高"));
        
        // 过高状态 (>= 90%)
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(95.0);
        status = cpuMonitorTask.getCurrentCpuStatus();
        assertTrue(status.contains("过高"));
    }

    @Test
    void testCpuUtilizationDataStructure() {
        // 测试CPU使用率数据结构
        long timestamp = System.currentTimeMillis();
        double cpuUsage = 45.67;
        
        CpuMonitorTask.CpuUtilization utilization = CpuMonitorTask.CpuUtilization.builder()
                .timestamp(timestamp)
                .processCpuUsage(cpuUsage)
                .build();
        
        assertEquals(timestamp, utilization.getTimestamp());
        assertEquals(cpuUsage, utilization.getProcessCpuUsage());
    }

    @Test
    void testDataManagement() {
        // 模拟监控数据
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenReturn(30.0);
        when(cpuMonitor.getSystemCpuUsage()).thenReturn(50.0);
        when(cpuMonitor.getAvailableProcessors()).thenReturn(4);
        when(cpuMonitor.getSystemLoadAverage()).thenReturn(2.0);

        // 执行多次监控以测试数据管理
        for (int i = 0; i < 10; i++) {
            cpuMonitorTask.monitorCpuUsage();
        }

        // 验证数据被正确收集
        // 注意：实际测试中可能需要使用反射或提供getter方法来访问私有字段
        // 这里主要验证方法执行不会抛出异常
        assertDoesNotThrow(() -> cpuMonitorTask.scheduledCpuMonitoring());
    }

    @Test
    void testExceptionHandling() {
        // 模拟监控过程中的异常
        when(cpuMonitor.getCurrentProcessCpuUsage()).thenThrow(new RuntimeException("测试异常"));

        // 执行监控，应该能够处理异常而不崩溃
        assertDoesNotThrow(() -> cpuMonitorTask.monitorCpuUsage());
        assertDoesNotThrow(() -> cpuMonitorTask.scheduledCpuMonitoring());
    }
}
