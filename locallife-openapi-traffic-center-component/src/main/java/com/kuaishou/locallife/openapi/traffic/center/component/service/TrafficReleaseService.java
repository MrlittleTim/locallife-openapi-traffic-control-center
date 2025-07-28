package com.kuaishou.locallife.openapi.traffic.center.component.service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
public interface TrafficReleaseService {

    ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(5);

    /**
     * 启动case
     */
    void startCase();

    ReleaseResult release(long taskId);


    int getCaseId();

}
