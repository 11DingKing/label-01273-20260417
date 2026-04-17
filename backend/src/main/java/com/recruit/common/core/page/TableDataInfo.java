package com.recruit.common.core.page;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 表格分页数据对象
 *
 * @author Recruit
 */
@Data
@NoArgsConstructor
public class TableDataInfo<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 列表数据 */
    private List<T> rows;

    /** 消息状态码 */
    private int code;

    /** 消息内容 */
    private String msg;

    /**
     * 分页
     */
    public TableDataInfo(List<T> list, long total) {
        this.rows = list;
        this.total = total;
        this.code = 200;
        this.msg = "查询成功";
    }

    /**
     * 成功
     */
    public static <T> TableDataInfo<T> success(List<T> list, long total) {
        return new TableDataInfo<>(list, total);
    }

    /**
     * 失败
     */
    public static <T> TableDataInfo<T> error() {
        TableDataInfo<T> rspData = new TableDataInfo<>();
        rspData.setCode(500);
        rspData.setMsg("查询失败");
        return rspData;
    }
}
