package com.kuaishou.locallife.openapi.traffic.test;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.TrafficReleaseSDK;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.client.sdk.dto.TrafficStats;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
public class TrafficReleaseTest extends SpringBaseTest {
    @Autowired
    private TrafficReleaseSDK trafficReleaseSDK;

    @Test
    public void test() {
        TrafficStats trafficStats = trafficReleaseSDK.queryBacklog(100);
        List<Long> taskIds = trafficStats.getTaskIds();
        taskIds.forEach(taskId -> {
            ReleaseResult result = trafficReleaseSDK.releaseTraffic(taskId);
            System.out.println(result);
        });
    }
}
