package com.oj.service;

import com.oj.mapper.ProblemMapper;
import com.oj.mapper.SubmissionMapper;
import com.oj.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页数据统计服务（要求2：5-7 个图表）
 */
@Service
public class DashboardService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProblemMapper problemMapper;
    @Autowired
    private SubmissionMapper submissionMapper;

    /** 汇总首页所有统计数据 */
    public Map<String, Object> getStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 1. 概览卡片
        long totalUser = userMapper.countAll();
        long totalProblem = problemMapper.countAll();
        long totalSubmission = submissionMapper.countAll();
        long acCount = submissionMapper.countAc();
        Map<String, Object> overview = new HashMap<>();
        overview.put("userCount", totalUser);
        overview.put("problemCount", totalProblem);
        overview.put("submissionCount", totalSubmission);
        // AC 率
        double acRate = totalSubmission == 0 ? 0 : Math.round(acCount * 10000.0 / totalSubmission) / 100.0;
        overview.put("acRate", acRate);
        data.put("overview", overview);

        // 2. 近 7 天提交趋势
        data.put("submitTrend", submissionMapper.countByDay(7));
        // 3. 判题结果分布
        data.put("statusDist", submissionMapper.countByStatus());
        // 4. 题目难度分布
        data.put("difficultyDist", problemMapper.countByDifficulty());
        // 5. 各语言提交占比
        data.put("languageDist", submissionMapper.countByLanguage());
        // 6. 活跃用户排行
        data.put("activeUsers", submissionMapper.rankActiveUsers(8));
        // 7. 角色分布
        List<Map<String, Object>> roleDist = new java.util.ArrayList<>();
        roleDist.add(buildItem("管理员", userMapper.countByRole("admin")));
        roleDist.add(buildItem("教师", userMapper.countByRole("teacher")));
        roleDist.add(buildItem("学生", userMapper.countByRole("student")));
        data.put("roleDist", roleDist);

        return data;
    }

    private Map<String, Object> buildItem(String name, long value) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("value", value);
        return m;
    }
}
