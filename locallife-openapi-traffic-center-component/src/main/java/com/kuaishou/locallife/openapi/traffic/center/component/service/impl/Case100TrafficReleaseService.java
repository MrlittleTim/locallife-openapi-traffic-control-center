package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author YanCaiHe <yancaihe@kuaishou.com>
 * Created on 2025-07-28 21:31
 */
@Service
@Slf4j
public class Case100TrafficReleaseService implements TrafficReleaseService {

    private static final double DEFAULT_PERMITS_PER_SECOND = 5.0;

    private static final RateLimiterWrapper RATE_LIMITER = new RateLimiterWrapper(DEFAULT_PERMITS_PER_SECOND);

    private static final AtomicBoolean STOP_FLAG = new AtomicBoolean(false);

    @Override
    public void startCase() {
        int randomInt = ThreadLocalRandom.current().nextInt(30, 90);
        log.info("start ex case {}", getCaseId());
        SCHEDULED_EXECUTOR_SERVICE.schedule(() -> STOP_FLAG.set(true), randomInt, TimeUnit.SECONDS);
        SCHEDULED_EXECUTOR_SERVICE.schedule(() -> STOP_FLAG.set(false), randomInt + 5, TimeUnit.SECONDS);
    }

    @Override
    public ReleaseResult release(long taskId) {
        if (STOP_FLAG.get()) {
            return ReleaseResult.fail(ErrorCodeEnum.SERVER_ERROR);
        }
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
        return TaskCaseEnum.CASE_100.getCaseId();
    }
}
