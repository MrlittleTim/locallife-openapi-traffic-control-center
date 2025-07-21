package com.kuaishou.locallife.openapi.traffic.center.component.circuit;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 熔断器
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Slf4j
@Component
public class CircuitBreaker {

    // 配置参数
    private volatile int failureThreshold = 5;           // 失败阈值
    private volatile int successThreshold = 3;           // 成功阈值（半开状态下）
    private volatile long timeoutMillis = 60000;         // 超时时间（毫秒）
    private volatile int maxFailureRate = 50;            // 最大失败率（百分比）
    private volatile int minRequestVolume = 10;          // 最小请求量

    // 状态管理
    private final AtomicReference<CircuitState> state = new AtomicReference<>(CircuitState.CLOSED);
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final AtomicLong lastFailureTime = new AtomicLong(0);

    /**
     * 熔断器状态枚举
     */
    public enum CircuitState {
        CLOSED,     // 关闭状态（正常）
        OPEN,       // 开启状态（熔断）
        HALF_OPEN   // 半开状态（测试）
    }

    /**
     * 检查是否允许请求通过
     */
    public boolean allowRequest() {
        CircuitState currentState = state.get();

        switch (currentState) {
            case CLOSED:
                return true;

            case OPEN:
                // 检查是否到了重试时间
                if (System.currentTimeMillis() - lastFailureTime.get() > timeoutMillis) {
                    // 尝试转换到半开状态
                    if (state.compareAndSet(CircuitState.OPEN, CircuitState.HALF_OPEN)) {
                        log.info("Circuit breaker transitioning from OPEN to HALF_OPEN");
                        resetCounters();
                        return true;
                    }
                }
                return false;

            case HALF_OPEN:
                // 半开状态下允许少量请求通过
                return successCount.get() < successThreshold;

            default:
                return true;
        }
    }

    /**
     * 记录成功调用
     */
    public void recordSuccess() {
        resetFailureCount();
        int requests = requestCount.incrementAndGet();

        CircuitState currentState = state.get();
        if (currentState == CircuitState.HALF_OPEN) {
            int successes = successCount.incrementAndGet();
            if (successes >= successThreshold) {
                // 转换到关闭状态
                if (state.compareAndSet(CircuitState.HALF_OPEN, CircuitState.CLOSED)) {
                    log.info("Circuit breaker recovered: HALF_OPEN -> CLOSED");
                    resetCounters();
                }
            }
        }

        log.debug("Circuit breaker recorded success: requests={}, state={}", requests, currentState);
    }

    /**
     * 记录失败调用
     */
    public void recordFailure() {
        int failures = failureCount.incrementAndGet();
        int requests = requestCount.incrementAndGet();
        lastFailureTime.set(System.currentTimeMillis());

        CircuitState currentState = state.get();

        if (currentState == CircuitState.HALF_OPEN) {
            // 半开状态下的失败直接转为开启状态
            if (state.compareAndSet(CircuitState.HALF_OPEN, CircuitState.OPEN)) {
                log.warn("Circuit breaker opened due to failure in HALF_OPEN state");
            }
        } else if (currentState == CircuitState.CLOSED) {
            // 检查是否需要开启熔断器
            if (shouldOpen(failures, requests)) {
                if (state.compareAndSet(CircuitState.CLOSED, CircuitState.OPEN)) {
                    log.warn("Circuit breaker opened: failures={}, requests={}, failureRate={}%",
                            failures, requests, getFailureRate());
                }
            }
        }

        log.debug("Circuit breaker recorded failure: failures={}, requests={}, state={}",
                failures, requests, currentState);
    }

    /**
     * 记录超时
     */
    public void recordTimeout() {
        recordFailure(); // 超时也当作失败处理
        log.debug("Circuit breaker recorded timeout");
    }

    /**
     * 判断是否应该开启熔断器
     */
    private boolean shouldOpen(int failures, int requests) {
        // 请求量不足时不熔断
        if (requests < minRequestVolume) {
            return false;
        }

        // 失败次数超过阈值
        if (failures >= failureThreshold) {
            return true;
        }

        // 失败率超过阈值
        int failureRate = (failures * 100) / requests;
        return failureRate >= maxFailureRate;
    }

    /**
     * 获取当前失败率
     */
    public int getFailureRate() {
        int requests = requestCount.get();
        if (requests == 0) {
            return 0;
        }
        return (failureCount.get() * 100) / requests;
    }

    /**
     * 重置失败计数
     */
    private void resetFailureCount() {
        failureCount.set(0);
    }

    /**
     * 重置所有计数器
     */
    private void resetCounters() {
        failureCount.set(0);
        successCount.set(0);
        requestCount.set(0);
    }

    /**
     * 获取当前状态
     */
    public CircuitState getState() {
        return state.get();
    }

    /**
     * 获取失败次数
     */
    public int getFailureCount() {
        return failureCount.get();
    }

    /**
     * 获取成功次数
     */
    public int getSuccessCount() {
        return successCount.get();
    }

    /**
     * 获取总请求次数
     */
    public int getRequestCount() {
        return requestCount.get();
    }

    /**
     * 手动重置熔断器
     */
    public void reset() {
        state.set(CircuitState.CLOSED);
        resetCounters();
        lastFailureTime.set(0);
        log.info("Circuit breaker manually reset");
    }

    /**
     * 手动开启熔断器
     */
    public void forceOpen() {
        state.set(CircuitState.OPEN);
        lastFailureTime.set(System.currentTimeMillis());
        log.info("Circuit breaker manually opened");
    }

    /**
     * 获取熔断器统计信息
     */
    public CircuitBreakerStats getStats() {
        CircuitBreakerStats stats = new CircuitBreakerStats();
        stats.setState(state.get());
        stats.setFailureCount(failureCount.get());
        stats.setSuccessCount(successCount.get());
        stats.setRequestCount(requestCount.get());
        stats.setFailureRate(getFailureRate());
        stats.setLastFailureTime(lastFailureTime.get());
        return stats;
    }

    /**
     * 熔断器统计信息
     */
    @lombok.Data
    public static class CircuitBreakerStats {
        private CircuitState state;
        private int failureCount;
        private int successCount;
        private int requestCount;
        private int failureRate;
        private long lastFailureTime;

        public String getLastFailureTimeFormatted() {
            if (lastFailureTime == 0) {
                return "Never";
            }
            return LocalDateTime.now().minusSeconds((System.currentTimeMillis() - lastFailureTime) / 1000).toString();
        }
    }
}
