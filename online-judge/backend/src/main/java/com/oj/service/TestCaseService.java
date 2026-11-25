package com.oj.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.PageResult;
import com.oj.entity.TestCase;
import com.oj.mapper.TestCaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 测试用例服务
 */
@Service
public class TestCaseService {

    @Autowired
    private TestCaseMapper testCaseMapper;

    public PageResult<TestCase> page(int pageNum, int pageSize, Long problemId) {
        PageHelper.startPage(pageNum, pageSize);
        List<TestCase> list = testCaseMapper.selectByProblemId(problemId);
        PageInfo<TestCase> info = new PageInfo<>(list);
        return new PageResult<>(info.getTotal(), list);
    }

    public void add(TestCase tc) {
        tc.setCreateTime(new Date());
        if (tc.getStatus() == null) tc.setStatus(1);
        testCaseMapper.insert(tc);
    }

    public void update(TestCase tc) {
        testCaseMapper.update(tc);
    }

    public void delete(Long id) {
        testCaseMapper.deleteById(id);
    }

    /** 批量导入测试用例 */
    public int batchImport(Long problemId, List<TestCase> list) {
        int count = 0;
        for (TestCase tc : list) {
            tc.setProblemId(problemId);
            tc.setCreateTime(new Date());
            if (tc.getStatus() == null) tc.setStatus(1);
            testCaseMapper.insert(tc);
            count++;
        }
        return count;
    }
}
