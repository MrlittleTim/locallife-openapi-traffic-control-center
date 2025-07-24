package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import org.springframework.stereotype.Service;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Service
public class DynamicRateTraffixReleaseService implements TrafficReleaseService {
    @Override
    public ReleaseResult release(long taskId) {
        return null;
    }

    @Override
    public double getLimitRate() {
        return 0;
    }

    @Override
    public int getCaseId() {
        return TaskCaseEnum.DYNAMIC_RATE.getCaseId();
    }
}
