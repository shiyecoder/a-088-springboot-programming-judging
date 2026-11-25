package com.oj.entity;

import lombok.Data;
import java.util.Date;

/**
 * 提交记录实体
 */
@Data
public class Submission {
    private Long id;
    private Long userId;           // 用户ID
    private Long problemId;        // 题目ID
    private String language;       // 编程语言
    private String code;           // 代码内容
    private String status;         // 判题状态 pending/judging/AC/WA/CE/TLE/MLE/RE
    private Integer score;         // 得分
    private Integer timeUsed;      // 运行耗时(ms)
    private Integer memoryUsed;    // 内存占用(KB)
    private Date createTime;       // 提交时间
    /** 用户姓名（非数据库字段） */
    private String userName;
    /** 题目标题（非数据库字段） */
    private String problemTitle;
}
