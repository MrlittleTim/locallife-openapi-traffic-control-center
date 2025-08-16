package com.kuaishou.locallife.openapi.traffic.center.component.simulator;

import com.kuaishou.locallife.openapi.traffic.center.component.control.AdaptiveRateLimiterProvider;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Random;

/**
 * 第三方系统仿真器：能力随时间从 500QPS 线性提升到 2000QPS；
 * 间歇性错误突发窗口内额外注入 30% 失败概率；
 * 过载时（请求速率 > 能力）提升 RT 并增加失败概率。
 */
@Slf4j
@Component
public class ThirdPartyEmulator {

    private static final double DEFAULT_INIT_CAP_QPS = 500.0;
    private static final double DEFAULT_TARGET_CAP_QPS = 2000.0;
    private static final long DEFAULT_RAMP_UP_MS = 20L * 60L * 1000L; // 20分钟

    private static final double BASE_LATENCY_MS = 60.0;
    private static final double LATENCY_JITTER_MS = 10.0;
    private static final double OVERLOAD_LATENCY_MAX_MS = 300.0;

    private static final double BASELINE_ERROR_RATE = 0.0; // 正常期额外错误率
    private static final double BURST_EXTRA_ERROR_RATE = 0.30; // 突发窗口附加错误率

    private static final long AVG_BURST_INTERVAL_MS = 60_000L; // 平均 60s 触发一次
    private static final long BURST_DURATION_MS = 8_000L;      // 每次持续 8s

    @Resource
    private AdaptiveRateLimiterProvider limiterProvider;

    private final Random random = new Random(2025);
    private long startMs;
    private long nextBurstStartMs;
    private long nextBurstEndMs;

    @PostConstruct
    public void init() {
        this.startMs = System.currentTimeMillis();
        scheduleNextBurst(this.startMs);
        log.info("ThirdPartyEmulator initialized: initCap={} targetCap={} rampUpMs={} burst={}ms/{}ms",
                DEFAULT_INIT_CAP_QPS, DEFAULT_TARGET_CAP_QPS, DEFAULT_RAMP_UP_MS,
                AVG_BURST_INTERVAL_MS, BURST_DURATION_MS);
    }

    /**
     * 线性容量曲线：500→2000 QPS，20分钟内线性增长。
     */
    public double capacityQps(long nowMs) {
        double x = Math.min(1.0, Math.max(0.0, (nowMs - startMs) * 1.0 / DEFAULT_RAMP_UP_MS));
        return DEFAULT_INIT_CAP_QPS + (DEFAULT_TARGET_CAP_QPS - DEFAULT_INIT_CAP_QPS) * x;
    }

    public double currentCapacityQps() {
        return capacityQps(System.currentTimeMillis());
    }

    public boolean inBurst(long nowMs) {
        if (nowMs > nextBurstEndMs) {
            scheduleNextBurst(nowMs);
        }
        return nowMs >= nextBurstStartMs && nowMs <= nextBurstEndMs;
    }

    private void scheduleNextBurst(long nowMs) {
        // 指数分布近似：使用均值的 0.5~1.5 倍随机间隔
        long interval = (long) (AVG_BURST_INTERVAL_MS * (0.5 + random.nextDouble()));
        this.nextBurstStartMs = nowMs + interval;
        this.nextBurstEndMs = nextBurstStartMs + BURST_DURATION_MS;
    }

    /**
     * 执行一次第三方调用仿真。
     * 入参使用当前共享限流器速率作为估计的入站请求速率。
     */
    public CallResult call() {
        long now = System.currentTimeMillis();
        double capacity = capacityQps(now);
        double offered = limiterProvider.getLimiter().getLimitRate();
        double ratio = capacity <= 0 ? 10.0 : (offered / capacity);

        double base = Math.max(1.0, BASE_LATENCY_MS + (random.nextGaussian() * LATENCY_JITTER_MS));
        double overloadFactor = Math.max(0.0, ratio - 1.0);
        double latency = Math.min(OVERLOAD_LATENCY_MAX_MS, base * (1.0 + 2.0 * overloadFactor));

        double pOver = Math.min(0.5, overloadFactor * 0.5);
        double pFail = BASELINE_ERROR_RATE + pOver + (inBurst(now) ? BURST_EXTRA_ERROR_RATE : 0.0);
        pFail = Math.max(0.0, Math.min(0.95, pFail));

        boolean success = random.nextDouble() >= pFail;
        return CallResult.builder()
                .success(success)
                .latencyMs(latency)
                .capacityQps(capacity)
                .offeredQps(offered)
                .failProbability(pFail)
                .build();
    }

    @Getter
    @Builder
    public static class CallResult {
        private final boolean success;
        private final double latencyMs;
        private final double capacityQps;
        private final double offeredQps;
        private final double failProbability;
    }
}


