package com.kuaishou.locallife.openapi.traffic.center.component.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
@AllArgsConstructor
@Getter
public enum TaskCaseEnum {
    SC_01(1, "SC-01", "恒定5QPS限流持续释放"),
    SC_02(2, "SC-02", "5QPS→20QPS阶梯提升（10s后）"),
    SC_03(3, "SC-03", "释放10s后暂停服务5s"),
    EX_01(4, "EX-01", "释放到达500QPS后三方开始过载"),
    EX_02(5, "EX-02", "后端服务波动（5/20QPS随机切换）");

    private final int caseNumId;
    private final String caseId;
    private final String caseDesc;

    public static TaskCaseEnum getTaskCaseEnumByCaseNo(int caseNumId) {
        for (TaskCaseEnum taskCaseEnum : TaskCaseEnum.values()) {
            if (taskCaseEnum.getCaseNumId() == caseNumId) {
                return taskCaseEnum;
            }
        }
        throw new IllegalArgumentException("Invalid caseNumId: " + caseNumId);
    }
}
