package com.oj.entity;

import lombok.Data;
import java.util.Date;

/**
 * 判题日志实体
 */
@Data
public class JudgeLog {
    private Long id;
    private Long submissionId;     // 提交ID
    private String compileInfo;    // 编译信息
    private String runInfo;        // 运行信息
    private String errorDetail;    // 错误详情
    private Date judgeTime;        // 判题时间
}
