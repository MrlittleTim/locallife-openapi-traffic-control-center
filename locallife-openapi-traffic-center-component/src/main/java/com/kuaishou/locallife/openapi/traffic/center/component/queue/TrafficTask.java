package com.kuaishou.locallife.openapi.traffic.center.component.queue;

import java.time.LocalDateTime;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

import lombok.Data;

/**
 * 流量释放任务
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Data
public class TrafficTask implements Delayed {

    private Long taskId;
    private int priority;           // 优先级，数值越小优先级越高
    private int caseId;             // 测试场景ID (1-5 对应 SC_01, SC_02, SC_03, EX_01, EX_02)
    private LocalDateTime createTime;
    private LocalDateTime scheduleTime; // 计划执行时间
    private int retryCount;        // 重试次数
    private int maxRetryCount;     // 最大重试次数
    private TaskStatus status;     // 任务状态
    private String taskData;       // 任务数据

    public TrafficTask() {
        this.caseId = 1; // 默认为第一个场景
    }

    public TrafficTask(Long taskId, int priority) {
        this.taskId = taskId;
        this.priority = priority;
        this.caseId = 1; // 默认为第一个场景
        this.createTime = LocalDateTime.now();
        this.scheduleTime = LocalDateTime.now();
        this.retryCount = 0;
        this.maxRetryCount = 3;
        this.status = TaskStatus.PENDING;
    }

    public TrafficTask(Long taskId, int priority, int caseId) {
        this.taskId = taskId;
        this.priority = priority;
        this.caseId = caseId;
        this.createTime = LocalDateTime.now();
        this.scheduleTime = LocalDateTime.now();
        this.retryCount = 0;
        this.maxRetryCount = 3;
        this.status = TaskStatus.PENDING;
    }

    @Override
    public long getDelay(TimeUnit unit) {
        long delay = scheduleTime.compareTo(LocalDateTime.now());
        // 确保返回非负数（已到期时返回0）
        delay = Math.max(0, delay);
        return unit.convert(delay, TimeUnit.SECONDS);
    }

    @Override
    public int compareTo(Delayed other) {
        // 首先按延迟时间排序
        int delayCompare = Long.compare(this.getDelay(TimeUnit.MILLISECONDS),
                other.getDelay(TimeUnit.MILLISECONDS));
        if (delayCompare != 0) {
            return delayCompare;
        }

        // 如果延迟时间相同且都是TrafficTask，则按优先级排序
        if (other instanceof TrafficTask) {
            TrafficTask otherTask = (TrafficTask) other;
            return Integer.compare(this.priority, otherTask.priority);
        }

        return 0;
    }

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING,    // 待释放
        RUNNING,    // 释放中
        SUCCESS,    // 释放成功
        FAILED,     // 释放失败
//        RETRYING    // 重试中
    }

    /**
     * 是否可以重试
     */
    public boolean canRetry() {
        return retryCount < maxRetryCount;
    }

    /**
     * 增加重试次数
     */
    public void incrementRetry() {
        this.retryCount++;
//        this.status = TaskStatus.RETRYING;
        // 延迟重试时间（指数退避）
        this.scheduleTime = LocalDateTime.now().plusSeconds((long) Math.pow(2, retryCount));
    }
}
