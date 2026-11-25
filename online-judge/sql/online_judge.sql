-- ============================================================
-- 基于SpringBoot的在线编程与自动判题系统 数据库脚本
-- 数据库：MySQL 8.0   字符集：utf8mb4
-- 说明：包含建库、建表、以及充足的、创建时间真实分散的测试数据
-- 所有用户初始密码均为 123456（BCrypt 加密存储）
-- ============================================================

DROP DATABASE IF EXISTS online_judge;
CREATE DATABASE online_judge DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE online_judge;

-- ============================================================
-- 1. 用户表 sys_user
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT '角色:admin/teacher/student',
    gender      VARCHAR(10)  DEFAULT '男' COMMENT '性别',
    phone       VARCHAR(20)  COMMENT '联系电话',
    email       VARCHAR(50)  COMMENT '邮箱',
    avatar      VARCHAR(255) COMMENT '头像',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态:1正常 0禁用',
    create_time DATETIME     COMMENT '创建时间',
    update_time DATETIME     COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 统一密码：123456 -> BCrypt
SET @pwd = '$2b$10$h0QYwPIRqkN3FwaXJmvY0udSQmRbH3Z80XBnRiBn7HT3TnUrcrA2G';

INSERT INTO sys_user (username, password, real_name, role, gender, phone, email, status, create_time, update_time) VALUES
('admin',    @pwd, '系统管理员', 'admin',   '男', '13800000001', 'admin@oj.com',    1, '2025-01-05 09:12:33', '2025-01-05 09:12:33'),
('teacher1', @pwd, '王昊',       'teacher', '男', '13800000002', 'wanghao@oj.com',  1, '2025-01-08 10:25:10', '2025-02-10 14:00:00'),
('teacher2', @pwd, '李静',       'teacher', '女', '13800000003', 'lijing@oj.com',   1, '2025-02-15 11:30:45', '2025-02-15 11:30:45'),
('teacher3', @pwd, '赵明',       'teacher', '男', '13800000004', 'zhaoming@oj.com', 1, '2025-03-02 08:40:12', '2025-03-02 08:40:12'),
('student1', @pwd, '宋方瑞',     'student', '男', '13900000001', 'songfr@oj.com',   1, '2025-02-20 14:18:00', '2025-04-11 09:00:00'),
('student2', @pwd, '陈晓',       'student', '女', '13900000002', 'chenx@oj.com',    1, '2025-02-22 15:22:30', '2025-02-22 15:22:30'),
('student3', @pwd, '刘洋',       'student', '男', '13900000003', 'liuy@oj.com',     1, '2025-03-01 09:05:00', '2025-03-01 09:05:00'),
('student4', @pwd, '黄蓉',       'student', '女', '13900000004', 'huangr@oj.com',   1, '2025-03-05 16:40:20', '2025-03-05 16:40:20'),
('student5', @pwd, '周杰',       'student', '男', '13900000005', 'zhouj@oj.com',    1, '2025-03-12 10:11:11', '2025-03-12 10:11:11'),
('student6', @pwd, '吴敏',       'student', '女', '13900000006', 'wum@oj.com',      1, '2025-03-18 13:25:50', '2025-03-18 13:25:50'),
('student7', @pwd, '郑强',       'student', '男', '13900000007', 'zhengq@oj.com',   1, '2025-03-25 08:50:00', '2025-03-25 08:50:00'),
('student8', @pwd, '孙丽',       'student', '女', '13900000008', 'sunl@oj.com',     0, '2025-04-02 11:33:00', '2025-04-20 10:00:00'),
('student9', @pwd, '马涛',       'student', '男', '13900000009', 'mat@oj.com',      1, '2025-04-10 14:00:00', '2025-04-10 14:00:00'),
('student10',@pwd, '林芳',       'student', '女', '13900000010', 'linf@oj.com',     1, '2025-04-15 09:45:00', '2025-04-15 09:45:00'),
('student11',@pwd, '高翔',       'student', '男', '13900000011', 'gaox@oj.com',     1, '2025-05-01 10:20:00', '2025-05-01 10:20:00'),
('student12',@pwd, '何静',       'student', '女', '13900000012', 'hej@oj.com',      1, '2025-05-08 16:10:00', '2025-05-08 16:10:00');

