package com.kuaishou.locallife.openapi.traffic.center.component.sdk.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kuaishou.locallife.openapi.traffic.center.client.sdk.TrafficReleaseSDK;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.TrafficStats;
import com.kuaishou.locallife.openapi.traffic.center.component.circuit.CircuitBreaker;
import com.kuaishou.locallife.openapi.traffic.center.component.constants.NumberConstants;
import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.monitor.SystemMonitor;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficTask;

import lombok.extern.slf4j.Slf4j;

/**
 * 流量释放SDK实现类
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Slf4j
@Service
public class TrafficReleaseSDKImpl implements TrafficReleaseSDK {

    @Autowired
    private TrafficQueue trafficQueue;

    @Autowired
    private RateLimiter rateLimiter;

    @Autowired
    private SystemMonitor systemMonitor;

    @Autowired
    private CircuitBreaker circuitBreaker;

    private ScheduledExecutorService scheduler;
    private final Random random = new Random();

    @PostConstruct
    public void init() {
        scheduler = Executors.newScheduledThreadPool(NumberConstants.TRAFFIC_RELEASE_THREAD_POOL_SIZE, r -> {
            Thread t = new Thread(r, "TrafficReleaseWorker");
            t.setDaemon(true);
            return t;
        });


        startSystemMonitorWorker();

        // 初始化测试数据
        initTestData();

        log.info("TrafficReleaseSDK initialized successfully");
    }

    @PreDestroy
    public void destroy() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(NumberConstants.THREAD_POOL_SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        log.info("TrafficReleaseSDK destroyed");
    }

    /**
     * 启动系统监控工作线程
     */
    private void startSystemMonitorWorker() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int systemLoad = systemMonitor.getSystemLoad();

                // 系统过载时强制开启熔断器
                if (systemMonitor.isSystemOverloaded()) {
                    log.warn("System overloaded ({}%), forcing circuit breaker open", systemLoad);
                    circuitBreaker.forceOpen();
                }
            } catch (Exception e) {
                log.error("Error in system monitor worker", e);
            }
        }, NumberConstants.SYSTEM_MONITOR_INTERVAL_SECONDS, NumberConstants.SYSTEM_MONITOR_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 初始化测试数据
     */
    private void initTestData() {
        List<TrafficTask> tasks = new ArrayList<>();
        for (int i = NumberConstants.START_VALUE; i <= NumberConstants.TEST_TASK_COUNT; i++) {
            TrafficTask task = new TrafficTask((long) i, i % NumberConstants.PRIORITY_MODULUS);
            task.setTaskData("Test task data " + i);
            // 分配case ID
            int caseId = ((i - 1) / NumberConstants.CASE_DIVISOR) + 1;
            task.setCaseId(Math.min(caseId, 5)); // 限制在1-5之间
            tasks.add(task);
        }
        trafficQueue.addTasks(tasks);
        log.info("Initialized {} test tasks", tasks.size());
    }

    @Override
    public TrafficStats queryBacklog(int pageSize) {
        try {
            TrafficStats stats = new TrafficStats();

            // 基础队列信息
            stats.setBacklogCount(trafficQueue.getBacklogCount());
            stats.setTaskIds(trafficQueue.getTaskIds(pageSize));

            // Case信息
            stats.setPendingCaseNum(trafficQueue.getPendingCaseCount());

            // 系统性能信息
            stats.setCurrentRate(rateLimiter.getRate());
            stats.setSystemLoad(systemMonitor.getSystemLoad());

            log.debug("Queried backlog: backlogCount={}, currentRate={}, systemLoad={}%",
                    stats.getBacklogCount(), stats.getCurrentRate(), stats.getSystemLoad());

            return stats;

        } catch (Exception e) {
            log.error("Error querying backlog", e);
            return createEmptyStats();
        }
    }

    @Override
    public ReleaseResult releaseTraffic(Long taskId, int caseId) {
        long startTime = System.currentTimeMillis();
        ReleaseResult result = new ReleaseResult();

        try {
            // 检查熔断器状态
            if (!circuitBreaker.allowRequest()) {
                result.setSuccess(false);
                result.setFailureCode(NumberConstants.CIRCUIT_BREAKER_CODE); // 熔断
                result.setDuration(System.currentTimeMillis() - startTime);
                log.warn("Traffic release rejected by circuit breaker: taskId={}", taskId);
                return result;
            }

            // 检查限流器
            if (!rateLimiter.tryAcquire()) {
                result.setSuccess(false);
                result.setFailureCode(NumberConstants.RATE_LIMIT_CODE); // 限流
                result.setDuration(System.currentTimeMillis() - startTime);
                log.warn("Traffic release rejected by rate limiter: taskId={}", taskId);
                return result;
            }

            // 模拟流量释放处理
            Thread.sleep(NumberConstants.ASYNC_RELEASE_BASE_TIME_MILLIS);
            // TODO 这里的80%成功率是否改成按taskId取80%成功率？？？

            long duration = System.currentTimeMillis() - startTime;

            circuitBreaker.recordSuccess();
            result.setSuccess(true);
            result.setFailureCode(NumberConstants.SUCCESS_CODE); // 成功
            log.info("Traffic released successfully: taskId={}, duration={}ms", taskId, duration);

            // 设置结果信息
            result.setDuration(duration);
            result.setBacklogCount(trafficQueue.getBacklogCount());
            result.setCurrentRate(rateLimiter.getRate());
            result.setLimitRate(rateLimiter.getRate()); // 当前配置的限流值

            return result;

        } catch (Exception e) {
            circuitBreaker.recordFailure();
            result.setSuccess(false);
            result.setFailureCode(NumberConstants.UNKNOWN_ERROR_CODE); // 未知异常
            result.setDuration(System.currentTimeMillis() - startTime);
            log.error("Error releasing traffic: taskId=" + taskId, e);
            return result;
        }
    }

    /**
     * 创建空的统计信息
     */
    private TrafficStats createEmptyStats() {
        TrafficStats stats = new TrafficStats();
        stats.setBacklogCount(NumberConstants.ZERO_INT);
        stats.setCurrentRate(NumberConstants.ZERO_DOUBLE);
        stats.setSystemLoad(NumberConstants.ZERO_INT);
        stats.setPendingCaseNum(NumberConstants.ZERO_INT);
        stats.setTaskIds(new ArrayList<>());
        return stats;
    }

    /**
     * 获取队列统计信息（用于监控）
     */
    public TrafficQueue.QueueStats getQueueStats() {
        return trafficQueue.getQueueStats();
    }

    /**
     * 获取熔断器统计信息（用于监控）
     */
    public CircuitBreaker.CircuitBreakerStats getCircuitBreakerStats() {
        return circuitBreaker.getStats();
    }

    /**
     * 获取系统监控信息（用于监控）
     */
    public SystemMonitor.SystemMetrics getSystemMetrics() {
        return systemMonitor.getCurrentMetrics();
    }
}
