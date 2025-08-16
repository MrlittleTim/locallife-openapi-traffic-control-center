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

    FIX_RATE(1, "三方限流10QPS"),
    DYNAMIC_RATE(2, "三方限流10QPS→20QPS阶梯提升"),
    CASE_100(100, "三方限流10QPS，释放过程中，可能暂停服务5s"),
    CASE_200(200, "三方限流未知，流量到达X(变化的)值，暂停服务2s"),
    CASE_300(300, "后端服务波动（10/20QPS随机切换）"),
    ADAPTIVE(500, "自适应平滑释放（AIMD+PID+斜率限制+EMA）"),
    UNKNOWN(6, "未知");

    private final int caseId;
    private final String caseDesc;

    private static final Map<Integer, TaskCaseEnum> CASE_MAP = Arrays.stream(TaskCaseEnum.values())
            .collect(Collectors.toMap(TaskCaseEnum::getCaseId, Function.identity()));

    public static TaskCaseEnum of(int caseId) {
        return CASE_MAP.getOrDefault(caseId, UNKNOWN);
    }

}
