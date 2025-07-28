package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.google.common.util.concurrent.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Service
@Slf4j
public class DynamicRateTrafficReleaseService implements TrafficReleaseService {


    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

    private static final double MAX_PERMITS_PER_SECOND = 20.0;

    private static final RateLimiterWrapper RATE_LIMITER = new RateLimiterWrapper(DEFAULT_PERMITS_PER_SECOND);

    private static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(1);


    @Override
    public void startCase() {
        SCHEDULED_EXECUTOR_SERVICE.scheduleAtFixedRate(() -> {
            if (RATE_LIMITER.getLimitRate() < MAX_PERMITS_PER_SECOND) {
                RATE_LIMITER.setRate(RATE_LIMITER.getLimitRate() + 1);
            }
        }, 10, 1, TimeUnit.SECONDS);
    }

    @Override
    public ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        // 尝试获取许可证
        if (!RATE_LIMITER.tryAcquire()) {
            return ReleaseResult.fail(ErrorCodeEnum.RATE_LIMIT);
        }

        try {
            // 模拟三方请求耗时，默认sleeep 250ms
            TimeUnit.MICROSECONDS.sleep(250);
        } catch (InterruptedException e) {
            log.error("Interrupted while sleeping", e);
            return ReleaseResult.fail(ErrorCodeEnum.UNKNOWN);
        }

        log.info("Task {} released successfully", taskId);
        return ReleaseResult.success();
    }


    @Override
    public int getCaseId() {
        return TaskCaseEnum.DYNAMIC_RATE.getCaseId();
    }
}
