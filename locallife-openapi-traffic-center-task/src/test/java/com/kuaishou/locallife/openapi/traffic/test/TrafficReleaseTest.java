package com.kuaishou.locallife.openapi.traffic.test;

import com.kuaishou.locallife.openapi.traffic.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.component.executor.TrafficReleaseExecutor;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
public class TrafficReleaseTest extends SpringBaseTest {
    @Autowired
    private TrafficReleaseExecutor trafficReleaseSDK;

    @Test
    public void test() {

    }
}
