package com.kuaishou.locallife.openapi.traffic.center.component.model;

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
    private LocalDateTime scheduleTime;
    /**
     * 失败总次数
     */
    private int failCount;
    /**
     * 请求总次数
     */
    private int requestCount;
    private boolean releaseResult;

}
