package com.kuaishou.locallife.openapi.traffic.center.component.limiter;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Component;

import com.kuaishou.locallife.openapi.traffic.center.component.constants.NumberConstants;

import lombok.extern.slf4j.Slf4j;

/**
 * 流量限流器
 * 使用令牌桶算法实现限流
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Slf4j
@Component
public class RateLimiter {

    private volatile double permitsPerSecond = NumberConstants.DEFAULT_PERMITS_PER_SECOND; // 默认每秒10个请求
    private volatile double maxBurstSeconds = NumberConstants.DEFAULT_MAX_BURST_SECONDS;   // 最大突发时间
    private volatile double storedPermits = NumberConstants.INITIAL_STORED_PERMITS;     // 当前存储的令牌数
    private volatile double maxPermits;               // 最大令牌数

    private final AtomicLong nextFreeTicketMicros = new AtomicLong(0L);
    private final AtomicReference<Object> mutex = new AtomicReference<>(new Object());

    public RateLimiter() {
        this(NumberConstants.DEFAULT_PERMITS_PER_SECOND);
    }

    public RateLimiter(double permitsPerSecond) {
        setRate(permitsPerSecond);
    }

    /**
     * 设置限流速率
     */
    public void setRate(double permitsPerSecond) {
        if (permitsPerSecond <= NumberConstants.ZERO_DOUBLE) {
            throw new IllegalArgumentException("Rate must be positive");
        }

        synchronized (mutex.get()) {
            this.permitsPerSecond = permitsPerSecond;
            this.maxPermits = maxBurstSeconds * permitsPerSecond;
            this.storedPermits = Math.min(storedPermits, maxPermits);
        }

        log.info("Rate limiter updated: permitsPerSecond={}, maxPermits={}",
                permitsPerSecond, maxPermits);
    }

    /**
     * 获取当前限流速率
     */
    public double getRate() {
        return permitsPerSecond;
    }

    /**
     * 尝试获取许可（非阻塞）
     */
    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    /**
     * 尝试获取指定数量的许可（非阻塞）
     */
    public boolean tryAcquire(int permits) {
        if (permits <= 0) {
            throw new IllegalArgumentException("Permits must be positive");
        }

        synchronized (mutex.get()) {
            long nowMicros = System.nanoTime() / NumberConstants.NANOS_TO_MICROS;

            if (nextFreeTicketMicros.get() <= nowMicros) {
                resync(nowMicros);

                if (storedPermits >= permits) {
                    storedPermits -= permits;
                    log.debug("Acquired {} permits, remaining stored permits: {}",
                            permits, storedPermits);
                    return true;
                }
            }

            log.debug("Failed to acquire {} permits, stored permits: {}, nextFreeTicket: {}",
                    permits, storedPermits, nextFreeTicketMicros.get());
            return false;
        }
    }

    /**
     * 获取许可（阻塞直到获取成功）
     */
    public void acquire() {
        acquire(1);
    }

    /**
     * 获取指定数量的许可（阻塞直到获取成功）
     */
    public void acquire(int permits) {
        long waitTime = reserveEarliestAvailable(permits);
        if (waitTime > 0) {
            try {
                Thread.sleep(waitTime / NumberConstants.NANOS_TO_MICROS); // 转换为毫秒
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 预约最早可用的许可
     */
    private long reserveEarliestAvailable(int permits) {
        synchronized (mutex.get()) {
            long nowMicros = System.nanoTime() / NumberConstants.NANOS_TO_MICROS;
            long returnValue = nextFreeTicketMicros.get();

            resync(nowMicros);

            long freshPermits = Math.min(permits, (long) storedPermits);
            long waitMicros = ((long) (permits - freshPermits)) * NumberConstants.MICROS_TO_SECONDS_LONG / (long) permitsPerSecond;

            nextFreeTicketMicros.set(Math.max(nextFreeTicketMicros.get() + waitMicros, nowMicros));
            storedPermits -= freshPermits;

            return Math.max(returnValue - nowMicros, 0L);
        }
    }

    /**
     * 重新同步令牌桶状态
     */
    private void resync(long nowMicros) {
        if (nowMicros > nextFreeTicketMicros.get()) {
            long newPermits = (long) ((nowMicros - nextFreeTicketMicros.get()) * permitsPerSecond / NumberConstants.MICROS_TO_SECONDS_DOUBLE);
            storedPermits = Math.min(maxPermits, storedPermits + newPermits);
            nextFreeTicketMicros.set(nowMicros);
        }
    }

    /**
     * 获取当前可用的许可数
     */
    public double getAvailablePermits() {
        synchronized (mutex.get()) {
            resync(System.nanoTime() / NumberConstants.NANOS_TO_MICROS);
            return storedPermits;
        }
    }

    /**
     * 动态调整限流速率（基于系统负载）
     */
    public void adjustRate(int systemLoad) {
        double newRate;
        if (systemLoad >= NumberConstants.VERY_HIGH_LOAD_THRESHOLD) {
            newRate = permitsPerSecond * NumberConstants.VERY_HIGH_LOAD_RATE_FACTOR; // 高负载时减少50%
        } else if (systemLoad >= NumberConstants.SYSTEM_HIGH_LOAD_THRESHOLD) {
            newRate = permitsPerSecond * NumberConstants.HIGH_LOAD_RATE_FACTOR; // 中高负载时减少30%
        } else if (systemLoad >= NumberConstants.MEDIUM_LOAD_THRESHOLD) {
            newRate = permitsPerSecond * NumberConstants.MEDIUM_LOAD_RATE_FACTOR; // 中等负载时减少20%
        } else if (systemLoad <= NumberConstants.VERY_LOW_LOAD_THRESHOLD) {
            newRate = permitsPerSecond * NumberConstants.LOW_LOAD_RATE_FACTOR; // 低负载时增加20%
        } else {
            return; // 正常负载，不调整
        }

        // 确保速率在合理范围内
        newRate = Math.max(NumberConstants.MIN_RATE_LIMIT, Math.min(NumberConstants.MAX_RATE_LIMIT, newRate));

        if (Math.abs(newRate - permitsPerSecond) > NumberConstants.RATE_CHANGE_THRESHOLD) {
            setRate(newRate);
            log.info("Rate adjusted based on system load: systemLoad={}%, newRate={}",
                    systemLoad, newRate);
        }
    }
}
