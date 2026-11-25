package com.oj.mapper;

import com.oj.entity.TestCase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测试用例 Mapper
 */
public interface TestCaseMapper {

    /** 按题目分页查询 */
    List<TestCase> selectByProblemId(@Param("problemId") Long problemId);

    /** 查询题目启用的用例（判题用） */
    List<TestCase> selectEnabledByProblemId(@Param("problemId") Long problemId);

    TestCase selectById(@Param("id") Long id);

    int insert(TestCase testCase);

    int update(TestCase testCase);

    int deleteById(@Param("id") Long id);
}
