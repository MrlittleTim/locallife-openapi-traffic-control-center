package com.kuaishou.locallife.openapi.traffic.center.component.service;

import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
public interface TrafficReleaseService {

    /**
     * 启动case
     */
    void startCase();

    ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue);

    /**
     * 查询当前三方的实际限流值，QPS
     */
    double getLimitRate();

    int getCaseId();

}
