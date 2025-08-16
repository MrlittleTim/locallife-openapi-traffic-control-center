package com.kuaishou.locallife.openapi.traffic.test;

import com.google.common.base.Stopwatch;
import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.metrics.ReleaseMetricsCollector;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import com.kuaishou.locallife.openapi.traffic.center.component.service.impl.TrafficReleaseServiceFactory;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class AdaptiveScenarioSimulationTest extends SpringBaseTest {

    @Resource
    private TrafficQueue trafficQueue;
    @Resource
    private TrafficReleaseServiceFactory trafficReleaseServiceFactory;
    @Resource
    private ReleaseMetricsCollector metrics;

    @Test
    public void runScenarioAndExportCsv() {
        int backlog = Integer.getInteger("backlog.size", 100_000);
        int pageSize = Integer.getInteger("page.size", 1000);
        String csvPath = System.getProperty("metrics.csv", "./build/metrics.csv");

        trafficQueue.clearQueue();
        trafficQueue.initQueue(backlog);

        TrafficReleaseService service = trafficReleaseServiceFactory.getTrafficReleaseService(TaskCaseEnum.ADAPTIVE.getCaseId());
        service.startCase();

        metrics.ensureCsv(csvPath);

        Stopwatch sw = Stopwatch.createStarted();
        long lastCsv = 0;

        List<TrafficTask> tasks = trafficQueue.getUnSuccessTasks(pageSize);
        while (CollectionUtils.isNotEmpty(tasks)) {
            for (TrafficTask t : tasks) {
                try {
                    service.release(t.getTaskId(), t, trafficQueue);
                } catch (Exception e) {
                    log.debug("release error, taskId={}", t.getTaskId());
                }
            }
            long now = System.currentTimeMillis();
            if (now - lastCsv >= 500) {
                metrics.writeSnapshotToCsv(csvPath);
                lastCsv = now;
            }
            tasks = trafficQueue.getUnSuccessTasks(pageSize);
        }

        metrics.writeSnapshotToCsv(csvPath);
        long seconds = sw.elapsed(TimeUnit.SECONDS);
        log.info("scenario done in {}s, csv at {}", seconds, csvPath);
    }
}


