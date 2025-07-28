package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;

import lombok.extern.slf4j.Slf4j;

/**
 * 固定速率流量释放服务
 * 基于 Google Guava RateLimiter 实现的限流器
 *
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Slf4j
@Service
public class FixRateTrafficReleaseService implements TrafficReleaseService {

    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

    private static final RateLimiterWrapper RATE_LIMITER = new RateLimiterWrapper(DEFAULT_PERMITS_PER_SECOND);


    @Override
    public void startCase() {
        log.info("start execute case: {}", getCaseId());
    }

    @Override
    public ReleaseResult release(long taskId) {

        // 尝试获取许可证
        if (!RATE_LIMITER.tryAcquire()) {
            return ReleaseResult.fail(ErrorCodeEnum.RATE_LIMIT);
        }

        try {
            // 模拟三方请求耗时，默认sleep 100ms
            TimeUnit.MICROSECONDS.sleep(100);
        } catch (InterruptedException e) {
            log.error("Interrupted while sleeping", e);
            return ReleaseResult.fail(ErrorCodeEnum.UNKNOWN);
        }

        log.info("Task {} released successfully", taskId);
        return ReleaseResult.success();
    }


    @Override
    public int getCaseId() {
        return TaskCaseEnum.FIX_RATE.getCaseId();
    }


}
