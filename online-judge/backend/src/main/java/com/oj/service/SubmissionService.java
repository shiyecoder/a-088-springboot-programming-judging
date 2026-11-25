package com.oj.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.PageResult;
import com.oj.entity.JudgeLog;
import com.oj.entity.Problem;
import com.oj.entity.Submission;
import com.oj.entity.TestCase;
import com.oj.judge.JudgeEngine;
import com.oj.judge.JudgeResult;
import com.oj.mapper.JudgeLogMapper;
import com.oj.mapper.ProblemMapper;
import com.oj.mapper.SubmissionMapper;
import com.oj.mapper.TestCaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 提交记录与判题服务
 * <p>
 * 模拟论文中的"异步判题"：提交后立即返回，judge() 异步执行（线程池），
 * 前端通过轮询提交详情获取最终判题结果。
 */
@Service
public class SubmissionService {

    @Autowired
    private SubmissionMapper submissionMapper;
    @Autowired
    private ProblemMapper problemMapper;
    @Autowired
    private TestCaseMapper testCaseMapper;
    @Autowired
    private JudgeLogMapper judgeLogMapper;
    @Autowired
    private JudgeEngine judgeEngine;

    public PageResult<Submission> page(int pageNum, int pageSize, Long userId, Long problemId, String status, String language) {
        PageHelper.startPage(pageNum, pageSize);
        List<Submission> list = submissionMapper.selectList(userId, problemId, status, language);
        PageInfo<Submission> info = new PageInfo<>(list);
        // 列表不返回完整代码，减小体积
        list.forEach(s -> s.setCode(null));
        return new PageResult<>(info.getTotal(), list);
    }

    public Submission getById(Long id) {
        return submissionMapper.selectById(id);
    }

    public JudgeLog getLog(Long submissionId) {
        return judgeLogMapper.selectBySubmissionId(submissionId);
    }

    /**
     * 提交代码：先落库（pending），再异步判题，返回提交ID
     */
    public Long submit(Submission submission) {
        submission.setStatus("pending");
        submission.setScore(0);
        submission.setTimeUsed(0);
        submission.setMemoryUsed(0);
        submission.setCreateTime(new Date());
        submissionMapper.insert(submission);
        // 异步判题（解耦提交与判题）
        asyncJudge(submission.getId());
        return submission.getId();
    }

    /** 异步判题任务 */
    @Async
    public void asyncJudge(Long submissionId) {
        Submission submission = submissionMapper.selectById(submissionId);
        if (submission == null) return;
        // 标记判题中
        Submission judging = new Submission();
        judging.setId(submissionId);
        judging.setStatus("judging");
        submissionMapper.update(judging);

        Problem problem = problemMapper.selectById(submission.getProblemId());
        int timeLimit = problem != null && problem.getTimeLimit() != null ? problem.getTimeLimit() : 1000;
        List<TestCase> cases = testCaseMapper.selectEnabledByProblemId(submission.getProblemId());

        // 执行判题
        JudgeResult result = judgeEngine.judge(submission.getLanguage(), submission.getCode(), cases, timeLimit);

        // 更新提交结果
        Submission upd = new Submission();
        upd.setId(submissionId);
        upd.setStatus(result.getStatus());
        upd.setScore(result.getScore());
        upd.setTimeUsed(result.getTimeUsed());
        upd.setMemoryUsed(result.getMemoryUsed());
        submissionMapper.update(upd);

        // 写入判题日志
        JudgeLog log = new JudgeLog();
        log.setSubmissionId(submissionId);
        log.setCompileInfo(result.getCompileInfo());
        log.setRunInfo(result.getRunInfo());
        log.setErrorDetail(result.getErrorDetail());
        log.setJudgeTime(new Date());
        judgeLogMapper.insert(log);
    }
}
