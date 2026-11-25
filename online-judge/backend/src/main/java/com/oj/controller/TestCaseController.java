package com.oj.controller;

import com.oj.common.PageResult;
import com.oj.common.Result;
import com.oj.entity.TestCase;
import com.oj.service.TestCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测试用例控制器
 */
@RestController
@RequestMapping("/api/testcase")
public class TestCaseController {

    @Autowired
    private TestCaseService testCaseService;

    @GetMapping("/page")
    public Result<PageResult<TestCase>> page(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam Long problemId) {
        return Result.success(testCaseService.page(pageNum, pageSize, problemId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody TestCase tc) {
        testCaseService.add(tc);
        return Result.success("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody TestCase tc) {
        testCaseService.update(tc);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        testCaseService.delete(id);
        return Result.success("删除成功", null);
    }

    /** 批量导入测试用例 */
    @PostMapping("/import/{problemId}")
    public Result<Void> batchImport(@PathVariable Long problemId, @RequestBody List<TestCase> list) {
        int count = testCaseService.batchImport(problemId, list);
        return Result.success("成功导入 " + count + " 条测试用例", null);
    }
}
