package com.kuaishou.locallife.openapi.traffic.center.component.service.impl;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.control.AdaptiveRateLimiterProvider;
import com.kuaishou.locallife.openapi.traffic.center.component.enums.TaskCaseEnum;
import com.kuaishou.locallife.openapi.traffic.center.component.exception.BaseException;
import com.kuaishou.locallife.openapi.traffic.center.component.metrics.ReleaseMetricsCollector;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import com.kuaishou.locallife.openapi.traffic.center.component.model.ReleaseResult;
import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;
import com.kuaishou.locallife.openapi.traffic.center.component.simulator.ThirdPartyEmulator;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.service.TrafficReleaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 自适应平滑释放策略（占位实现：以 RateLimiter 为准，控制器定时更新速率）
 */
@Slf4j
@Service
public class AdaptiveSmoothTrafficReleaseService implements TrafficReleaseService {

    @Resource
    private AdaptiveRateLimiterProvider limiterProvider;

    @Resource
    private ReleaseMetricsCollector metrics;

    @Resource
    private ThirdPartyEmulator thirdPartyEmulator;

    @Override
    public void startCase() {
        log.info("start execute case: {}", getCaseId());
        metrics.markStart();
    }

    @Override
    public ReleaseResult release(long taskId, TrafficTask trafficTask, TrafficQueue trafficQueue) {
        try {
            trafficTask.setScheduleTime(LocalDateTime.now());
            trafficTask.setRequestCount(trafficTask.getRequestCount() + 1);

            RateLimiterWrapper limiter = limiterProvider.getLimiter();
            if (!limiter.tryAcquire()) {
                metrics.incRateLimitReject();
                throw new BaseException(ErrorCodeEnum.RATE_LIMIT);
            }

            ThirdPartyEmulator.CallResult result = thirdPartyEmulator.call();
            metrics.sampleLatency(result.getLatencyMs());

            long sleepUs = (long) Math.max(0, result.getLatencyMs() * 1000);
            if (sleepUs > 0) {
                TimeUnit.MICROSECONDS.sleep(Math.min(sleepUs, 500_000));
            }

            if (result.isSuccess()) {
                trafficTask.setReleaseResult(true);
                trafficQueue.addSuccessTask(taskId);
                metrics.incSuccess();
            } else {
                trafficTask.setFailCount(trafficTask.getFailCount() + 1);
                metrics.incRemoteFail();
                throw new BaseException(ErrorCodeEnum.SERVER_ERROR);
            }
            metrics.markEndIfIdle10s();
            return ReleaseResult.success();
        } catch (Exception e) {
            metrics.incFail();
            if (e instanceof BaseException) {
                return ReleaseResult.fail(ErrorCodeEnum.getByCode(((BaseException) e).getErrorCode()));
            }
            return ReleaseResult.fail(ErrorCodeEnum.UNKNOWN);
        }
    }

    @Override
    public int getCaseId() {
        return TaskCaseEnum.ADAPTIVE.getCaseId();
    }
}


