package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Service
public class TrafficReleaseServiceFactory implements InitializingBean {

    @Resource
    private List<TrafficReleaseService> trafficReleaseServiceList;

    private final Map<Integer, TrafficReleaseService> serviceMap = new HashMap<>();

    @Override
    public void afterPropertiesSet() {
        trafficReleaseServiceList.forEach(service -> serviceMap.put(service.getCaseId(), service));
    }

    public ReleaseResult release(long taskId, int caseId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        TrafficReleaseService service = serviceMap.get(caseId);
        if (service == null) {
            throw new IllegalArgumentException("not found service for caseId: " + caseId);
        }
        return service.release(taskId, trafficTask, trafficQueue);
    }

}
