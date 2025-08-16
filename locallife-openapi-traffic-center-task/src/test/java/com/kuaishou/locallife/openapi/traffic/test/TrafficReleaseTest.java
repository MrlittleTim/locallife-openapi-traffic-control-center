package com.kuaishou.locallife.openapi.traffic.test;

import com.google.common.base.Stopwatch;
import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.component.MetricHelper;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseMetric;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.monitor.CpuMonitorTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import com.kuaishou.locallife.openapi.traffic.center.component.service.impl.TrafficReleaseServiceFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class TrafficReleaseTest extends SpringBaseTest {

    private static final int QUEUE_SIZE = 2000;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private TrafficQueue trafficQueue;
    @Resource
    private TrafficReleaseServiceFactory trafficReleaseServiceFactory;
    @Resource
    private CpuMonitorTask cpuMonitorTask;

    @Test
    public void run() {
        List<ReleaseMetric> metrics = new ArrayList<>();
        // 执行每个case
        for (TaskCaseEnum taskCaseEnum : TaskCaseEnum.values()) {
            int caseId = taskCaseEnum.getCaseId();

            // 预检：跳过未注册的用例（如 UNKNOWN）
            try {
                trafficReleaseServiceFactory.getTrafficReleaseService(caseId);
            } catch (IllegalArgumentException e) {
                log.warn("skip caseId: {}, reason: {}", caseId, e.getMessage());
                continue;
            }
            trafficQueue.initQueue(QUEUE_SIZE);
            Stopwatch stopwatch = Stopwatch.createStarted();
            long startTime = System.currentTimeMillis();

            // 自行实现该方法，核心的释放逻辑
            doRun(caseId, trafficQueue, trafficReleaseServiceFactory);

            // 收集统计指标
            ReleaseMetric releaseMetric = getMetrics(stopwatch, caseId, trafficQueue, startTime);
            metrics.add(releaseMetric);

            // 清空队列
            trafficQueue.clearQueue();
        }

        // 计算最大CPU使用率
        for (ReleaseMetric metric : metrics) {
            double maxCpuUtilization = MetricHelper.getMaxCpuUtilization(cpuMonitorTask.getCpuUtilizationList(),
                    metric.getStartTime(), metric.getEndTime());
            metric.setMaxCpuUtilization(maxCpuUtilization);
            log.info("caseId: {}, maxCpuUtilization: {}", metric.getCaseId(), maxCpuUtilization);
        }


        // 输出每个case的指标
        for (ReleaseMetric metric : metrics) {
            log.info("caseId: {}, caseDesc: {}, startTime: {}, endTime: {}, totalExecuteSecond: {}, totalCount: {}, " +
                            "totalSuccessCount: {}, totalFailCount: {}, " +
                            "successRate: {}, failRate: {}, maxCpuUtilization: {}%",
                    metric.getCaseId(),
                    TaskCaseEnum.of(metric.getCaseId()).getCaseDesc(),
                    formatTimestamp(metric.getStartTime()),
                    formatTimestamp(metric.getEndTime()),
                    metric.getTotalExecuteSecond(),
                    metric.getTotalCount(),
                    metric.getTotalSuccessCount(),
                    metric.getTotalFailCount(),
                    metric.getSuccessRate(),
                    metric.getFailRate(),
                    metric.getMaxCpuUtilization());
        }
    }

    /**
     * 该方法只是一个示例，请重新实现该方法！！！
     */
    private void doRun(int caseId, TrafficQueue trafficQueue, TrafficReleaseServiceFactory trafficReleaseServiceFactory) {
        TrafficReleaseService trafficReleaseService = trafficReleaseServiceFactory.getTrafficReleaseService(caseId);
        // 每个case执行前，必须先调用startCase方法
        trafficReleaseService.startCase();

        final int pageSize = 100;
        while (trafficQueue.getUnSuccessTaskCount() > 0) {
            List<TrafficTask> unSuccessTasks = trafficQueue.getUnSuccessTasks(pageSize);
            if (CollectionUtils.isNotEmpty(unSuccessTasks)) {
                unSuccessTasks.forEach(trafficTask -> {
                    try {
                        trafficReleaseService.release(trafficTask.getTaskId(), trafficTask, trafficQueue);
                    } catch (Exception e) {
                        log.error("release error, caseId: {}, taskId: {}", caseId, trafficTask.getTaskId(), e);
                    }
                });
            }

            // 轻微让步，避免空转，同时给自适应控制器一定的反馈窗口
            try {
                TimeUnit.MILLISECONDS.sleep(10);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private ReleaseMetric getMetrics(Stopwatch stopwatch, int caseId, TrafficQueue trafficQueue, long startTime) {
        long endTime = System.currentTimeMillis();
        ReleaseMetric releaseMetric = ReleaseMetric.builder()
                .caseId(caseId)
                .startTime(startTime)
                .endTime(endTime)
                .build();

        long executeSeconds = stopwatch.elapsed(TimeUnit.SECONDS);
        releaseMetric.setTotalExecuteSecond(executeSeconds);

        releaseMetric.setTotalCount(trafficQueue.getTotalRequestCount());
        releaseMetric.setTotalSuccessCount(trafficQueue.getTotalSuccessCount());
        releaseMetric.setTotalFailCount(trafficQueue.getTotalFailCount());

        releaseMetric.setSuccessRate(1.0 * trafficQueue.getTotalSuccessCount() / trafficQueue.getTotalRequestCount());
        releaseMetric.setFailRate(1 - releaseMetric.getSuccessRate());

        // 格式化时间戳为可读格式
        String startTimeStr = formatTimestamp(startTime);
        String endTimeStr = formatTimestamp(endTime);

        log.info("caseId: {}, 开始时间: {}, 结束时间: {}, totalExecuteSecond: {}秒, totalCount: {}, " +
                        "totalSuccessCount: {}, totalFailCount: {}, successRate: {}, failRate: {}",
                caseId, startTimeStr, endTimeStr, executeSeconds, releaseMetric.getTotalCount(),
                releaseMetric.getTotalSuccessCount(), releaseMetric.getTotalFailCount(),
                releaseMetric.getSuccessRate(), releaseMetric.getFailRate());
        return releaseMetric;
    }

    /**
     * 将timestamp转换为可读时间格式
     */
    private String formatTimestamp(long timestamp) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
        );
        return dateTime.format(DATE_TIME_FORMATTER);
    }
}
