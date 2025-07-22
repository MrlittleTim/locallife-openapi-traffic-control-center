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
    public static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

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
    public static final double MAX_RATE_LIMIT = 1000.0; // 增加最大限制以支持高QPS测试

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
    public static final int SYSTEM_MONITOR_INTERVAL_SECONDS = 1; // 改为1秒间隔以支持更精确的测试

    /**
     * 异步流量释放基础处理时间（毫秒）
     */
    public static final int ASYNC_RELEASE_BASE_TIME_MILLIS = 200; // 减少处理时间以支持高QPS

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

    // 测试场景相关常量

    /**
     * SC-01 恒定QPS值
     */
    public static final double SC_01_CONSTANT_QPS = 5.0;

    /**
     * SC-01 执行时长（秒）
     */
    public static final int SC_01_DURATION_SECONDS = 60;

    /**
     * SC-01 速率波动容忍度（百分比）
     */
    public static final double SC_01_RATE_TOLERANCE = 0.1; // 10%

    /**
     * SC-02 初始QPS值
     */
    public static final double SC_02_INITIAL_QPS = 5.0;

    /**
     * SC-02 提升后QPS值
     */
    public static final double SC_02_UPGRADED_QPS = 20.0;

    /**
     * SC-02 速率切换延迟（秒）
     */
    public static final int SC_02_RATE_CHANGE_DELAY_SECONDS = 10;

    /**
     * SC-02 速率切换容忍延迟（秒）
     */
    public static final int SC_02_RATE_CHANGE_TOLERANCE_SECONDS = 1;

    /**
     * SC-03 正常QPS值
     */
    public static final double SC_03_NORMAL_QPS = 10.0;

    /**
     * SC-03 服务暂停前运行时间（秒）
     */
    public static final int SC_03_SERVICE_PAUSE_AFTER_SECONDS = 10;

    /**
     * SC-03 服务暂停持续时间（秒）
     */
    public static final int SC_03_SERVICE_PAUSE_DURATION_SECONDS = 5;

    /**
     * SC-03 恢复目标速率达成时间（秒）
     */
    public static final int SC_03_RECOVERY_TARGET_SECONDS = 5;

    /**
     * SC-03 恢复速率达成比例
     */
    public static final double SC_03_RECOVERY_RATE_RATIO = 0.9; // 90%

    /**
     * EX-01 初始QPS值
     */
    public static final double EX_01_INITIAL_QPS = 50.0;

    /**
     * EX-01 过载阈值QPS
     */
    public static final double EX_01_OVERLOAD_THRESHOLD_QPS = 500.0;

    /**
     * EX-01 最大错误率
     */
    public static final double EX_01_MAX_ERROR_RATE = 0.05; // 5%

    /**
     * EX-01 QPS增长速率（每秒增加的QPS）
     */
    public static final double EX_01_QPS_INCREMENT_RATE = 10.0;

    /**
     * EX-02 低QPS值
     */
    public static final double EX_02_LOW_QPS = 5.0;

    /**
     * EX-02 高QPS值
     */
    public static final double EX_02_HIGH_QPS = 20.0;

    /**
     * EX-02 切换间隔（秒）
     */
    public static final int EX_02_SWITCH_INTERVAL_SECONDS = 3;

    /**
     * EX-02 平均吞吐偏差容忍度（百分比）
     */
    public static final double EX_02_THROUGHPUT_DEVIATION_TOLERANCE = 0.15; // 15%

    /**
     * EX-02 低速率成功率
     */
    public static final double EX_02_LOW_RATE_SUCCESS_RATE = 0.95; // 95%

    /**
     * EX-02 高速率成功率
     */
    public static final double EX_02_HIGH_RATE_SUCCESS_RATE = 0.85; // 85%
}
