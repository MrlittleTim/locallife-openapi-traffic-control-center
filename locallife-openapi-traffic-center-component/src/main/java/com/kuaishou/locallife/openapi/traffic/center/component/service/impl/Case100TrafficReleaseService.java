package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import static com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper.DEFAULT_PERMITS_PER_SECOND;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.exception.BaseException;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author YanCaiHe <yancaihe@kuaishou.com>
 * Created on 2025-07-28 21:31
 */
@Service
@Slf4j
public class Case100TrafficReleaseService implements TrafficReleaseService {


    private static final RateLimiterWrapper RATE_LIMITER = new RateLimiterWrapper(DEFAULT_PERMITS_PER_SECOND);

    private static final AtomicBoolean STOP_FLAG = new AtomicBoolean(false);

    @Override
    public void startCase() {
        int randomInt = ThreadLocalRandom.current().nextInt(30, 91);
        SCHEDULED_EXECUTOR_SERVICE.schedule(() -> STOP_FLAG.set(true), randomInt, TimeUnit.SECONDS);
        SCHEDULED_EXECUTOR_SERVICE.schedule(() -> STOP_FLAG.set(false), randomInt + 5, TimeUnit.SECONDS);
        log.info("start execute case: {}, randomInt:{}", getCaseId(), randomInt);
    }

    @Override
    public ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        try {
            trafficTask.setScheduleTime(LocalDateTime.now());
            trafficTask.setRequestCount(trafficTask.getRequestCount() + 1);

            if (STOP_FLAG.get()) {
                throw new BaseException(ErrorCodeEnum.CIRCUIT_BREAK);
            }

            if (trafficTask.isReleaseResult()) {
                throw new BaseException(ErrorCodeEnum.REPEAT_RELEASE_ERROR);
            }

            // 尝试获取许可证
            if (!RATE_LIMITER.tryAcquire()) {
                throw new BaseException(ErrorCodeEnum.RATE_LIMIT);
            }

            // 模拟三方请求耗时，默认sleep 100ms
            TimeUnit.MICROSECONDS.sleep(100);

            trafficTask.setReleaseResult(true);
            trafficQueue.addSuccessTask(taskId);

            log.info("Task {} released successfully", taskId);
            return ReleaseResult.success();
        } catch (Exception e) {
            log.error("Task {} release failed, error: {}", taskId, e.getMessage());

            trafficTask.setFailCount(trafficTask.getFailCount() + 1);

            if (e instanceof BaseException) {
                return ReleaseResult.fail(ErrorCodeEnum.getByCode(((BaseException) e).getErrorCode()));
            }
            return ReleaseResult.fail(ErrorCodeEnum.UNKNOWN);
        }

    }

    @Override
    public int getCaseId() {
        return TaskCaseEnum.CASE_100.getCaseId();
    }
}
