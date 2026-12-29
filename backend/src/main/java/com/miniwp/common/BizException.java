package com.miniwp.common;

/**
 * 业务异常：抛出后由全局异常处理器统一转换成 R.fail。
 */
public class BizException extends RuntimeException {

    private final String code;

    public BizException(String message) {
        super(message);
        this.code = "A0001";
    }

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
