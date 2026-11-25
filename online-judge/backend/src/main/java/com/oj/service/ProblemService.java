package com.oj.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.PageResult;
import com.oj.entity.Problem;
import com.oj.mapper.ProblemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 题目服务
 */
@Service
public class ProblemService {

    @Autowired
    private ProblemMapper problemMapper;

    public PageResult<Problem> page(int pageNum, int pageSize, String title, String difficulty, String tags, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Problem> list = problemMapper.selectList(title, difficulty, tags, status);
        PageInfo<Problem> info = new PageInfo<>(list);
        return new PageResult<>(info.getTotal(), list);
    }

    public Problem getById(Long id) {
        return problemMapper.selectById(id);
    }

    public void add(Problem problem) {
        problem.setCreateTime(new Date());
        problem.setUpdateTime(new Date());
        if (problem.getStatus() == null) problem.setStatus(1);
        problemMapper.insert(problem);
    }

    public void update(Problem problem) {
        problem.setUpdateTime(new Date());
        problemMapper.update(problem);
    }

    public void delete(Long id) {
        problemMapper.deleteById(id);
    }
}
