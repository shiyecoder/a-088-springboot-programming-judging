package com.oj.mapper;

import com.oj.entity.Problem;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 题目 Mapper
 */
public interface ProblemMapper {

    /** 条件分页查询 */
    List<Problem> selectList(@Param("title") String title,
                             @Param("difficulty") String difficulty,
                             @Param("tags") String tags,
                             @Param("status") Integer status);

    Problem selectById(@Param("id") Long id);

    int insert(Problem problem);

    int update(Problem problem);

    int deleteById(@Param("id") Long id);

    long countAll();

    /** 按难度统计 */
    List<Map<String, Object>> countByDifficulty();
}
