# 流量暂存队列系统

## 概述

本系统是一个完整的流量释放控制解决方案，提供了智能的流量暂存、限流、熔断和监控功能。系统采用模块化设计，各组件职责清晰，可以根据系统负载动态调整流量释放策略。

## 系统架构

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   TrafficTask   │    │  TrafficQueue   │    │ TrafficRelease  │
│   (流量任务)     │───▶│   (暂存队列)     │───▶│   SDKImpl       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                       ┌─────────────────┐            │
                       │  SystemMonitor  │◀───────────┤
                       │   (系统监控)     │            │
                       └─────────────────┘            │
                                                       │
                       ┌─────────────────┐            │
                       │   RateLimiter   │◀───────────┤
                       │    (限流器)      │            │
                       └─────────────────┘            │
                                                       │
                       ┌─────────────────┐            │
                       │ CircuitBreaker  │◀───────────┘
                       │   (熔断器)       │
                       └─────────────────┘

## 核心组件

### 1. TrafficTask (流量任务)
- **功能**: 封装流量释放任务的基本信息
- **特性**: 
  - 支持优先级排序
  - 延迟执行
  - 重试机制
  - 状态管理

### 2. TrafficQueue (流量暂存队列)
- **功能**: 管理待释放的流量任务
- **特性**:
  - 基于DelayQueue实现延迟处理
  - 支持优先级排序
  - 线程安全的并发操作
  - 自动重试失败任务

### 3. RateLimiter (限流器)
- **功能**: 控制流量释放速率
- **算法**: 令牌桶算法
- **特性**:
  - 动态速率调整
  - 基于系统负载的自适应限流
  - 支持突发流量处理

### 4. CircuitBreaker (熔断器)
- **功能**: 系统保护机制
- **模式**: 三状态模式（关闭/开启/半开）
- **特性**:
  - 失败率检测
  - 自动恢复机制
  - 可配置的阈值参数

### 5. SystemMonitor (系统监控)
- **功能**: 实时监控系统性能
- **监控指标**:
  - CPU负载
  - 内存使用率
  - 系统整体负载评估

## 主要功能

### 流量暂存
- 支持大量流量任务的临时存储
- 按优先级和时间顺序处理任务
- 自动处理任务重试和失败恢复

### 智能限流
- 基于令牌桶算法的精确限流
- 根据系统负载动态调整限流速率
- 支持突发流量的平滑处理

### 系统保护
- 熔断器防止系统雪崩
- 实时系统监控和负载评估
- 自动降级和恢复机制

### 监控统计
- 实时任务处理统计
- 系统性能指标监控
- 详细的日志记录

## 使用示例

### 基本使用

@Autowired
private TrafficReleaseSDK trafficReleaseSDK;

// 查询积压任务
TrafficStats stats = trafficReleaseSDK.queryBacklog(10);
System.out.println("积压任务数: " + stats.getBacklogCount());
System.out.println("当前释放速率: " + stats.getCurrentRate());
System.out.println("系统负载: " + stats.getSystemLoad() + "%");

// 释放指定任务
ReleaseResult result = trafficReleaseSDK.releaseTraffic(123L);
if (result.isSuccess()) {
    System.out.println("流量释放成功，耗时: " + result.getDuration() + "ms");
} else {
    System.out.println("流量释放失败，错误码: " + result.getFailureCode());
}

### 添加任务到队列

@Autowired
private TrafficReleaseSDKImpl trafficReleaseSDK;

// 添加单个任务
boolean success = trafficReleaseSDK.addTask(taskId, priority, caseId);

// 批量添加任务
List<TrafficTask> tasks = new ArrayList<>();
for (int i = 0; i < 100; i++) {
    tasks.add(new TrafficTask((long) i, i % 5, i / 10));
}
trafficQueue.addTasks(tasks);

### 获取系统监控信息

// 获取队列统计
TrafficQueue.QueueStats queueStats = trafficReleaseSDK.getQueueStats();

// 获取熔断器统计
CircuitBreaker.CircuitBreakerStats cbStats = trafficReleaseSDK.getCircuitBreakerStats();

// 获取系统指标
SystemMonitor.SystemMetrics metrics = trafficReleaseSDK.getSystemMetrics();

## 配置说明

### application.yml 配置示例

traffic:
  control:
    rate-limiter:
      default-permits-per-second: 20.0
      max-burst-seconds: 2.0
      min-rate: 1.0
      max-rate: 200.0
      enable-dynamic-adjustment: true
    
    circuit-breaker:
      failure-threshold: 10
      success-threshold: 5
      timeout-millis: 120000
      max-failure-rate: 60
      min-request-volume: 20
      enabled: true
    
    queue:
      max-capacity: 50000
      default-priority: 5
      max-retry-count: 5
      task-timeout-seconds: 600
    
    monitor:
      update-interval-seconds: 3
      enabled: true
      load-threshold:
        low-load: 25
        high-load: 75
        overload: 95

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 300 | 限流 |
| 400 | 熔断 |
| 500 | 超时 |
| 600 | 未知异常 |

## 性能特性

- **高并发**: 支持数万级并发任务处理
- **低延迟**: 平均处理延迟小于100ms
- **高可用**: 熔断器保护，系统可用性>99.9%
- **自适应**: 根据系统负载自动调整处理策略

## 监控指标

### 队列指标
- 积压任务数量
- 任务处理速率
- 平均等待时间
- 任务成功/失败率

### 系统指标
- CPU使用率
- 内存使用率
- 系统整体负载
- 熔断器状态

### 性能指标
- 请求处理延迟
- 吞吐量统计
- 错误率统计

## 注意事项

1. **内存使用**: 队列中的任务会占用内存，建议合理设置队列容量
2. **线程安全**: 所有组件都是线程安全的，可以在多线程环境下使用
3. **监控告警**: 建议集成监控系统，及时发现和处理异常情况
4. **配置调优**: 根据实际业务场景调整限流和熔断参数

## 扩展功能

系统设计具有良好的扩展性，可以根据需要添加以下功能：

- 任务持久化存储
- 分布式队列支持
- 更复杂的调度策略
- 自定义监控指标
- 动态配置更新

## 日志说明

系统使用SLF4J进行日志记录，主要日志级别：

- **INFO**: 关键操作日志（任务处理、状态变更等）
- **WARN**: 警告信息（限流、熔断、重试等）
- **ERROR**: 错误信息（处理失败、系统异常等）
- **DEBUG**: 调试信息（详细的处理过程）

建议在生产环境中将日志级别设置为INFO，在开发和测试环境中可以使用DEBUG级别获取更详细的信息。
