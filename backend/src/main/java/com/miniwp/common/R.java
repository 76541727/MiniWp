package com.miniwp.common;

import lombok.Data;

/**
 * 统一返回体。code 约定：0000 成功；8888 登录失效；A0001 业务错误。
 */
@Data
public class R<T> {

    private String code;
    private String msg;
    private T data;

    public R() {
    }

    public R(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> R<T> ok(T data) {
        return new R<>("0000", "success", data);
    }

    public static <T> R<T> ok() {
        return new R<>("0000", "success", null);
    }

    public static <T> R<T> fail(String msg) {
        return new R<>("A0001", msg, null);
    }

    public static <T> R<T> fail(String code, String msg) {
        return new R<>(code, msg, null);
    }
}
