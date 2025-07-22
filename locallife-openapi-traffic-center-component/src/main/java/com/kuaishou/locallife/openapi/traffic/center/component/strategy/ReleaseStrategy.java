package com.kuaishou.locallife.openapi.traffic.center.component.strategy;

/**
 * @author jiangduo <jiangduo@kuaishou.com>
 * Created on 2025-07-22
 */
public interface ReleaseStrategy {
    boolean allowRelease();
    void    recordResult(boolean ok);
    default double currentQps() { return 0; }
    default double targetQps()  { return 0; }

    ReleaseStrategy NOOP = new ReleaseStrategy() {
        public boolean allowRelease() { return true; }
        public void recordResult(boolean ok) {}
    };
}
