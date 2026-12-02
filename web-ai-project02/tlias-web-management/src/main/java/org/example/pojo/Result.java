package org.example.pojo;

//统一的响应结果封装类
import lombok.Data;

@Data
public class Result {
    private Integer code; //编码：1成功，0为失败
    private String msg;   //提示信息
    private Object data;  //返回的数据

    // 成功响应，不带返回数据
    public static Result success() {
        Result result = new Result();
        result.code = 1;
        result.msg = "success";
        return result;
    }

    // 成功响应，携带返回数据
    public static Result success(Object object) {
        Result result = new Result();
        result.data = object;
        result.code = 1;
        result.msg = "success";
        return result;
    }

    // 失败响应方法
    public static Result error(String msg) {
        Result result = new Result();
        result.code = 0;
        result.msg = msg;
        return result;
    }
}