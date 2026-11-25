package com.oj.entity;

import lombok.Data;
import java.util.Date;

/**
 * 题目实体
 */
@Data
public class Problem {
    private Long id;
    private String title;          // 标题
    private String description;    // 描述
    private String difficulty;     // 难度:简单/中等/困难
    private String tags;           // 知识点标签
    private String languages;      // 支持语言
    private Integer timeLimit;     // 时间限制(ms)
    private Integer memoryLimit;   // 内存限制(MB)
    private String sampleInput;    // 示例输入
    private String sampleOutput;   // 示例输出
    private Integer status;        // 状态:1上架 0下架
    private Long creatorId;        // 创建人ID
    private Date createTime;       // 创建时间
    private Date updateTime;       // 更新时间
    /** 创建人姓名（非数据库字段） */
    private String creatorName;
}
