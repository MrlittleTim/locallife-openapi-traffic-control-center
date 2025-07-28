package com.kuaishou.locallife.openapi.traffic.center.component.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 错误码枚举
 * 
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Getter
@AllArgsConstructor
public enum ErrorCodeEnum {

    SUCCESS(200, "成功"),
    RATE_LIMIT(300, "限流"),
    CIRCUIT_BREAK(400, "熔断"),
    TIMEOUT(500, "超时"),
    SERVER_ERROR(600, "服务异常"),
    REPEAT_RELEASE_ERROR(700, "重复释放"),
    UNKNOWN(800, "未知异常")
    ;

    private final int code;
    private final String desc;

    private static final Map<Integer, ErrorCodeEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(ErrorCodeEnum::getCode, Function.identity()));

    /**
     * 根据错误码获取枚举
     * 
     * @param code 错误码
     * @return 对应的枚举，如果不存在则返回UNKNOWN
     */
    public static ErrorCodeEnum getByCode(int code) {
        return CODE_MAP.getOrDefault(code, UNKNOWN);
    }

    /**
     * 根据错误码获取枚举描述
     * 
     * @param code 错误码
     * @return 对应的描述，如果不存在则返回UNKNOWN的描述
     */
    public static String getDescByCode(int code) {
        return getByCode(code).getDesc();
    }


}
