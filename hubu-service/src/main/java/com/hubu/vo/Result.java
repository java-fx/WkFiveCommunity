package com.hubu.vo;

import java.io.Serializable;

/**
 * 接口返回结果对象
 */
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** 成功标志 */
    private boolean success = true;
    
    /** 返回处理消息 */
    private String message = "操作成功";
    
    /** 返回代码 */
    private Integer code = 200;
    
    /** 返回数据对象 data */
    private T data;
    
    public Result() {
    }
    
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        return result;
    }
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setData(data);
        return result;
    }
    
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setMessage(message);
        result.setCode(500);
        return result;
    }
    
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setMessage(message);
        result.setCode(code);
        return result;
    }

    // getter和setter方法
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
