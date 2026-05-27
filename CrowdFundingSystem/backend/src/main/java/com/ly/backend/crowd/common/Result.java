package com.ly.backend.crowd.common;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code; // 200成功, 500失败
    private String msg;   // 提示信息
    private T data;       // 返回的数据

    // 成功时的快捷方法
    public static <T> Result<T> success(T data) {
        return success(data, "操作成功");
    }

    public static <T> Result<T> success(T data, String msg) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.msg = msg;
        r.data = data;
        return r;
    }

    // 失败时的快捷方法
    public static Result error(String msg) {
        Result r = new Result();
        r.code = 500;
        r.msg = msg;
        return r;
    }
}