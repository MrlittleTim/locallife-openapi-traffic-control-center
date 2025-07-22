package com.kuaishou.locallife.openapi.traffic.center.component.strategy.impl;

import org.apache.commons.collections4.queue.CircularFifoQueue;

import com.kuaishou.locallife.openapi.traffic.center.component.limiter.RateLimiter;
import com.kuaishou.locallife.openapi.traffic.center.component.strategy.ReleaseStrategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 *
 * -------- Case‑4：过载保护 (BBR‑lite) --------
 */
public class OverloadProtectStrategy  implements ReleaseStrategy {
    private volatile double target = 100;                 // 动态目标 QPS
    private final RateLimiter limiter = new RateLimiter(target);
    private final CircularFifoQueue<Boolean> recent = new CircularFifoQueue<>(200);

    public synchronized boolean allowRelease() {
        // 自适应：若错误率>4% 或 RTT>200ms → 降速 *0.8
        if (recent.isAtFullCapacity() && errRate() > 0.04) tune(target * 0.8);
        return limiter.tryAcquire();
    }
    public synchronized void recordResult(boolean ok) {
        recent.add(ok);
        if (recent.isAtFullCapacity() && errRate() < 0.02 && limiter.getRate() < 500)
            tune(limiter.getRate() * 1.1);               // 成功率高→慢扩
    }
    private double errRate() { return recent.stream().filter(b -> !b).count() *1.0/ recent.size(); }
    private void tune(double newRate) {
        target = Math.max(5, Math.min(500, newRate));
        limiter.setRate(target);
    }
    public double currentQps() { return limiter.getRate(); }
    public double targetQps()  { return target; }
}