-- ============================================================
-- 2. 角色表 sys_role
-- ============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

INSERT INTO sys_role (role_name, role_key, description, create_time) VALUES
('管理员', 'admin',   '系统超级管理员，拥有全部权限', '2025-01-05 09:00:00'),
('教师',   'teacher', '教师角色，负责题目与用例管理', '2025-01-05 09:01:00'),
('学生',   'student', '学生角色，在线编程与提交',     '2025-01-05 09:02:00');

-- ============================================================
-- 3. 菜单表 sys_menu
-- menu_type: M=目录 C=菜单   hidden:1隐藏 0显示
-- ============================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id   BIGINT NOT NULL DEFAULT 0 COMMENT '父菜单ID',
    menu_name   VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path        VARCHAR(100) COMMENT '前端路由路径',
    component   VARCHAR(150) COMMENT '前端组件',
    icon        VARCHAR(50)  COMMENT '图标',
    menu_type   VARCHAR(2)   DEFAULT 'C' COMMENT '类型:M目录 C菜单',
    perms       VARCHAR(100) COMMENT '权限标识',
    order_num   INT DEFAULT 0 COMMENT '排序',
    hidden      TINYINT DEFAULT 0 COMMENT '是否隐藏:1隐藏 0显示',
    create_time DATETIME COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, menu_type, perms, order_num, hidden, create_time) VALUES
(1,  0, '首页',       '/dashboard',   'dashboard/index',       'HomeFilled',  'C', 'dashboard',      1, 0, '2025-01-05 09:00:00'),
(2,  0, '题目管理',   '/problem',     'problem/index',         'Document',    'C', 'problem:list',   2, 0, '2025-01-05 09:00:00'),
(3,  0, '在线编程',   '/coding',      'coding/index',          'Monitor',     'C', 'coding:list',    3, 0, '2025-01-05 09:00:00'),
(4,  0, '提交记录',   '/submission',  'submission/index',      'Tickets',     'C', 'submission:list',4, 0, '2025-01-05 09:00:00'),
(5,  0, '用户管理',   '/system/user', 'system/user/index',     'User',        'C', 'system:user',    5, 0, '2025-01-05 09:00:00'),
(6,  0, '角色管理',   '/system/role', 'system/role/index',     'UserFilled',  'C', 'system:role',    6, 0, '2025-01-05 09:00:00'),
(7,  0, '菜单管理',   '/system/menu', 'system/menu/index',     'Menu',        'C', 'system:menu',    7, 1, '2025-01-05 09:00:00'),
(8,  0, '个人信息',   '/profile',     'profile/index',         'Avatar',      'C', 'profile',        9, 1, '2025-01-05 09:00:00');

-- ============================================================
-- 4. 角色菜单关联表 sys_role_menu
-- ============================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 管理员(role_id=1)：全部菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8);
-- 教师(role_id=2)：首页/题目/提交记录/个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,2),(2,4),(2,8);
-- 学生(role_id=3)：首页/在线编程/提交记录/个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,3),(3,4),(3,8);

