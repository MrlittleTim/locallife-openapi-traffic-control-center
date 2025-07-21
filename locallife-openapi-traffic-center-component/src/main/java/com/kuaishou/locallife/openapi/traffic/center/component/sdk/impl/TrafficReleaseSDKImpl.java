package com.kuaishou.locallife.openapi.traffic.center.component.sdk.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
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
    private volatile boolean running = false;

    @PostConstruct
    public void init() {
        scheduler = Executors.newScheduledThreadPool(NumberConstants.TRAFFIC_RELEASE_THREAD_POOL_SIZE, r -> {
            Thread t = new Thread(r, "TrafficReleaseWorker");
            t.setDaemon(true);
            return t;
        });

        startTrafficReleaseWorker();
        startSystemMonitorWorker();

        // 初始化一些测试数据
        initTestData();

        log.info("TrafficReleaseSDK initialized successfully");
    }

    @PreDestroy
    public void destroy() {
        running = false;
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
     * 启动流量释放工作线程
     */
    private void startTrafficReleaseWorker() {
        running = true;
        scheduler.execute(() -> {
            while (running) {
                try {
                    processTrafficRelease();
                    Thread.sleep(NumberConstants.TRAFFIC_RELEASE_INTERVAL_MILLIS); // 100ms间隔
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("Error in traffic release worker", e);
                }
            }
        });
    }

    /**
     * 启动系统监控工作线程
     */
    private void startSystemMonitorWorker() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int systemLoad = systemMonitor.getSystemLoad();
                rateLimiter.adjustRate(systemLoad);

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
     * 处理流量释放
     */
    private void processTrafficRelease() {
        if (!circuitBreaker.allowRequest()) {
            log.debug("Circuit breaker is open, skipping traffic release");
            return;
        }

        if (!rateLimiter.tryAcquire()) {
            log.debug("Rate limiter rejected request");
            return;
        }

        TrafficTask task = trafficQueue.pollTask();
        if (task != null) {
            processTask(task);
        }
    }

    /**
     * 处理单个任务
     */
    private void processTask(TrafficTask task) {
        long startTime = System.currentTimeMillis();

        try {
            // 模拟流量释放处理
            boolean success = simulateTrafficRelease(task);
            long duration = System.currentTimeMillis() - startTime;

            if (success) {
                circuitBreaker.recordSuccess();
                trafficQueue.completeTask(task.getTaskId(), true);
                log.info("Traffic released successfully: taskId={}, duration={}ms",
                        task.getTaskId(), duration);
            } else {
                circuitBreaker.recordFailure();
                trafficQueue.completeTask(task.getTaskId(), false);
                log.warn("Traffic release failed: taskId={}, duration={}ms",
                        task.getTaskId(), duration);
            }

        } catch (Exception e) {
            circuitBreaker.recordFailure();
            trafficQueue.completeTask(task.getTaskId(), false);
            log.error("Error processing task: taskId=" + task.getTaskId(), e);
        }
    }

    /**
     * 模拟流量释放处理
     */
    private boolean simulateTrafficRelease(TrafficTask task) {
        try {
            // 模拟处理时间
            Thread.sleep(NumberConstants.SIMULATE_BASE_PROCESSING_TIME_MILLIS
                    + (int) (Math.random() * NumberConstants.SIMULATE_RANDOM_TIME_RANGE_MILLIS));

            // 模拟成功率（90%成功率）
            return Math.random() > NumberConstants.SIMULATE_SUCCESS_RATE_THRESHOLD;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 初始化测试数据
     */
    private void initTestData() {
        List<TrafficTask> tasks = new ArrayList<>();
        for (int i = NumberConstants.START_VALUE; i <= NumberConstants.TEST_TASK_COUNT; i++) {
            TrafficTask task = new TrafficTask((long) i, i % NumberConstants.PRIORITY_MODULUS,
                    (i - NumberConstants.START_VALUE) / NumberConstants.CASE_DIVISOR + NumberConstants.START_VALUE);
            task.setTaskData("Test task data " + i);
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
            stats.setCurCaseId(trafficQueue.getCurrentCaseId());
            stats.setPreCaseId(trafficQueue.getPreviousCaseId());
            stats.setNextCaseId(trafficQueue.getNextCaseId());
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
    public ReleaseResult releaseTraffic(Long taskId) {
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

            // 执行异步释放
            CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // 模拟流量释放处理
                    // TODO 这里是否需要改成固定时间释放？？？
                    Thread.sleep(NumberConstants.ASYNC_RELEASE_BASE_TIME_MILLIS
                            + (int) (Math.random() * NumberConstants.SIMULATE_RELEASE_RANDOM_TIME_RANGE_MILLIS));
                    // TODO 这里的80%成功率是否改成按taskId取80%成功率？？？
                    return Math.random() > NumberConstants.ASYNC_RELEASE_SUCCESS_RATE_THRESHOLD; // 80%成功率
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            });

            // 等待结果（超时5秒）
            boolean success = future.get(NumberConstants.TRAFFIC_RELEASE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            long duration = System.currentTimeMillis() - startTime;

            if (success) {
                circuitBreaker.recordSuccess();
                result.setSuccess(true);
                result.setFailureCode(NumberConstants.SUCCESS_CODE); // 成功
                log.info("Traffic released successfully: taskId={}, duration={}ms", taskId, duration);
            } else {
                circuitBreaker.recordFailure();
                result.setSuccess(false);
                result.setFailureCode(NumberConstants.UNKNOWN_ERROR_CODE); // 未知异常
                log.warn("Traffic release failed: taskId={}, duration={}ms", taskId, duration);
            }

            // 设置结果信息
            result.setDuration(duration);
            result.setBacklogCount(trafficQueue.getBacklogCount());
            result.setCurrentRate(rateLimiter.getRate());
            result.setLimitRate(rateLimiter.getRate()); // 当前配置的限流值

            return result;

        } catch (java.util.concurrent.TimeoutException e) {
            circuitBreaker.recordTimeout();
            result.setSuccess(false);
            result.setFailureCode(NumberConstants.TIMEOUT_CODE); // 超时
            result.setDuration(System.currentTimeMillis() - startTime);
            log.error("Traffic release timeout: taskId={}", taskId);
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
        stats.setCurCaseId(NumberConstants.ZERO_INT);
        stats.setPreCaseId(NumberConstants.ZERO_INT);
        stats.setNextCaseId(NumberConstants.ZERO_INT);
        stats.setPendingCaseNum(NumberConstants.ZERO_INT);
        stats.setTaskIds(new ArrayList<>());
        return stats;
    }

    /**
     * 添加任务到队列（用于测试）
     */
    public boolean addTask(Long taskId, int priority, int caseId) {
        TrafficTask task = new TrafficTask(taskId, priority, caseId);
        return trafficQueue.addTask(task);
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
