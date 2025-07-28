package com.kuaishou.locallife.openapi.traffic.center.component.model;

import lombok.Builder;
import lombok.Data;
import org.joda.time.LocalDateTime;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-28
 */
@Data
@Builder
public class ReleaseMetric {

    private int caseId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long totalExecuteSecond;
    private int totalSuccessCount;
    private int totalFailCount;
    private int totalCount;
    private double successRate;
    private double failRate;
    private double maxCpuUsage;

}
