package com.kuaishou.locallife.openapi.traffic.center.component.sdk.impl;

import com.kuaishou.locallife.openapi.traffic.center.client.sdk.TrafficReleaseSDK;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.TrafficStats;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 流量释放SDK实现类
 */
@Slf4j
@Service
public class TrafficReleaseSDKImpl implements TrafficReleaseSDK {

    @Override
    public TrafficStats queryBacklog(int pageSize) {
        return null;
    }

    @Override
    public ReleaseResult releaseTraffic(Long taskId, int caseId) {
        return null;
    }

}
