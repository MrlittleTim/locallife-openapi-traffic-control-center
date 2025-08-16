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
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class AdaptiveReleaseSmokeTest extends SpringBaseTest {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private TrafficQueue trafficQueue;
    @Resource
    private TrafficReleaseServiceFactory trafficReleaseServiceFactory;
    @Resource
    private CpuMonitorTask cpuMonitorTask;

    @Test
    public void runAdaptiveOnly() {
        int backlog = Integer.getInteger("backlog.size", 10_000);
        int pageSize = Integer.getInteger("page.size", 100);

        trafficQueue.initQueue(backlog);

        TrafficReleaseService service = trafficReleaseServiceFactory.getTrafficReleaseService(TaskCaseEnum.ADAPTIVE.getCaseId());
        service.startCase();

        Stopwatch sw = Stopwatch.createStarted();
        long start = System.currentTimeMillis();

        List<TrafficTask> tasks = trafficQueue.getUnSuccessTasks(pageSize);
        while (CollectionUtils.isNotEmpty(tasks)) {
            for (TrafficTask t : tasks) {
                try {
                    service.release(t.getTaskId(), t, trafficQueue);
                } catch (Exception e) {
                    log.error("adaptive release error, taskId={}", t.getTaskId(), e);
                }
            }
            tasks = trafficQueue.getUnSuccessTasks(pageSize);
        }

        long end = System.currentTimeMillis();
        long seconds = sw.elapsed(TimeUnit.SECONDS);

        ReleaseMetric metric = ReleaseMetric.builder()
                .caseId(TaskCaseEnum.ADAPTIVE.getCaseId())
                .startTime(start)
                .endTime(end)
                .totalExecuteSecond(seconds)
                .totalCount(trafficQueue.getTotalRequestCount())
                .totalSuccessCount(trafficQueue.getTotalSuccessCount())
                .totalFailCount(trafficQueue.getTotalFailCount())
                .build();

        metric.setSuccessRate(trafficQueue.getTotalRequestCount() == 0 ? 0 :
                1.0 * trafficQueue.getTotalSuccessCount() / trafficQueue.getTotalRequestCount());
        metric.setFailRate(1 - metric.getSuccessRate());

        double maxCpu = MetricHelper.getMaxCpuUtilization(cpuMonitorTask.getCpuUtilizationList(), start, end);
        metric.setMaxCpuUtilization(maxCpu);

        log.info("[ADAPTIVE] start: {}, end: {}, duration: {}s, total: {}, succ: {}, fail: {}, succRate: {}, maxCPU: {}%",
                formatTimestamp(start), formatTimestamp(end), seconds, metric.getTotalCount(),
                metric.getTotalSuccessCount(), metric.getTotalFailCount(), metric.getSuccessRate(), metric.getMaxCpuUtilization());
    }

    private String formatTimestamp(long timestamp) {
        LocalDateTime dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
        return dt.format(DATE_TIME_FORMATTER);
    }
}


