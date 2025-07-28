package com.kuaishou.locallife.openapi.traffic.center.component.service;

import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
public interface TrafficReleaseService {

    /**
     * 启动case
     */
    void startCase();

    ReleaseResult release(long taskId);


    int getCaseId();

}
