package com.oj.mapper;

import com.oj.entity.Submission;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 提交记录 Mapper
 */
public interface SubmissionMapper {

    /** 条件分页查询 */
    List<Submission> selectList(@Param("userId") Long userId,
                                @Param("problemId") Long problemId,
                                @Param("status") String status,
                                @Param("language") String language);

    Submission selectById(@Param("id") Long id);

    int insert(Submission submission);

    int update(Submission submission);

    long countAll();

    /** 按状态统计 */
    List<Map<String, Object>> countByStatus();

    /** 按语言统计 */
    List<Map<String, Object>> countByLanguage();

    /** 近 N 天提交趋势 */
    List<Map<String, Object>> countByDay(@Param("days") int days);

    /** 活跃用户提交排行 */
    List<Map<String, Object>> rankActiveUsers(@Param("limit") int limit);

    /** AC 数量 */
    long countAc();
}
