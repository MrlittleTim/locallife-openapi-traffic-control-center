package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.google.common.util.concurrent.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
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
     * 限流器实例 - 每秒允许的请求数
     * 默认设置为每秒5个请求
     */
    private RateLimiter rateLimiter;

    /**
     * 默认限流速率（每秒请求数）
     */
    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

    /**
     * 初始化限流器
     */
    @PostConstruct
    public void initRateLimiter() {
        this.rateLimiter = RateLimiter.create(DEFAULT_PERMITS_PER_SECOND);
        log.info("FixRateTrafficReleaseService initialized with rate: {} permits per second", 
                 DEFAULT_PERMITS_PER_SECOND);
    }

    @Override
    public ReleaseResult release(long taskId) {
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

    @Override
    public double getLimitRate() {
        return getRate();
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

    /**
     * 获取当前限流速率
     * 
     * @return 当前每秒许可证数量
     */
    public double getRate() {
        return rateLimiter.getRate();
    }

}
