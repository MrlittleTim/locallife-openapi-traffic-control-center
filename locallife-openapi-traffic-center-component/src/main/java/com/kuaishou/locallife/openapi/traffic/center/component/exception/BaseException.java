package com.kuaishou.locallife.openapi.traffic.center.component.exception;

import com.kuaishou.locallife.openapi.traffic.center.component.enums.ErrorCodeEnum;
import org.apache.commons.lang3.Validate;

public class BaseException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private int errorCode;
    private String errorMsg;

    public BaseException(int bizErrCode, String bizErrMsg, String message) {
        super(message);
        this.errorCode = bizErrCode;
        this.errorMsg = bizErrMsg;
    }

    public BaseException(ErrorCodeEnum errorCode) {
        this(errorCode, errorCode.getDesc(), null);
    }

    public BaseException(ErrorCodeEnum errorCode, String message) {
        this(errorCode, message, null);
    }

    public BaseException(ErrorCodeEnum errorCode, String message, Throwable e) {
        super(message, e);
        Validate.notNull(errorCode);
        this.errorCode = errorCode.getCode();
        this.errorMsg = errorCode.getDesc();
    }

    public BaseException(String message) {
        super(message);
    }

    public BaseException(String message, Throwable e) {
        super(message, e);
    }

    public int getErrorCode() {
        return errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

}
