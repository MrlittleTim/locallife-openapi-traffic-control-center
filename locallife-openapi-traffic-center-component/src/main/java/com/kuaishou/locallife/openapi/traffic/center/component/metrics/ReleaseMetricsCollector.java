package com.kuaishou.locallife.openapi.traffic.center.component.metrics;

import com.kuaishou.locallife.openapi.traffic.center.component.monitor.CpuMonitorTask;
import com.kuaishou.locallife.openapi.traffic.center.component.monitor.ResourceMonitor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import com.kuaishou.locallife.openapi.traffic.center.component.queue.TrafficQueue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 释放过程指标采集器（滑动窗口）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReleaseMetricsCollector {

    private static final int MAX_WINDOW_SIZE = 1200; // 10分钟 @500ms 采样

    @Resource
    private TrafficQueue trafficQueue;

    @Resource
    private CpuMonitorTask cpuMonitorTask;

    @Resource
    private ResourceMonitor resourceMonitor;

    private final AtomicLong startTs = new AtomicLong(0);
    private final AtomicLong endTs = new AtomicLong(0);

    private final AtomicInteger successCount = new AtomicInteger();
    private final AtomicInteger failCount = new AtomicInteger();
    private final AtomicInteger rateLimitRejectCount = new AtomicInteger();
    private final AtomicInteger remoteFailCount = new AtomicInteger();

    private final Deque<Double> cpuSamples = new ArrayDeque<>();
    private final Deque<Double> memSamples = new ArrayDeque<>();
    private final Deque<Double> rtSamples = new ArrayDeque<>();
    private final Deque<Double> rDemandSamples = new ArrayDeque<>();
    private final Deque<Double> rSetSamples = new ArrayDeque<>();

    private volatile CSVPrinter csvPrinter;
    private volatile boolean csvHeaderWritten = false;

    public void markStart() {
        startTs.compareAndSet(0, System.currentTimeMillis());
    }

    public void markEndIfIdle10s() {
        if (trafficQueue.getUnSuccessTaskCount() == 0) {
            long now = System.currentTimeMillis();
            Long lastEnd = endTs.get();
            if (lastEnd == 0 || now - lastEnd > 10000) {
                endTs.set(now);
            }
        } else {
            endTs.set(0);
        }
    }

    public void incSuccess() { successCount.incrementAndGet(); }
    public void incFail() { failCount.incrementAndGet(); }
    public void incRateLimitReject() { rateLimitRejectCount.incrementAndGet(); }
    public void incRemoteFail() { remoteFailCount.incrementAndGet(); }

    public void sampleResource() {
        ResourceMonitor.ResourceStats stats = resourceMonitor.sample();
        push(cpuSamples, stats.getCpuProcessUsagePercent());
        push(memSamples, stats.getMemUsagePercent());
    }

    public void sampleLatency(double rtMs) {
        push(rtSamples, rtMs);
    }

    public void sampleRate(double rDemand, double rSet) {
        push(rDemandSamples, rDemand);
        push(rSetSamples, rSet);
    }

    private void push(Deque<Double> deque, double v) {
        if (v < 0) { return; }
        deque.addLast(v);
        while (deque.size() > MAX_WINDOW_SIZE) { deque.removeFirst(); }
    }

    @Getter
    public static class Snapshot {
        private final int success;
        private final int fail;
        private final long backlog;
        private final double cpuAvg;
        private final double memPeak;
        private final long durationMs;
        private final double p50;
        private final double p95;
        private final double p99;
        private final double rDemand;
        private final double rSet;
        private final int rateLimitReject;
        private final int remoteFail;
        private final double remoteErrRate;

        public Snapshot(int success, int fail, long backlog,
                         double cpuAvg, double memPeak, long durationMs,
                         double p50, double p95, double p99,
                         double rDemand, double rSet,
                         int rateLimitReject, int remoteFail, double remoteErrRate) {
            this.success = success; this.fail = fail; this.backlog = backlog;
            this.cpuAvg = cpuAvg; this.memPeak = memPeak; this.durationMs = durationMs;
            this.p50 = p50; this.p95 = p95; this.p99 = p99;
            this.rDemand = rDemand; this.rSet = rSet;
            this.rateLimitReject = rateLimitReject; this.remoteFail = remoteFail; this.remoteErrRate = remoteErrRate;
        }
    }

    public Snapshot snapshot() {
        long backlog = trafficQueue.getUnSuccessTaskCount();
        double cpuAvg = average(cpuSamples);
        double memPeak = peak(memSamples);
        Percentiles p = percentiles(rtSamples);
        double rDem = tail(rDemandSamples);
        double rSet = tail(rSetSamples);
        long st = startTs.get();
        long et = endTs.get();
        long dur = (st > 0 && et > st) ? (et - st) : 0;
        int succ = successCount.get();
        int rl = rateLimitRejectCount.get();
        int rf = remoteFailCount.get();
        double remoteErrRate = (succ + rf) <= 0 ? 0.0 : (rf * 1.0) / (succ + rf);
        return new Snapshot(succ, failCount.get(), backlog,
                cpuAvg, memPeak, dur,
                p.p50, p.p95, p.p99,
                rDem, rSet,
                rl, rf, remoteErrRate);
    }

    private double average(Deque<Double> d) {
        if (d.isEmpty()) { return 0; }
        double sum = 0; int n = 0; for (Double v : d) { sum += v; n++; }
        return n == 0 ? 0 : sum / n;
    }

    private double peak(Deque<Double> d) {
        double m = 0; for (Double v : d) { if (v != null && v > m) m = v; }
        return m;
    }

    private double tail(Deque<Double> d) {
        if (d == null || d.isEmpty()) {
            return 0.0;
        }
        return d.peekLast() == null ? 0.0 : d.peekLast();
    }

    private static class Percentiles {
        final double p50; final double p95; final double p99;
        Percentiles(double p50, double p95, double p99) { this.p50 = p50; this.p95 = p95; this.p99 = p99; }
    }

    private Percentiles percentiles(Deque<Double> d) {
        if (d.isEmpty()) { return new Percentiles(0, 0, 0); }
        List<Double> list = new ArrayList<>(d);
        list.sort(Double::compareTo);
        double p50 = percentile(list, 0.50);
        double p95 = percentile(list, 0.95);
        double p99 = percentile(list, 0.99);
        return new Percentiles(p50, p95, p99);
    }

    private double percentile(List<Double> sortedAsc, double p) {
        if (sortedAsc.isEmpty()) return 0;
        int n = sortedAsc.size();
        int idx = (int) Math.ceil(p * n) - 1;
        idx = Math.max(0, Math.min(n - 1, idx));
        Double v = sortedAsc.get(idx);
        return v == null ? 0 : v;
    }

    public synchronized void ensureCsv(String file) {
        if (csvPrinter != null) return;
        try {
            Path path = Paths.get(file).toAbsolutePath();
            Files.createDirectories(path.getParent());
            boolean exists = Files.exists(path);
            FileWriter out = new FileWriter(path.toFile(), true);
            csvPrinter = new CSVPrinter(out, CSVFormat.DEFAULT);
            if (!exists) {
                csvPrinter.printRecord("ts","r","rDemand","backlog",
                        "succ","fail","errRate",
                        "rateLimitReject","remoteFail","remoteErrRate",
                        "p50","p95","p99","cpuAvg","memPeak");
                csvPrinter.flush();
                csvHeaderWritten = true;
            }
        } catch (IOException e) {
            throw new RuntimeException("open csv failed", e);
        }
    }

    public void writeSnapshotToCsv(String file) {
        ensureCsv(file);
        Snapshot s = snapshot();
        long ts = System.currentTimeMillis();
        double total = s.getSuccess() + s.getFail();
        double errRate = total <= 0 ? 0.0 : (s.getFail() * 1.0) / total;
        try {
            csvPrinter.printRecord(ts,
                    s.getRSet(), s.getRDemand(), s.getBacklog(),
                    s.getSuccess(), s.getFail(), errRate,
                    s.getRateLimitReject(), s.getRemoteFail(), s.getRemoteErrRate(),
                    s.getP50(), s.getP95(), s.getP99(),
                    s.getCpuAvg(), s.getMemPeak());
            csvPrinter.flush();
        } catch (IOException e) {
            throw new RuntimeException("write csv failed", e);
        }
    }
}


