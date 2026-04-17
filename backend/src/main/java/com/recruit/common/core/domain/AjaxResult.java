package com.recruit.common.core.domain;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 统一响应结果
 *
 * @author Recruit
 */
public class AjaxResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;

    /** 消息 */
    private String msg;

    /** 数据 */
    private Object data;

    /** 时间戳 */
    private long timestamp;

    /** 成功状态码 */
    public static final int SUCCESS = 200;

    /** 失败状态码 */
    public static final int ERROR = 500;

    public AjaxResult() {
        this.timestamp = System.currentTimeMillis();
    }

    public AjaxResult(int code, String msg) {
        this.code = code;
        this.msg = msg;
        this.timestamp = System.currentTimeMillis();
    }

    public AjaxResult(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功
     */
    public static AjaxResult success() {
        return new AjaxResult(SUCCESS, "操作成功");
    }

    /**
     * 成功
     */
    public static AjaxResult success(String msg) {
        return new AjaxResult(SUCCESS, msg);
    }

    /**
     * 成功
     */
    public static AjaxResult success(Object data) {
        return new AjaxResult(SUCCESS, "操作成功", data);
    }

    /**
     * 成功
     */
    public static AjaxResult success(String msg, Object data) {
        return new AjaxResult(SUCCESS, msg, data);
    }

    /**
     * 失败
     */
    public static AjaxResult error() {
        return new AjaxResult(ERROR, "操作失败");
    }

    /**
     * 失败
     */
    public static AjaxResult error(String msg) {
        return new AjaxResult(ERROR, msg);
    }

    /**
     * 失败
     */
    public static AjaxResult error(int code, String msg) {
        return new AjaxResult(code, msg);
    }

    /**
     * 返回警告消息
     */
    public static AjaxResult warn(String msg) {
        return new AjaxResult(601, msg);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 链式设置数据
     */
    public AjaxResult put(String key, Object value) {
        if (this.data == null) {
            this.data = new HashMap<String, Object>();
        }
        if (this.data instanceof Map) {
            ((Map<String, Object>) this.data).put(key, value);
        }
        return this;
    }
}
