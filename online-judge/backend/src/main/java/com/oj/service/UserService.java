package com.oj.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.BusinessException;
import com.oj.common.PageResult;
import com.oj.entity.User;
import com.oj.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户服务
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /** 分页查询用户列表 */
    public PageResult<User> page(int pageNum, int pageSize, String username, String role, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectList(username, role, status);
        PageInfo<User> info = new PageInfo<>(list);
        // 脱敏：不返回密码
        list.forEach(u -> u.setPassword(null));
        return new PageResult<>(info.getTotal(), list);
    }

    public User getById(Long id) {
        User u = userMapper.selectById(id);
        if (u != null) u.setPassword(null);
        return u;
    }

    /** 新增用户 */
    public void add(User user) {
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) user.setStatus(1);
        if (user.getRole() == null) user.setRole("student");
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        userMapper.insert(user);
    }

    /** 更新用户（不更新密码） */
    public void update(User user) {
        user.setPassword(null);
        user.setUpdateTime(new Date());
        userMapper.update(user);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    /** 重置密码为 123456 */
    public void resetPassword(Long id) {
        User u = new User();
        u.setId(id);
        u.setPassword(passwordEncoder.encode("123456"));
        u.setUpdateTime(new Date());
        userMapper.update(u);
    }

    /** 修改个人信息 */
    public void updateProfile(User user) {
        user.setRole(null);
        user.setStatus(null);
        user.setUsername(null);
        user.setPassword(null);
        user.setUpdateTime(new Date());
        userMapper.update(user);
    }

    /** 修改密码 */
    public void changePassword(Long id, String oldPwd, String newPwd) {
        User u = userMapper.selectById(id);
        if (u == null || !passwordEncoder.matches(oldPwd, u.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        User upd = new User();
        upd.setId(id);
        upd.setPassword(passwordEncoder.encode(newPwd));
        upd.setUpdateTime(new Date());
        userMapper.update(upd);
    }

    /** 更新头像 */
    public void updateAvatar(Long id, String avatar) {
        User u = new User();
        u.setId(id);
        u.setAvatar(avatar);
        u.setUpdateTime(new Date());
        userMapper.update(u);
    }
}
