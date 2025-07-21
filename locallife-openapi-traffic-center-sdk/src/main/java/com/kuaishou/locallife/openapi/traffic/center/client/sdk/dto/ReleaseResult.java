package com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto;

import lombok.Data;

@Data
public class ReleaseResult {
    private boolean isSuccess;     // true-成功 false-失败
    private int failureCode;             // 失败code 200-成功；300-限流 400-熔断 500-超时 600-未知异常
    private int backlogCount;      // 积压请求数
    private double currentRate;    // 当前释放速率
    private double limitRate;      // 当前三方配置的限流值，并不是三方实际动态限流
    private long duration;        // 本次请求总耗时
}