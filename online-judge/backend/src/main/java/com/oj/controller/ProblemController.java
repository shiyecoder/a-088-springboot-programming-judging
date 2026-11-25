package com.oj.controller;

import com.oj.common.PageResult;
import com.oj.common.Result;
import com.oj.common.UserContext;
import com.oj.entity.Problem;
import com.oj.service.ProblemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 题目控制器
 */
@RestController
@RequestMapping("/api/problem")
public class ProblemController {

    @Autowired
    private ProblemService problemService;

    @GetMapping("/page")
    public Result<PageResult<Problem>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String title,
                                            @RequestParam(required = false) String difficulty,
                                            @RequestParam(required = false) String tags,
                                            @RequestParam(required = false) Integer status) {
        return Result.success(problemService.page(pageNum, pageSize, title, difficulty, tags, status));
    }

    @GetMapping("/{id}")
    public Result<Problem> get(@PathVariable Long id) {
        return Result.success(problemService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Problem problem) {
        problem.setCreatorId(UserContext.getUserId());
        problemService.add(problem);
        return Result.success("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody Problem problem) {
        problemService.update(problem);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        problemService.delete(id);
        return Result.success("删除成功", null);
    }
}
