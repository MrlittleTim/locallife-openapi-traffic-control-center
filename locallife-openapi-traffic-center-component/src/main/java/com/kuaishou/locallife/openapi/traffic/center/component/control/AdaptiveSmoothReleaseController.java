package com.kuaishou.locallife.openapi.traffic.center.component.control;

import com.kuaishou.locallife.openapi.traffic.center.component.metrics.ReleaseMetricsCollector;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import com.kuaishou.locallife.openapi.traffic.center.component.model.RateLimiterWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 自适应平滑控制器（AIMD + 斜率限制 + EMA）。
 * 简化版：先实现 AIMD + 斜率限制 + EMA，PID 后续按需启用。
 */
@Slf4j
@Component
public class AdaptiveSmoothReleaseController {

    private static final double ALPHA = 0.5;                 // EMA 平滑参数
    private static final double ADD_STEP = 2.0;               // a：加性步长
    private static final double BETA = 0.7;                   // β：乘性回退
    private static final double DELTA_UP = 3.0;               // 斜率上升限制（QPS/步）
    private static final double DELTA_DOWN_RATIO = 0.3;       // 斜率下降比例（相对 rPrev）
    private static final double R_MIN = 10.0;                 // 最小速率
    private static final double R_MAX = 2500.0;               // 最大速率
    private static final double DEMAND_LOW_K = 0.8;           // 需求下界比例
    private static final double DEMAND_HIGH_K = 1.2;          // 需求上界比例
    private static final long   TARGET_DRAIN_SEC = 20 * 60;   // 目标消化时间 20min
    private static final double ERR_THR = 0.02;               // 2% 错误率阈值（滑窗/全局近似）
    private static final double CPU_THR = 75.0;               // 75% CPU 平均阈值（采样窗口）

    @Resource
    private AdaptiveRateLimiterProvider limiterProvider;

    @Resource
    private ReleaseMetricsCollector metrics;

    @Resource
    private TrafficQueue trafficQueue;

    private double rPrev = RateLimiterWrapper.DEFAULT_PERMITS_PER_SECOND;

    @Scheduled(fixedRate = 500)
    public void tick() {
        try {
            metrics.sampleResource();
            long backlog = trafficQueue.getUnSuccessTaskCount();
            double rDemand = backlog <= 0 ? R_MIN : (backlog * 1.0) / TARGET_DRAIN_SEC;

            // 基于快照的近似过载判定（后续可接入滑窗 RT/p95/p99）
            ReleaseMetricsCollector.Snapshot snap = metrics.snapshot();
            int succ = snap.getSuccess();
            int fail = snap.getFail();
            double errRate = (succ + fail) == 0 ? 0.0 : (fail * 1.0) / (succ + fail);
            boolean overloaded = errRate > ERR_THR || snap.getCpuAvg() > CPU_THR;

            double r = rPrev;
            if (overloaded) {
                r = rPrev * BETA;
            } else {
                r = rPrev + ADD_STEP;
            }

            // 目标夹逼
            r = clamp(r, rDemand * DEMAND_LOW_K, rDemand * DEMAND_HIGH_K);

            // 斜率限制
            double downLimit = rPrev - Math.max(DELTA_UP, rPrev * DELTA_DOWN_RATIO);
            double upLimit = rPrev + DELTA_UP;
            r = clamp(r, downLimit, upLimit);

            // EMA 平滑
            r = ALPHA * r + (1 - ALPHA) * rPrev;

            // 护栏
            r = clamp(r, R_MIN, R_MAX);

            limiterProvider.getLimiter().setRate(r);
            metrics.sampleRate(rDemand, r);
            rPrev = r;
        } catch (Exception e) {
            log.warn("adaptive controller tick error", e);
        }
    }

    private double clamp(double v, double lo, double hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }
}


