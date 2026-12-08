package io.github.thelemacode.springbootlearning.day1.phase3.common;

import lombok.Data;

// 统一格式
@Data
public class Result<T> {
    private Integer code;    // 返回码 number
    private String message;  // 信息 字符串
    private T data;          // 数据 最终解析为 {}

    // 成功时的静态工厂方法
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    // 失败时的静态工厂方法
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        r.setData(null);
        return r;
    }
}