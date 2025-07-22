package com.kuaishou.locallife.openapi.traffic.center.component.strategy.impl;

import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.strategy.ReleaseStrategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 *
 * ---------- Case‑3：暂停 5s ---------
 */
public class PauseResumeStrategy implements ReleaseStrategy {
    private final RateLimiter limiter = new RateLimiter(20.0);
    private final long start = System.currentTimeMillis();
    private volatile long pauseUntil = 0;

    public boolean allowRelease() {
        long now = System.currentTimeMillis();
        if (now - start >= 10_000 && pauseUntil == 0)              // 首次进入暂停
            pauseUntil = now + 5_000;

        if (pauseUntil > now) return false;                        // 暂停阶段
        // 恢复期：加速填桶（瞬时 burst ＝ QPS×3）→ 5s 内达 90%
        return limiter.tryAcquire(3);
    }
    public void recordResult(boolean ok) {}
    public double currentQps() { return limiter.getRate(); }
    public double targetQps()  { return 20.0; }
}
