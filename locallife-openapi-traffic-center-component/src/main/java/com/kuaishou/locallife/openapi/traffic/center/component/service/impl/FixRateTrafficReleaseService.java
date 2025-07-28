package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.google.common.util.concurrent.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.exception.BaseException;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 固定速率流量释放服务
 * 基于 Google Guava RateLimiter 实现的限流器
 *
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Slf4j
@Service
public class FixRateTrafficReleaseService implements TrafficReleaseService {
    /**
     * 默认限流速率（每秒请求数）
     */
    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;
    /**
     * 限流器实例 - 每秒允许的请求数
     * 默认设置为每秒5个请求
     */
    private static final RateLimiter rateLimiter = RateLimiter.create(DEFAULT_PERMITS_PER_SECOND);


    @Override
    public void startCase() {
        setRate(DEFAULT_PERMITS_PER_SECOND);
    }

    @Override
    public ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        try {
            trafficTask.setScheduleTime(LocalDateTime.now());
            trafficTask.setRequestCount(trafficTask.getRequestCount() + 1);
            if (trafficTask.isReleaseResult()) {
                throw new BaseException(ErrorCodeEnum.REPEAT_RELEASE_ERROR);
            }

            // 尝试获取许可证
            if (!tryAcquire()) {
                throw new BaseException(ErrorCodeEnum.RATE_LIMIT);
            }

            // 模拟三方请求耗时，默认sleeep 250ms
            TimeUnit.MICROSECONDS.sleep(250);

            trafficTask.setReleaseResult(true);
            trafficQueue.addSuccessTask(taskId);

            log.info("Task {} released successfully", taskId);
            return ReleaseResult.success();
        } catch (Exception e) {
            log.error("Task {} release failed, error: {}", taskId, e.getMessage());

            trafficTask.setFailCount(trafficTask.getFailCount() + 1);

            if (e instanceof BaseException) {
                return ReleaseResult.fail(ErrorCodeEnum.getByCode(((BaseException) e).getErrorCode()));
            }
            return ReleaseResult.fail(ErrorCodeEnum.UNKNOWN);
        }

    }

    @Override
    public double getLimitRate() {
        return rateLimiter.getRate();
    }

    @Override
    public int getCaseId() {
        return TaskCaseEnum.FIX_RATE.getCaseId();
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

}
