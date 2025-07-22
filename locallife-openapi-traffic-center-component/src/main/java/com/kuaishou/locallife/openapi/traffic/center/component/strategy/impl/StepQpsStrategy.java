package com.kuaishou.locallife.openapi.traffic.center.component.strategy.impl;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.strategy.ReleaseStrategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 *
 * ---------- Case‑2：阶梯 5→20 QPS ----------
 */
public class StepQpsStrategy implements ReleaseStrategy {
    private final RateLimiter limiterLow = new RateLimiter(5.0);
    private final RateLimiter limiterHigh = new RateLimiter(20.0);
    private final long start = System.currentTimeMillis();
    private volatile boolean high = false;
    private final AtomicInteger lagMs = new AtomicInteger(0);

    public boolean allowRelease() {
        boolean shouldHigh = System.currentTimeMillis() - start >= 10_000;
        if (shouldHigh && !high) high = true;

        long before = System.nanoTime();
        boolean ok = (high ? limiterHigh : limiterLow).tryAcquire();
        if (shouldHigh && ok) lagMs.set((int) TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - before));
        return ok;
    }
    public void recordResult(boolean ok) {}
    public double currentQps() { return high ? limiterHigh.getRate() : limiterLow.getRate(); }
    public double targetQps()  { return high ? 20.0 : 5.0; }
}
