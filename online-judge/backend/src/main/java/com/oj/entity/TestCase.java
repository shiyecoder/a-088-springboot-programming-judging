package com.oj.entity;

import lombok.Data;
import java.util.Date;

/**
 * 测试用例实体
 */
@Data
public class TestCase {
    private Long id;
    private Long problemId;        // 题目ID
    private String inputData;      // 输入数据
    private String expectedOutput; // 预期输出
    private Integer status;        // 状态:1启用 0禁用
    private Date createTime;       // 创建时间
}
