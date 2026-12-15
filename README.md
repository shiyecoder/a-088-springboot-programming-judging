# 基于SpringBoot+Vue的在线编程与自动判题系统的设计与实现

**项目编号** `A-088`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-088，基于SpringBoot+Vue的在线编程与自动判题系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一套面向高校程序设计课程教学的在线编程与自动判题平台，采用前后端分离架构。

后端以 SpringBoot 为核心框架，集成判题执行引擎。前端使用 Vue3 + ElementPlus + CodeMirror 构建交互界面。

系统覆盖用户管理、题目管理、在线编程、代码提交、自动判题、结果反馈、后台统计等核心功能，支持 Java、Python、C++、C 等多语言代码评测，可反馈编译错误(CE)、答案错误(WA)、答案正确(AC)、超时(TLE)、内存超限(MLE)、运行错误(RE)等多种判题结果。

#### 适用角色

- 为角色分配菜单（树形勾选），菜单按角色权限动态生效。
- 分配菜单时隐藏“菜单管理”选项（要求12）。

#### 核心功能

**用户认证模块**

- **注册**　填写用户名、密码、真实姓名等信息，校验用户名唯一性，密码加密(BCrypt)存储，默认分配学生角色，账号状态为正常。
- **登录**　用户名 + 密码登录，校验身份后通过 JWT 生成令牌，返回用户信息与角色标识。
- **身份校验**　JWT 令牌解析用户角色，根据角色权限拦截非法访问，实现菜单与接口隔离。

**个人信息模块（要求14）**

修改个人基本资料（真实姓名、性别、电话、邮箱）。上传头像（图片上传组件），上传完成后同步在右上角显示。

**用户管理模块（管理员）**

用户列表（分页、按用户名/角色/状态筛选）。启用/禁用用户（禁用后无法登录）。

**菜单管理模块（管理员）（要求8）**

新增、编辑、删除菜单（名称、路径、图标、父级、排序、类型）。“菜单管理”在菜单列表中隐藏（要求12）。

**题目管理模块（教师/管理员）**

- 题目列表（分页、按难度/知识点标签/编程语言/标题筛选）。
- **题目字段**　标题、描述、难度(简单/中等/困难)、知识点标签、支持语言、时间限制、内存限制、状态、创建人、创建/更新时间。

**自动判题模块**

- 代码提交后生成提交记录（初始状态“待判题”）。
- **判题引擎依次执行**　编译 → 运行 → 多测试用例比对 → 时间/内存检测 → 结果判定。
- 判题全过程信息写入判题日志（编译信息、运行信息、错误详情）。

**提交记录模块**

- **学生**　查看个人历史提交记录（分页），查看判题结果详情与代码。
- **教师/管理员**　查看全部学生提交记录（分页、多维度筛选）。

概览卡片（用户数、题目数、提交数、AC 率）。

- **展示列**　用户名 / 密码(BCrypt加密) / 真实姓名 / 角色:admin/teacher/student / 性别 / 联系电话 / 邮箱 / 头像。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。

#### 系统设计

- **判题**　本地进程沙箱执行（简化方案，保证可运行）。

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

#### 可演示的业务场景

**测试用例模块（教师/管理员）**

新增、编辑、删除用例（输入数据、预期输出、启用/禁用）。批量导入测试用例（JSON/CSV 文件，图片/文件上传组件）。禁用的用例判题时不参与评测。

## 界面截图

[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/01.jpg)
[![演示视频 00:17](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/02.jpg)

[![演示视频 00:34](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/03.jpg)
[![演示视频 00:54](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/04.jpg)

[![演示视频 01:13](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/05.jpg)
[![用户登录图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/06.jpg)

[![题目管理图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/07.jpg)
[![测试用例管理](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/08.jpg)

[![题目筛选与列表查询图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/09.jpg)
[![用户信息管理图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-088/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-088」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
