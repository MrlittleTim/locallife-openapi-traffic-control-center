package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.google.common.util.concurrent.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Service
@Slf4j
public class DynamicRateTrafficReleaseService implements TrafficReleaseService {


    /**
     * 默认限流速率（每秒请求数）
     */
    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

    private static final double MAX_PERMITS_PER_SECOND = 20.0;
    /**
     * 限流器实例 - 每秒允许的请求数
     * 默认设置为每秒5个请求
     */
    private static final RateLimiter rateLimiter = RateLimiter.create(DEFAULT_PERMITS_PER_SECOND);

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);


    @Override
    public void startCase() {
        scheduler.scheduleAtFixedRate(() -> {
            if (getLimitRate() < MAX_PERMITS_PER_SECOND) {
                setRate(getLimitRate() + 1);
            }
        }, 10, 1, TimeUnit.SECONDS);
    }

    @Override
    public ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        // 尝试获取许可证
        if (!tryAcquire()) {
            return ReleaseResult.fail(ErrorCodeEnum.RATE_LIMIT);
        }

        try {
            // 模拟三方请求耗时，默认sleeep 250ms
            TimeUnit.MICROSECONDS.sleep(250);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        log.info("Task {} released successfully", taskId);
        return ReleaseResult.success();
    }

    /**
     * 尝试获取许可证（非阻塞）
     *
     * @return true 如果成功获取许可证，false 如果达到限流阈值
     */
    public boolean tryAcquire() {
        boolean acquired = rateLimiter.tryAcquire();
        if (!acquired) {
            log.warn("Rate limit exceeded, request rejected");
        }
        return acquired;
    }

    @Override
    public double getLimitRate() {
        return rateLimiter.getRate();
    }

    /**
     * 动态调整限流速率
     *
     * @param permitsPerSecond 新的每秒许可证数量
     */
    public void setRate(double permitsPerSecond) {
        if (permitsPerSecond <= 0) {
            throw new IllegalArgumentException("Rate must be positive");
        }
        rateLimiter.setRate(permitsPerSecond);
        log.info("Rate limiter rate updated to: {} permits per second", permitsPerSecond);
    }

    @Override
    public int getCaseId() {
        return TaskCaseEnum.DYNAMIC_RATE.getCaseId();
    }
}
