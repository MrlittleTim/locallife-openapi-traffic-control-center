package com.kuaishou.locallife.openapi.traffic.center.client.sdk;


import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.TrafficStats;

public interface TrafficReleaseSDK {
    // 积压压流量查询(释放成功的不会查到，只返回未释放成功的)
    TrafficStats queryBacklog(int pageSize);

    // 流量释放执行（执行里面会嵌入验证Case）
    ReleaseResult releaseTraffic(Long taskId, int caseId);
}