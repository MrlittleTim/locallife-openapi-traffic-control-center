package com.kuaishou.locallife.openapi.traffic.center.component.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-21
 */
@AllArgsConstructor
@Getter
public enum TaskCaseEnum {

    FIX_RATE(1, "恒定5QPS限流持续释放"),
    DYNAMIC_RATE(2, "5QPS→20QPS阶梯提升（10s后）"),
    SC_03(3, "释放10s后暂停服务5s"),
    EX_01(4, "释放到达500QPS后三方开始过载"),
    EX_02(5, "后端服务波动（5/20QPS随机切换）"),
    UNKNOWN(6, "未知");

    private final int caseId;
    private final String caseDesc;

    private static final Map<Integer, TaskCaseEnum> CASE_MAP = Arrays.stream(TaskCaseEnum.values())
            .collect(Collectors.toMap(TaskCaseEnum::getCaseId, Function.identity()));

    public static TaskCaseEnum of(int caseId) {
        return CASE_MAP.getOrDefault(caseId, UNKNOWN);
    }

}
