package com.kuaishou.locallife.openapi.traffic.center.component.control;

import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import org.springframework.stereotype.Component;

/**
 * 为自适应策略提供共享的 RateLimiter 实例，保证控制器与执行器一致。
 */
@Component
public class AdaptiveRateLimiterProvider {

    private final RateLimiterWrapper limiter = new RateLimiterWrapper(RateLimiterWrapper.DEFAULT_PERMITS_PER_SECOND);

    public RateLimiterWrapper getLimiter() {
        return limiter;
    }
}


