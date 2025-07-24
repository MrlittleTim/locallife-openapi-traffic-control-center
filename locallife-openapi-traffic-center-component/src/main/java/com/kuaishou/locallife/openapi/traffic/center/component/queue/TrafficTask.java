package com.kuaishou.locallife.openapi.traffic.center.component.queue;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流量释放任务
 *
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Data
@Builder
public class TrafficTask {

    private Long taskId;
    private LocalDateTime createTime;
    private LocalDateTime scheduleTime; // 计划执行时间
    private int retryCount;        // 重试次数
    private int maxRetryCount;     // 最大重试次数
    private TaskStatus status;     // 任务状态

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING,    // 待释放
        RUNNING,    // 释放中
        SUCCESS,    // 释放成功
        FAILED,     // 释放失败
    }
}
