package com.oj.controller;

import com.oj.common.PageResult;
import com.oj.common.Result;
import com.oj.common.UserContext;
import com.oj.entity.JudgeLog;
import com.oj.entity.Submission;
import com.oj.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 提交记录与判题控制器
 */
@RestController
@RequestMapping("/api/submission")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    @GetMapping("/page")
    public Result<PageResult<Submission>> page(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               @RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) Long problemId,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String language) {
        return Result.success(submissionService.page(pageNum, pageSize, userId, problemId, status, language));
    }

    /** 我的提交（学生） */
    @GetMapping("/my")
    public Result<PageResult<Submission>> my(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) Long problemId,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) String language) {
        return Result.success(submissionService.page(pageNum, pageSize, UserContext.getUserId(), problemId, status, language));
    }

    @GetMapping("/{id}")
    public Result<Submission> get(@PathVariable Long id) {
        return Result.success(submissionService.getById(id));
    }

    /** 提交详情 + 判题日志 */
    @GetMapping("/{id}/detail")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> data = new HashMap<>();
        data.put("submission", submissionService.getById(id));
        data.put("log", submissionService.getLog(id));
        return Result.success(data);
    }

    /** 提交代码判题 */
    @PostMapping
    public Result<Long> submit(@RequestBody Submission submission) {
        submission.setUserId(UserContext.getUserId());
        Long id = submissionService.submit(submission);
        return Result.success("提交成功，正在判题", id);
    }
}
