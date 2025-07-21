package com.kuaishou.locallife.openapi.traffic.center.component.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * 创建流量控制系统的配置类，用于统一管理各个组件的配置参数
 * * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "traffic.control")
public class TrafficControlConfig {

    /**
     * 限流器配置
     */
    private RateLimiterConfig rateLimiter = new RateLimiterConfig();

    /**
     * 熔断器配置
     */
    private CircuitBreakerConfig circuitBreaker = new CircuitBreakerConfig();

    /**
     * 队列配置
     */
    private QueueConfig queue = new QueueConfig();

    /**
     * 系统监控配置
     */
    private MonitorConfig monitor = new MonitorConfig();

    @Data
    public static class RateLimiterConfig {
        /**
         * 默认每秒允许的请求数
         */
        private double defaultPermitsPerSecond = 10.0;

        /**
         * 最大突发时间（秒）
         */
        private double maxBurstSeconds = 1.0;

        /**
         * 最小限流速率
         */
        private double minRate = 1.0;

        /**
         * 最大限流速率
         */
        private double maxRate = 100.0;

        /**
         * 是否启用动态调整
         */
        private boolean enableDynamicAdjustment = true;
    }

    @Data
    public static class CircuitBreakerConfig {
        /**
         * 失败阈值
         */
        private int failureThreshold = 5;

        /**
         * 成功阈值（半开状态下）
         */
        private int successThreshold = 3;

        /**
         * 超时时间（毫秒）
         */
        private long timeoutMillis = 60000;

        /**
         * 最大失败率（百分比）
         */
        private int maxFailureRate = 50;

        /**
         * 最小请求量
         */
        private int minRequestVolume = 10;

        /**
         * 是否启用熔断器
         */
        private boolean enabled = true;
    }

    @Data
    public static class QueueConfig {
        /**
         * 队列最大容量
         */
        private int maxCapacity = 10000;

        /**
         * 默认任务优先级
         */
        private int defaultPriority = 5;

        /**
         * 最大重试次数
         */
        private int maxRetryCount = 3;

        /**
         * 任务超时时间（秒）
         */
        private long taskTimeoutSeconds = 300;

        /**
         * 是否启用任务持久化
         */
        private boolean enablePersistence = false;
    }

    @Data
    public static class MonitorConfig {
        /**
         * 监控数据更新间隔（秒）
         */
        private int updateIntervalSeconds = 5;

        /**
         * 系统负载阈值配置
         */
        private LoadThreshold loadThreshold = new LoadThreshold();

        /**
         * 是否启用监控
         */
        private boolean enabled = true;
    }

    @Data
    public static class LoadThreshold {
        /**
         * 低负载阈值
         */
        private int lowLoad = 30;

        /**
         * 高负载阈值
         */
        private int highLoad = 70;

        /**
         * 过载阈值
         */
        private int overload = 90;

        /**
         * CPU权重
         */
        private double cpuWeight = 0.6;

        /**
         * 内存权重
         */
        private double memoryWeight = 0.4;
    }
}
