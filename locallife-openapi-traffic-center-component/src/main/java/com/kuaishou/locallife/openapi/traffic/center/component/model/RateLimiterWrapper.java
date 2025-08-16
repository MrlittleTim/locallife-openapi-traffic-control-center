package com.kuaishou.locallife.openapi.traffic.center.component.model;

import com.google.common.util.concurrent.RateLimiter;

import lombok.extern.slf4j.Slf4j;

/**
 * @author YanCaiHe <yancaihe@kuaishou.com>
 * Created on 2025-07-28 20:46
 */
@Slf4j
public class RateLimiterWrapper {

    /**
     * 默认限流速率（每秒请求数）
     */
    public static final double DEFAULT_PERMITS_PER_SECOND = 10.0;

    private RateLimiter rateLimiter;

    public RateLimiterWrapper(double defaultPermitsPerSecond) {
        this.rateLimiter = RateLimiter.create(defaultPermitsPerSecond);
    }

    public void setRate(double permitsPerSecond) {
        if (permitsPerSecond <= 0) {
            throw new IllegalArgumentException("Rate must be positive");
        }
        rateLimiter.setRate(permitsPerSecond);
        log.info("Rate limiter rate updated to: {} permits per second", permitsPerSecond);
    }

    public boolean tryAcquire() {
        boolean acquired = rateLimiter.tryAcquire();
        if (!acquired) {
            log.debug("Rate limit exceeded, request rejected");
        }
        return acquired;
    }


    public double getLimitRate() {
        return rateLimiter.getRate();
    }
}
