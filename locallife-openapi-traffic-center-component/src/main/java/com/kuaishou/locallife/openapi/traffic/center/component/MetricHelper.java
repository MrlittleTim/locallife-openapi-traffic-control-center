package com.kuaishou.locallife.openapi.traffic.center.component;

import com.kuaishou.locallife.openapi.traffic.center.component.monitor.CpuMonitorTask;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-29
 */
public class MetricHelper {

    public static double getMaxCpuUtilization(List<CpuMonitorTask.CpuUtilization> cpuUtilizationList,
                                              long startTime, long endTime) {
        if (CollectionUtils.isEmpty(cpuUtilizationList)) {
            return 0;
        }
        return cpuUtilizationList.stream()
                .filter(cpuUtilization -> cpuUtilization.getTimestamp() > startTime && cpuUtilization.getTimestamp() < endTime)
                .mapToDouble(CpuMonitorTask.CpuUtilization::getProcessCpuUsage)
                .max()
                .orElse(0);
    }

}
