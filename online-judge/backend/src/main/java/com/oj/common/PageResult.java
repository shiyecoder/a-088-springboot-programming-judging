package com.oj.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果封装（要求3：所有列表分页）
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> {
    /** 总记录数 */
    private Long total;
    /** 当前页数据列表 */
    private List<T> records;

    public PageResult(Long total, List<T> records) {
        this.total = total;
        this.records = records;
    }
}
