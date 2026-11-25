package com.oj.judge;

import lombok.Data;

/**
 * 判题结果封装
 */
@Data
public class JudgeResult {
    /** 状态：AC/WA/CE/TLE/MLE/RE */
    private String status = "WA";
    private Integer score = 0;
    private Integer timeUsed = 0;
    private Integer memoryUsed = 0;
    private String compileInfo;
    private String runInfo;
    private String errorDetail;
}
