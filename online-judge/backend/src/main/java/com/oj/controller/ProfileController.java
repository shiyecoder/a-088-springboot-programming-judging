package com.oj.controller;

import com.oj.common.Result;
import com.oj.common.UserContext;
import com.oj.entity.User;
import com.oj.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 个人信息控制器（要求14）
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    /** 获取当前登录用户信息 */
    @GetMapping
    public Result<User> info() {
        return Result.success(userService.getById(UserContext.getUserId()));
    }

    /** 修改个人资料 */
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        user.setId(UserContext.getUserId());
        userService.updateProfile(user);
        return Result.success("个人信息已更新", null);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(UserContext.getUserId(), body.get("oldPassword"), body.get("newPassword"));
        return Result.success("密码修改成功", null);
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody Map<String, String> body) {
        userService.updateAvatar(UserContext.getUserId(), body.get("avatar"));
        return Result.success("头像更新成功", null);
    }
}
