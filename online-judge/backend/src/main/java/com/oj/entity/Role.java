package com.oj.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 角色实体
 */
@Data
public class Role {
    private Long id;
    private String roleName;      // 角色名称
    private String roleKey;       // 角色标识
    private String description;   // 描述
    private Date createTime;      // 创建时间
    /** 该角色拥有的菜单ID列表（非数据库字段） */
    private List<Long> menuIds;
}
