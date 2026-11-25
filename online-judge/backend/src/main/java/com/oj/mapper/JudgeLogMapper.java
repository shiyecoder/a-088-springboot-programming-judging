package com.oj.mapper;

import com.oj.entity.JudgeLog;
import org.apache.ibatis.annotations.Param;

/**
 * 判题日志 Mapper
 */
public interface JudgeLogMapper {

    int insert(JudgeLog log);

    /** 根据提交ID查询日志 */
    JudgeLog selectBySubmissionId(@Param("submissionId") Long submissionId);
}
