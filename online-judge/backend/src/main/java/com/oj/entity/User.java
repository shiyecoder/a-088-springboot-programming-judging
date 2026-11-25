package com.oj.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体
 */
@Data
public class User {
    private Long id;
    private String username;     // 用户名
    private String password;     // 密码(加密)
    private String realName;     // 真实姓名
    private String role;         // 角色:admin/teacher/student
    private String gender;       // 性别
    private String phone;        // 电话
    private String email;        // 邮箱
    private String avatar;       // 头像
    private Integer status;      // 状态:1正常 0禁用
    private Date createTime;     // 创建时间
    private Date updateTime;     // 更新时间
}
