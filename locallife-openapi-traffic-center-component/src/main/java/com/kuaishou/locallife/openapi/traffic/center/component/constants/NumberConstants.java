package com.kuaishou.locallife.openapi.traffic.center.component.constants;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
public class NumberConstants {
    public static final int ONE_HUNDRED = 100;

    // SystemMonitor 相关常量

    /**
     * 系统指标更新间隔（秒）
     */
    public static final int SYSTEM_METRICS_UPDATE_INTERVAL_SECONDS = 5;

    /**
     * 线程池关闭等待时间（秒）
     */
    public static final int THREAD_POOL_SHUTDOWN_TIMEOUT_SECONDS = 5;

    /**
     * 百分比计算上限
     */
    public static final int PERCENTAGE_MAX = 100;

    /**
     * 系统负载计算CPU权重
     */
    public static final double SYSTEM_LOAD_CPU_WEIGHT = 0.6;

    /**
     * 系统负载计算内存权重
     */
    public static final double SYSTEM_LOAD_MEMORY_WEIGHT = 0.4;

    /**
     * 系统过载阈值（百分比）
     */
    public static final int SYSTEM_OVERLOAD_THRESHOLD = 80;

    /**
     * 系统高负载阈值（百分比）
     */
    public static final int SYSTEM_HIGH_LOAD_THRESHOLD = 70;

    /**
     * 系统低负载阈值（百分比）
     */
    public static final int SYSTEM_LOW_LOAD_THRESHOLD = 30;

    /**
     * 内存单位转换基数（字节转KB/MB/GB）
     */
    public static final int MEMORY_UNIT_CONVERSION_BASE = 1024;

    // RateLimiter 相关常量

    /**
     * 默认每秒许可数
     */
    public static final double DEFAULT_PERMITS_PER_SECOND = 10.0;

    /**
     * 默认最大突发时间（秒）
     */
    public static final double DEFAULT_MAX_BURST_SECONDS = 1.0;

    /**
     * 初始存储许可数
     */
    public static final double INITIAL_STORED_PERMITS = 0.0;

    /**
     * 零值常量
     */
    public static final double ZERO_DOUBLE = 0.0;

    /**
     * 单位值常量
     */
    public static final double ONE_DOUBLE = 1.0;

    /**
     * 纳秒到微秒转换系数
     */
    public static final int NANOS_TO_MICROS = 1000;

    /**
     * 微秒到秒转换系数（长整型）
     */
    public static final long MICROS_TO_SECONDS_LONG = 1000000L;

    /**
     * 微秒到秒转换系数（双精度）
     */
    public static final double MICROS_TO_SECONDS_DOUBLE = 1000000.0;

    /**
     * 极高负载阈值（百分比）
     */
    public static final int VERY_HIGH_LOAD_THRESHOLD = 90;

    /**
     * 中等负载阈值（百分比）
     */
    public static final int MEDIUM_LOAD_THRESHOLD = 50;

    /**
     * 极低负载阈值（百分比）
     */
    public static final int VERY_LOW_LOAD_THRESHOLD = 20;

    /**
     * 极高负载时速率调整系数
     */
    public static final double VERY_HIGH_LOAD_RATE_FACTOR = 0.5;

    /**
     * 高负载时速率调整系数
     */
    public static final double HIGH_LOAD_RATE_FACTOR = 0.7;

    /**
     * 中等负载时速率调整系数
     */
    public static final double MEDIUM_LOAD_RATE_FACTOR = 0.8;

    /**
     * 低负载时速率调整系数
     */
    public static final double LOW_LOAD_RATE_FACTOR = 1.2;

    /**
     * 速率变化最小阈值
     */
    public static final double RATE_CHANGE_THRESHOLD = 0.1;

    /**
     * 最小速率限制
     */
    public static final double MIN_RATE_LIMIT = 1.0;

    /**
     * 最大速率限制
     */
    public static final double MAX_RATE_LIMIT = 100.0;

    // TrafficReleaseSDK 相关常量

    /**
     * 流量释放线程池大小
     */
    public static final int TRAFFIC_RELEASE_THREAD_POOL_SIZE = 2;

    /**
     * 流量释放处理间隔（毫秒）
     */
    public static final int TRAFFIC_RELEASE_INTERVAL_MILLIS = 100;

    /**
     * 系统监控工作线程间隔（秒）
     */
    public static final int SYSTEM_MONITOR_INTERVAL_SECONDS = 10;

    /**
     * 模拟处理基础时间（毫秒）
     */
    public static final int SIMULATE_BASE_PROCESSING_TIME_MILLIS = 50;

    /**
     * 模拟处理随机时间范围（毫秒）
     */
    public static final int SIMULATE_RANDOM_TIME_RANGE_MILLIS = 100;

    /**
     * 模拟流量释放随机时间范围（毫秒）
     */
    public static final int SIMULATE_RELEASE_RANDOM_TIME_RANGE_MILLIS = 200;

    /**
     * 异步流量释放基础处理时间（毫秒）
     */
    public static final int ASYNC_RELEASE_BASE_TIME_MILLIS = 100;

    /**
     * 流量释放超时时间（秒）
     */
    public static final int TRAFFIC_RELEASE_TIMEOUT_SECONDS = 5;

    /**
     * 测试任务数量
     */
    public static final int TEST_TASK_COUNT = 2000;

    /**
     * 优先级计算模数
     */
    public static final int PRIORITY_MODULUS = 5;

    /**
     * Case计算除数
     */
    public static final int CASE_DIVISOR = 400;

    /**
     * 起始值常量
     */
    public static final int START_VALUE = 1;

    /**
     * 零值常量（整型）
     */
    public static final int ZERO_INT = 0;

    // 成功率常量

    /**
     * 模拟成功率阈值（90%成功率）
     */
    public static final double SIMULATE_SUCCESS_RATE_THRESHOLD = 0.1;

    /**
     * 异步释放成功率阈值（80%成功率）
     */
    public static final double ASYNC_RELEASE_SUCCESS_RATE_THRESHOLD = 0.2;

    // 响应错误码常量

    /**
     * 成功响应码
     */
    public static final int SUCCESS_CODE = 200;

    /**
     * 限流响应码
     */
    public static final int RATE_LIMIT_CODE = 300;

    /**
     * 熔断响应码
     */
    public static final int CIRCUIT_BREAKER_CODE = 400;

    /**
     * 超时响应码
     */
    public static final int TIMEOUT_CODE = 500;

    /**
     * 未知异常响应码
     */
    public static final int UNKNOWN_ERROR_CODE = 600;
}
