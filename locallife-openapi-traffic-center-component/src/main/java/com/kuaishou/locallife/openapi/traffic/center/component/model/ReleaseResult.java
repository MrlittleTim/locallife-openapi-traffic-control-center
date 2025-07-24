package com.kuaishou.locallife.openapi.traffic.center.component.model;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiongkun03 <xiongkun03@kuaishou.com>
 * Created on 2025-07-24
 */
@Data
@Builder
public class ReleaseResult {

    private boolean success;
    private int errorCode;
    private String errorMsg;

    public static ReleaseResult success() {
        return ReleaseResult.builder().success(true)
                .errorCode(ErrorCodeEnum.SUCCESS.getCode())
                .errorMsg(ErrorCodeEnum.SUCCESS.getDesc())
                .build();
    }

    public static ReleaseResult fail(ErrorCodeEnum errorCodeEnum) {
        return ReleaseResult.builder()
                .success(false)
                .errorCode(errorCodeEnum.getCode())
                .errorMsg(errorCodeEnum.getDesc())
                .build();
    }
}
