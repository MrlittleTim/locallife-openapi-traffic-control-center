package com.kuaishou.locallife.openapi.traffic.test;

import com.google.common.base.Stopwatch;
import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.component.monitor.CpuUtilizationMonitor;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.impl.TrafficReleaseServiceFactory;
import org.junit.Test;

import javax.annotation.Resource;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
public class TrafficReleaseTest extends SpringBaseTest {

    private static final int QUEUE_SIZE = 100000;

    @Resource
    private TrafficQueue trafficQueue;
    @Resource
    private TrafficReleaseServiceFactory trafficReleaseServiceFactory;
    @Resource
    private CpuUtilizationMonitor cpuUtilizationMonitor;

    @Test
    public void run() {
        // 执行每个case
        for (int i = 0; i < 5; i++) {
            trafficQueue.initQueue(QUEUE_SIZE);
            Stopwatch stopwatch = Stopwatch.createStarted();

            doRun(i, trafficQueue, trafficReleaseServiceFactory);

            // 统计指标
            statisticsMetrics(stopwatch, trafficQueue);

            // 清空队列
            trafficQueue.clearQueue();
        }
    }

    private void doRun(int caseId, TrafficQueue trafficQueue, TrafficReleaseServiceFactory trafficReleaseServiceFactory) {

    }

    private void statisticsMetrics(Stopwatch stopwatch, TrafficQueue trafficQueue) {

    }


}
