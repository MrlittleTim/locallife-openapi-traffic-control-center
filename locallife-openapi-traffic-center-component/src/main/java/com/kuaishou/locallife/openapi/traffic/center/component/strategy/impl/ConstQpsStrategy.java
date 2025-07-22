package com.kuaishou.locallife.openapi.traffic.center.component.strategy.impl;

import org.apache.commons.collections4.queue.CircularFifoQueue;

import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.strategy.ReleaseStrategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 *
 *
 * ---------- Case‑1：恒定 5 QPS ----------
 */
public class ConstQpsStrategy implements ReleaseStrategy {
    private final RateLimiter limiter = new RateLimiter(5.0);
    private final CircularFifoQueue<Long> ts = new CircularFifoQueue<>(100);     // 最近 100 请求
    public boolean allowRelease() { return limiter.tryAcquire(); }
    public void recordResult(boolean ok) { ts.add(System.nanoTime()); }
    public double currentQps() {                           // 近 1s QPS
        ts.removeIf(t -> System.nanoTime() - t > 1_000_000_000L);
        return ts.size();
    }
    public double targetQps() { return 5.0; }
}