-- ============================================================
-- 5. 题目表 problem
-- ============================================================
DROP TABLE IF EXISTS problem;
CREATE TABLE problem (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    title         VARCHAR(150) NOT NULL COMMENT '题目标题',
    description   TEXT COMMENT '题目描述',
    difficulty    VARCHAR(10) DEFAULT '简单' COMMENT '难度:简单/中等/困难',
    tags          VARCHAR(150) COMMENT '知识点标签',
    languages     VARCHAR(100) DEFAULT 'java,python,cpp,c' COMMENT '支持语言',
    time_limit    INT DEFAULT 1000 COMMENT '时间限制(ms)',
    memory_limit  INT DEFAULT 256 COMMENT '内存限制(MB)',
    sample_input  TEXT COMMENT '示例输入',
    sample_output TEXT COMMENT '示例输出',
    status        TINYINT DEFAULT 1 COMMENT '状态:1上架 0下架',
    creator_id    BIGINT COMMENT '创建人ID',
    create_time   DATETIME COMMENT '创建时间',
    update_time   DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

INSERT INTO problem (title, description, difficulty, tags, languages, time_limit, memory_limit, sample_input, sample_output, status, creator_id, create_time, update_time) VALUES
('A+B 问题', '输入两个整数 a 和 b，输出它们的和。', '简单', '基础,输入输出', 'java,python,cpp,c', 1000, 256, '1 2', '3', 1, 2, '2025-02-12 09:30:00', '2025-02-12 09:30:00'),
('两数之和', '给定一个整数数组和目标值，返回和为目标值的两个数的下标。', '中等', '数组,哈希表', 'java,python,cpp', 1000, 256, '2 7 11 15\n9', '0 1', 1, 2, '2025-02-18 10:00:00', '2025-02-18 10:00:00'),
('斐波那契数列', '输入 n，输出第 n 项斐波那契数列的值（n 从 1 开始）。', '简单', '递归,动态规划', 'java,python,cpp,c', 1000, 256, '10', '55', 1, 2, '2025-02-25 14:20:00', '2025-03-01 09:00:00'),
('反转字符串', '输入一个字符串，输出反转后的字符串。', '简单', '字符串', 'java,python,cpp', 1000, 256, 'hello', 'olleh', 1, 3, '2025-03-03 11:15:00', '2025-03-03 11:15:00'),
('求最大值', '输入 n 个整数，输出其中的最大值。', '简单', '数组,遍历', 'java,python,cpp,c', 1000, 256, '5\n3 7 2 9 4', '9', 1, 3, '2025-03-10 08:45:00', '2025-03-10 08:45:00'),
('冒泡排序', '输入 n 个整数，按从小到大排序后输出。', '中等', '排序,数组', 'java,python,cpp', 2000, 256, '5\n5 2 8 1 9', '1 2 5 8 9', 1, 2, '2025-03-15 16:30:00', '2025-03-15 16:30:00'),
('判断素数', '输入一个整数 n，判断是否为素数，是输出 YES 否则 NO。', '简单', '数学,质数', 'java,python,cpp,c', 1000, 256, '7', 'YES', 1, 3, '2025-03-20 10:20:00', '2025-03-20 10:20:00'),
('阶乘计算', '输入 n，计算 n 的阶乘。', '简单', '递归,数学', 'java,python,cpp', 1000, 256, '5', '120', 1, 2, '2025-03-28 13:50:00', '2025-03-28 13:50:00'),
('二分查找', '在有序数组中查找目标值，返回下标，不存在返回 -1。', '中等', '查找,二分', 'java,python,cpp', 1000, 256, '5\n1 3 5 7 9\n7', '3', 1, 4, '2025-04-05 09:10:00', '2025-04-05 09:10:00'),
('最长公共子序列', '给定两个字符串，求最长公共子序列的长度。', '困难', '动态规划,字符串', 'java,python,cpp', 3000, 512, 'abcde\nace', '3', 1, 4, '2025-04-12 15:40:00', '2025-04-12 15:40:00'),
('回文数判断', '判断一个整数是否为回文数。', '简单', '数学,字符串', 'java,python,cpp,c', 1000, 256, '121', 'YES', 1, 3, '2025-04-20 11:00:00', '2025-04-20 11:00:00'),
('括号匹配', '判断给定字符串中的括号是否匹配。', '中等', '栈,字符串', 'java,python,cpp', 1000, 256, '()[]{}', 'YES', 1, 2, '2025-05-02 10:30:00', '2025-05-02 10:30:00'),
('快速幂', '计算 a 的 b 次方对 1000000007 取模的结果。', '困难', '数学,快速幂', 'java,python,cpp', 1000, 256, '2 10', '1024', 1, 4, '2025-05-10 14:15:00', '2025-05-10 14:15:00'),
('统计单词数', '输入一行文本，统计单词个数（空格分隔）。', '简单', '字符串,模拟', 'java,python,cpp', 1000, 256, 'hello world oj', '3', 1, 3, '2025-05-18 09:25:00', '2025-05-18 09:25:00');

-- ============================================================
-- 6. 测试用例表 test_case
-- ============================================================
DROP TABLE IF EXISTS test_case;
CREATE TABLE test_case (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用例ID',
    problem_id    BIGINT NOT NULL COMMENT '题目ID',
    input_data    TEXT COMMENT '输入数据',
    expected_output TEXT COMMENT '预期输出',
    status        TINYINT DEFAULT 1 COMMENT '状态:1启用 0禁用',
    create_time   DATETIME COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试用例表';

INSERT INTO test_case (problem_id, input_data, expected_output, status, create_time) VALUES
(1, '1 2', '3', 1, '2025-02-12 09:35:00'),
(1, '100 200', '300', 1, '2025-02-12 09:36:00'),
(1, '-5 5', '0', 1, '2025-02-12 09:37:00'),
(2, '2 7 11 15\n9', '0 1', 1, '2025-02-18 10:05:00'),
(2, '3 2 4\n6', '1 2', 1, '2025-02-18 10:06:00'),
(3, '10', '55', 1, '2025-02-25 14:25:00'),
(3, '1', '1', 1, '2025-02-25 14:26:00'),
(3, '15', '610', 1, '2025-02-25 14:27:00'),
(4, 'hello', 'olleh', 1, '2025-03-03 11:20:00'),
(4, 'abc', 'cba', 1, '2025-03-03 11:21:00'),
(5, '5\n3 7 2 9 4', '9', 1, '2025-03-10 08:50:00'),
(5, '3\n1 1 1', '1', 1, '2025-03-10 08:51:00'),
(6, '5\n5 2 8 1 9', '1 2 5 8 9', 1, '2025-03-15 16:35:00'),
(7, '7', 'YES', 1, '2025-03-20 10:25:00'),
(7, '8', 'NO', 1, '2025-03-20 10:26:00'),
(8, '5', '120', 1, '2025-03-28 13:55:00'),
(8, '0', '1', 1, '2025-03-28 13:56:00'),
(9, '5\n1 3 5 7 9\n7', '3', 1, '2025-04-05 09:15:00'),
(10, 'abcde\nace', '3', 1, '2025-04-12 15:45:00'),
(11, '121', 'YES', 1, '2025-04-20 11:05:00'),
(11, '123', 'NO', 1, '2025-04-20 11:06:00'),
(12, '()[]{}', 'YES', 1, '2025-05-02 10:35:00'),
(12, '([)]', 'NO', 1, '2025-05-02 10:36:00'),
(13, '2 10', '1024', 1, '2025-05-10 14:20:00'),
(14, 'hello world oj', '3', 1, '2025-05-18 09:30:00');

-- ============================================================
-- 7. 提交记录表 submission
-- status: pending/judging/AC/WA/CE/TLE/MLE/RE
-- ============================================================
DROP TABLE IF EXISTS submission;
CREATE TABLE submission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '提交ID',
    user_id     BIGINT NOT NULL COMMENT '用户ID',
    problem_id  BIGINT NOT NULL COMMENT '题目ID',
    language    VARCHAR(20) COMMENT '编程语言',
    code        TEXT COMMENT '代码内容',
    status      VARCHAR(20) DEFAULT 'pending' COMMENT '判题状态',
    score       INT DEFAULT 0 COMMENT '得分',
    time_used   INT DEFAULT 0 COMMENT '运行耗时(ms)',
    memory_used INT DEFAULT 0 COMMENT '内存占用(KB)',
    create_time DATETIME COMMENT '提交时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提交记录表';

INSERT INTO submission (user_id, problem_id, language, code, status, score, time_used, memory_used, create_time) VALUES
(5,  1, 'python', 'a,b=map(int,input().split())\nprint(a+b)', 'AC', 100, 35, 8120, '2025-02-21 10:00:00'),
(5,  3, 'python', 'n=int(input())\na,b=0,1\nfor _ in range(n):\n    a,b=b,a+b\nprint(a)', 'AC', 100, 42, 8200, '2025-02-26 15:30:00'),
(6,  1, 'java',   'import java.util.*; public class Main{public static void main(String[] a){Scanner s=new Scanner(System.in);System.out.println(s.nextInt()+s.nextInt());}}', 'AC', 100, 280, 25600, '2025-02-23 09:20:00'),
(6,  4, 'python', "print(input()[::-1])", 'AC', 100, 30, 8000, '2025-03-04 11:00:00'),
(7,  5, 'python', 'n=int(input())\nprint(max(map(int,input().split())))', 'AC', 100, 33, 8100, '2025-03-11 14:10:00'),
(7,  7, 'python', 'n=int(input())\nprint("YES" if all(n%i for i in range(2,n)) and n>1 else "NO")', 'AC', 100, 38, 8050, '2025-03-21 16:40:00'),
(8,  1, 'python', 'a,b=map(int,input().split())\nprint(a-b)', 'WA', 0, 31, 8000, '2025-03-06 10:15:00'),
(9,  3, 'python', 'n=int(input())\nprint(n)', 'WA', 0, 29, 8000, '2025-04-11 09:30:00'),
(9,  8, 'python', 'import math\nprint(math.factorial(int(input())))', 'AC', 100, 36, 8300, '2025-04-13 10:00:00'),
(10, 1, 'cpp',    '#include<iostream>\nint main(){int a,b;std::cin>>a>>b;std::cout<<a+b;}', 'AC', 100, 120, 15000, '2025-04-16 11:20:00'),
(10, 11,'python', 's=input()\nprint("YES" if s==s[::-1] else "NO")', 'AC', 100, 32, 8000, '2025-04-21 13:00:00'),
(11, 2, 'python', 'nums=list(map(int,input().split()))\nt=int(input())\nfor i in range(len(nums)):\n    for j in range(i+1,len(nums)):\n        if nums[i]+nums[j]==t:print(i,j)', 'AC', 100, 45, 8400, '2025-05-03 10:30:00'),
(11, 1, 'python', 'a,b=map(int,input().split())\nprint(a+b+1)', 'WA', 0, 30, 8000, '2025-05-03 10:35:00'),
(12, 6, 'python', 'n=int(input())\narr=sorted(map(int,input().split()))\nprint(*arr)', 'AC', 100, 40, 8200, '2025-05-09 16:20:00'),
(12, 14,'python', 'print(len(input().split()))', 'AC', 100, 31, 8000, '2025-05-19 09:50:00'),
(13, 1, 'python', 'a,b=map(int,input().split())\nprint(a+b)', 'AC', 100, 34, 8100, '2025-05-20 14:00:00'),
(13, 7, 'python', 'while True:\n    pass', 'TLE', 0, 1000, 8500, '2025-05-22 15:00:00'),
(14, 1, 'python', 'a,b=map(int,input().split()\nprint(a+b)', 'CE', 0, 0, 0, '2025-05-25 10:00:00'),
(5,  12,'python', 's=input()\nstack=[]\nm={")":"(","]":"[","}":"{"}\nok=True\nfor c in s:\n    if c in "([{":stack.append(c)\n    elif not stack or stack.pop()!=m[c]:ok=False\nprint("YES" if ok and not stack else "NO")', 'AC', 100, 37, 8200, '2025-05-26 11:30:00'),
(6,  9, 'python', 'n=int(input())\narr=list(map(int,input().split()))\nt=int(input())\nprint(arr.index(t) if t in arr else -1)', 'AC', 100, 39, 8300, '2025-05-28 09:15:00');

-- ============================================================
-- 8. 判题日志表 judge_log
-- ============================================================
DROP TABLE IF EXISTS judge_log;
CREATE TABLE judge_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    submission_id BIGINT NOT NULL COMMENT '提交ID',
    compile_info  TEXT COMMENT '编译信息',
    run_info      TEXT COMMENT '运行信息',
    error_detail  TEXT COMMENT '错误详情',
    judge_time    DATETIME COMMENT '判题时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='判题日志表';

INSERT INTO judge_log (submission_id, compile_info, run_info, error_detail, judge_time) VALUES
(1, '编译成功', '通过 3/3 个测试用例', NULL, '2025-02-21 10:00:05'),
(2, '编译成功', '通过 3/3 个测试用例', NULL, '2025-02-26 15:30:06'),
(3, '编译成功', '通过 3/3 个测试用例', NULL, '2025-02-23 09:20:08'),
(7, '编译成功', '通过 0/3 个测试用例', '第1个用例: 期望 3, 实际 -1', '2025-03-06 10:15:03'),
(17,'编译成功', '运行超时', '执行时间超过 1000ms 限制', '2025-05-22 15:00:10'),
(18,'编译失败', NULL, 'SyntaxError: 括号不匹配 line 1', '2025-05-25 10:00:02');
