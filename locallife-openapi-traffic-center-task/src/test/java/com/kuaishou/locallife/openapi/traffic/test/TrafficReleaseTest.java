package com.kuaishou.locallife.openapi.traffic.test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;

import com.google.common.base.Stopwatch;
import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseMetric;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.monitor.CpuUtilizationMonitor;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import com.kuaishou.locallife.openapi.traffic.center.component.service.impl.TrafficReleaseServiceFactory;

import lombok.extern.slf4j.Slf4j;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
@Slf4j
public class TrafficReleaseTest extends SpringBaseTest {

    private static final int QUEUE_SIZE = 1000;

    @Resource
    private TrafficQueue trafficQueue;
    @Resource
    private TrafficReleaseServiceFactory trafficReleaseServiceFactory;
    @Resource
    private CpuUtilizationMonitor cpuUtilizationMonitor;

    @Test
    public void run() {
        // 执行每个case
        int totalCase = TaskCaseEnum.values().length;
        for (TaskCaseEnum taskCaseEnum : TaskCaseEnum.values()) {
            int caseId = taskCaseEnum.getCaseId();
            trafficQueue.initQueue(QUEUE_SIZE);
            Stopwatch stopwatch = Stopwatch.createStarted();

            // 自行实现该方法，核心的释放逻辑
            doRun(caseId, trafficQueue, trafficReleaseServiceFactory);

            // 收集统计指标
            collectMetrics(stopwatch, caseId, trafficQueue);

            // 清空队列
            trafficQueue.clearQueue();
        }
    }

    /**
     * 该方法只是一个示例，请重新实现该方法！！！
     */
    private void doRun(int caseId, TrafficQueue trafficQueue, TrafficReleaseServiceFactory trafficReleaseServiceFactory) {
        TrafficReleaseService trafficReleaseService = trafficReleaseServiceFactory.getTrafficReleaseService(caseId);
        // 每个case执行前，必须先调用startCase方法
        // 每个case执行前，必须先调用startCase方法
        // 每个case执行前，必须先调用startCase方法
        trafficReleaseService.startCase();
        int pageSize = 100;
        List<TrafficTask> unSuccessTasks = trafficQueue.getUnSuccessTasks(pageSize);
        while (CollectionUtils.isNotEmpty(unSuccessTasks)) {
            unSuccessTasks.forEach(trafficTask -> {
                try {
                    trafficReleaseService.release(trafficTask.getTaskId(), trafficTask, trafficQueue);
                } catch (Exception e) {
                    log.error("release error, caseId: {}, taskId: {}", caseId, trafficTask.getTaskId(), e);
                }
            });

            unSuccessTasks = trafficQueue.getUnSuccessTasks(pageSize);
        }
    }

    private void collectMetrics(Stopwatch stopwatch, int caseId, TrafficQueue trafficQueue) {
        ReleaseMetric releaseMetric = ReleaseMetric.builder().caseId(caseId).build();

        long executeSeconds = stopwatch.elapsed(TimeUnit.SECONDS);
        releaseMetric.setTotalExecuteSecond(executeSeconds);

        releaseMetric.setTotalCount(trafficQueue.getTotalRequestCount());
        releaseMetric.setTotalSuccessCount(trafficQueue.getTotalSuccessCount());
        releaseMetric.setTotalFailCount(trafficQueue.getTotalFailCount());

        releaseMetric.setSuccessRate(1.0 * trafficQueue.getTotalSuccessCount() / trafficQueue.getTotalRequestCount());
        releaseMetric.setFailRate(1 - releaseMetric.getSuccessRate());
        log.info("caseId: {}, totalExecuteSecond: {}秒, totalCount: {}, totalSuccessCount: {}, totalFailCount: {}, " +
                        "successRate: {}, failRate: {}",
                caseId, executeSeconds, releaseMetric.getTotalCount(),
                releaseMetric.getTotalSuccessCount(), releaseMetric.getTotalFailCount(),
                releaseMetric.getSuccessRate(), releaseMetric.getFailRate());
    }


}
