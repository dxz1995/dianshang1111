package com.commerce.util;
import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    // 成功返回带数据
    public static <T> Result<T> success(T data){
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setMessage("操作成功");
        res.setData(data);
        return res;
    }
    // 成功无数据
    public static <T> Result<T> success(){
        return success(null);
    }
    // 失败返回
    public static <T> Result<T> fail(Integer code,String msg){
        Result<T> res = new Result<>();
        res.setCode(code);
        res.setMessage(msg);
        return res;
    }
}