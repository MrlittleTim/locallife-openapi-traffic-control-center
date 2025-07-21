package com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto;

import java.util.List;

import lombok.Data;

@Data
public class TrafficStats {
    private int backlogCount;      // 积压请求数
    private double currentRate;    // 当前释放速率
    private int systemLoad;        // 系统负载百分比
    private int curCaseId;         // 当前执行的caseId
    private int preCaseId;         // 上一个执行完成的caseId
    private int nextCaseId;        // 下一个待执行的caseId
    private int pendingCaseNum;    // 待执行的case数量
    private List<Long> taskIds;    // 待释放的任务ID
}