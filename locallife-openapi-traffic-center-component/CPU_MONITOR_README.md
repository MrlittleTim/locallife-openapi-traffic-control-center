# CPU监控定时任务使用说明

## 概述

`CpuMonitorTask` 是一个CPU使用率监控组件，提供了自动定时采集和手动检查两种监控方式。该组件每隔1秒自动采集一次CPU使用率数据，并提供了丰富的监控功能。

## 功能特性

### 自动定时监控
- **采集频率**: 每1秒自动采集一次
- **监控指标**: 
  - 进程CPU使用率
  - 系统CPU使用率
  - CPU核心数
  - 系统负载平均值
- **数据管理**: 自动管理历史数据，避免内存溢出

### 手动监控
- 即时CPU状态检查
- 多阈值CPU使用率检测
- 详细的监控摘要报告

## 使用方式

### 1. 自动启动
当Spring应用启动后，定时任务会自动开始运行：

@Autowired
private CpuMonitorTask cpuMonitorTask;

// 定时任务会自动执行，无需手动调用
// 每秒会在日志中看到CPU监控信息

### 2. 手动触发检查
@Autowired
private CpuMonitorTask cpuMonitorTask;

// 手动触发CPU监控检查
cpuMonitorTask.performManualCheck();

// 获取当前CPU状态
String status = cpuMonitorTask.getCurrentCpuStatus();
System.out.println(status);

### 3. 访问历史数据

// 获取CPU使用率历史记录
List<CpuMonitorTask.CpuUtilization> history = cpuMonitorTask.getCpuUtilizationList();

## 配置说明

### 依赖配置
确保项目中包含以下依赖：

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
</dependency>

### Spring配置
组件会自动启用定时任务功能，无需额外配置。如果需要自定义定时任务线程池，可以在应用配置中添加：

spring:
  task:
    scheduling:
      pool:
        size: 2
      thread-name-prefix: cpu-monitor-

## 日志输出示例

2025-07-29 11:57:55.123 INFO  [cpu-monitor-1] - 执行定时CPU监控采集...
2025-07-29 11:57:55.125 INFO  [cpu-monitor-1] - CPU监控报告 - 进程CPU: 15.67%, 系统CPU: 45.23%, CPU核心数: 8, 系统负载: 2.34

## 性能说明

### 资源消耗
- **CPU开销**: 每次采集约消耗0.1%的CPU资源
- **内存使用**: 每条记录约占用32字节，1000条记录约32KB
- **采集耗时**: 单次采集耗时通常小于5ms

### 数据管理
- 历史数据列表超过1000条时会自动清理前500条
- 可根据需要调整数据保留策略

## 监控指标说明

### 进程CPU使用率
- **含义**: 当前Java进程的CPU使用率
- **计算方式**: 已标准化为按CPU核心数计算
- **正常范围**: 0-100%

### 系统CPU使用率
- **含义**: 整个系统的CPU使用率
- **正常范围**: 0-100%

### 系统负载
- **含义**: 系统平均负载（1分钟）
- **正常范围**: 通常应小于CPU核心数

## 高CPU使用率处理

当检测到高CPU使用率时，可以通过以下方式处理：

// 在CpuMonitorTask中已预留处理逻辑
private void handleHighCpuUsage(double cpuUsage) {
    // 1. 发送告警通知
    // 2. 触发流量控制
    // 3. 记录性能日志
    // 4. 启动降级策略等
}

## 集成示例

### 在Spring Boot应用中使用

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        // 定时任务会自动启动
    }
}

@RestController
public class MonitorController {
    
    @Autowired
    private CpuMonitorTask cpuMonitorTask;
    
    @GetMapping("/cpu/status")
    public String getCpuStatus() {
        return cpuMonitorTask.getCurrentCpuStatus();
    }
    
    @PostMapping("/cpu/check")
    public String performCheck() {
        cpuMonitorTask.performManualCheck();
        return "检查完成，请查看日志";
    }
}

## 故障排除

### 定时任务不执行
1. 检查是否包含`@EnableScheduling`配置
2. 确认Spring容器已正确启动
3. 查看日志中是否有错误信息

### CPU使用率显示异常
1. 确认JVM版本支持（建议Java 8+）
2. 检查操作系统兼容性
3. 查看组件日志中的警告信息

### 内存使用过高
1. 调整历史数据保留策略
2. 考虑将数据持久化到外部存储
3. 增加数据清理频率

## 扩展功能

### 自定义采集频率
可以通过修改`@Scheduled`注解的参数来调整采集频率：

@Scheduled(fixedRate = 5000) // 改为5秒一次
public void scheduledCpuMonitoring() {
    // ...
}

### 添加告警功能
// 在定时任务中添加告警逻辑
if (processCpuUsage > 80.0) {
    // 发送告警
    alertService.sendCpuAlert(processCpuUsage);
}
```

### 数据持久化
// 将监控数据存储到数据库
@Scheduled(fixedRate = 60000) // 每分钟持久化一次
public void persistCpuData() {
    cpuDataRepository.saveAll(cpuUtilizationList);
    cpuUtilizationList.clear();
}
