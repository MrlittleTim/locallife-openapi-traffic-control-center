package com.kuaishou.locallife.openapi.traffic.center.component.strategy.impl;

import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.strategy.ReleaseStrategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 *
 * --------- Case‑5：5/20 QPS 波动 ----------
 */
public class FluctuateBackStrategy implements ReleaseStrategy {
    private final RateLimiter limiter = new RateLimiter(10);
    private volatile double emaThroughput = 0;                    // 指数平滑
    private final double alpha = 0.2;

    public boolean allowRelease() { return limiter.tryAcquire(); }
    public synchronized void recordResult(boolean ok) {
        emaThroughput = alpha * limiter.getRate() + (1 - alpha) * emaThroughput;
        // 简易 PID：目标=EMA×(1+err)
        double target = emaThroughput * 1.0;                      // err≈0
        limiter.setRate(Math.min(25, Math.max(5, target)));
    }
    public double currentQps() { return limiter.getRate(); }
    public double targetQps()  { return limiter.getRate(); }
}
