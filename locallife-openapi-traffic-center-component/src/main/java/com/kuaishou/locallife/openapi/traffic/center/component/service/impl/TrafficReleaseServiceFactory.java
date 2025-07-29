package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;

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

    public TrafficReleaseService getTrafficReleaseService(int caseId) {
        TrafficReleaseService service = serviceMap.get(caseId);
        if (service == null) {
            throw new IllegalArgumentException("not found service for caseId: " + caseId);
        }
        return service;
    }

}
