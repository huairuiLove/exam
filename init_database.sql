-- ============================================
-- 考试管理系统 - 数据库初始化脚本
-- 版本：1.0
-- 作者：山东大学 软件学院 第七组
-- 日期：2024年
-- ============================================

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS java_1_02 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE java_1_02;

-- 2. 删除旧表（如果存在）
DROP TABLE IF EXISTS exam_score;
DROP TABLE IF EXISTS exam_registration;
DROP TABLE IF EXISTS exam_room_plan;
DROP TABLE IF EXISTS exam_question;
DROP TABLE IF EXISTS exam;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS exam_room;
DROP TABLE IF EXISTS student_subject;
DROP TABLE IF EXISTS student_course;
DROP TABLE IF EXISTS subject_major_grade;
DROP TABLE IF EXISTS student_leave;
DROP TABLE IF EXISTS teacher_leave;
DROP TABLE IF EXISTS honor;
DROP TABLE IF EXISTS social_practice;
DROP TABLE IF EXISTS consumption;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS subject;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS family_member;
DROP TABLE IF EXISTS person;
DROP TABLE IF EXISTS user_type;
DROP TABLE IF EXISTS user;
DROP TABLE IF EXISTS dictionary_info;
DROP TABLE IF EXISTS modify_log;
DROP TABLE IF EXISTS request_log;

-- ============================================
-- 3. 创建基础数据表
-- ============================================

-- 3.1 用户类型表
CREATE TABLE user_type (
    user_type_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户类型ID',
    type_name VARCHAR(20) NOT NULL COMMENT '类型名称',
    type_code VARCHAR(20) NOT NULL COMMENT '类型代码',
    description VARCHAR(200) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户类型表';

-- 3.2 人员信息表
CREATE TABLE person (
    person_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '人员ID',
    num VARCHAR(20) NOT NULL UNIQUE COMMENT '学号/工号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender CHAR(1) DEFAULT '1' COMMENT '性别(1男2女)',
    birthday DATE COMMENT '出生日期',
    card VARCHAR(20) COMMENT '证件号码',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(200) COMMENT '地址',
    dept VARCHAR(100) COMMENT '院系',
    photo LONGBLOB COMMENT '照片',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_num (num),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员信息表';

-- 3.3 用户表
CREATE TABLE user (
    person_id INT PRIMARY KEY COMMENT '人员ID',
    user_type_id INT NOT NULL COMMENT '用户类型ID',
    user_name VARCHAR(20) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(60) NOT NULL COMMENT '密码(MD5加密)',
    login_count INT DEFAULT 0 COMMENT '登录次数',
    last_login_time VARCHAR(30) COMMENT '最后登录时间',
    create_time VARCHAR(30) COMMENT '创建时间',
    creator_id INT COMMENT '创建人ID',
    FOREIGN KEY (person_id) REFERENCES person(person_id),
    FOREIGN KEY (user_type_id) REFERENCES user_type(user_type_id),
    UNIQUE KEY uk_user_name (user_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3.4 学生表
CREATE TABLE student (
    person_id INT PRIMARY KEY COMMENT '人员ID',
    major VARCHAR(50) COMMENT '专业',
    class_name VARCHAR(50) COMMENT '班级',
    enrollment_year VARCHAR(10) COMMENT '入学年份',
    education VARCHAR(20) COMMENT '学历',
    FOREIGN KEY (person_id) REFERENCES person(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 3.5 教师表
CREATE TABLE teacher (
    person_id INT PRIMARY KEY COMMENT '人员ID',
    title VARCHAR(30) COMMENT '职称',
    department VARCHAR(100) COMMENT '所属部门',
    major VARCHAR(50) COMMENT '专业方向',
    FOREIGN KEY (person_id) REFERENCES person(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 3.6 家庭成员表
CREATE TABLE family_member (
    member_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '成员ID',
    person_id INT NOT NULL COMMENT '人员ID',
    relation VARCHAR(20) COMMENT '关系',
    name VARCHAR(50) COMMENT '姓名',
    gender CHAR(1) COMMENT '性别',
    age INT COMMENT '年龄',
    unit VARCHAR(100) COMMENT '工作单位',
    phone VARCHAR(20) COMMENT '联系电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (person_id) REFERENCES person(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家庭成员表';

-- ============================================
-- 4. 考试管理相关表
-- ============================================

-- 4.1 考试科目表
CREATE TABLE subject (
    subject_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '科目ID',
    num VARCHAR(20) NOT NULL UNIQUE COMMENT '科目编号',
    name VARCHAR(40) NOT NULL COMMENT '科目名称',
    credit DECIMAL(3,1) COMMENT '学分',
    hours INT COMMENT '学时',
    description VARCHAR(200) COMMENT '科目描述',
    create_time VARCHAR(30) COMMENT '创建时间',
    INDEX idx_num (num),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试科目表';

-- 4.2 题库表
CREATE TABLE question (
    question_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    subject_id INT COMMENT '所属科目ID',
    question_type VARCHAR(20) COMMENT '题目类型(choice填空判断简答)',
    difficulty VARCHAR(10) DEFAULT 'medium' COMMENT '难度(easymediumhard)',
    content TEXT NOT NULL COMMENT '题目内容',
    option_a VARCHAR(500) COMMENT '选项A',
    option_b VARCHAR(500) COMMENT '选项B',
    option_c VARCHAR(500) COMMENT '选项C',
    option_d VARCHAR(500) COMMENT '选项D',
    answer TEXT COMMENT '答案',
    score DECIMAL(5,2) DEFAULT 5 COMMENT '分值',
    create_time VARCHAR(30) COMMENT '创建时间',
    creator_id INT COMMENT '创建人ID',
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- 4.3 考场表
CREATE TABLE exam_room (
    room_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '考场ID',
    room_name VARCHAR(50) NOT NULL COMMENT '考场名称',
    location VARCHAR(100) COMMENT '考场位置',
    capacity INT COMMENT '容纳人数',
    status VARCHAR(20) DEFAULT 'available' COMMENT '状态',
    create_time VARCHAR(30) COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考场表';

-- 4.4 考试计划表
CREATE TABLE exam (
    exam_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '考试ID',
    subject_id INT NOT NULL COMMENT '科目ID',
    name VARCHAR(100) NOT NULL COMMENT '考试名称',
    exam_date VARCHAR(20) NOT NULL COMMENT '考试日期',
    start_time VARCHAR(10) NOT NULL COMMENT '开始时间',
    end_time VARCHAR(10) NOT NULL COMMENT '结束时间',
    duration INT COMMENT '考试时长(分钟)',
    total_score DECIMAL(5,2) COMMENT '总分',
    pass_score DECIMAL(5,2) COMMENT '及格分',
    state INT DEFAULT 0 COMMENT '状态(0未开始1进行中2已结束)',
    description VARCHAR(500) COMMENT '考试说明',
    creator_id INT COMMENT '创建人ID',
    create_time VARCHAR(30) COMMENT '创建时间',
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id),
    INDEX idx_exam_date (exam_date),
    INDEX idx_subject (subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试计划表';

-- 4.5 考试报名表
CREATE TABLE exam_registration (
    registration_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    exam_id INT NOT NULL COMMENT '考试ID',
    student_id INT NOT NULL COMMENT '学生ID',
    registration_time VARCHAR(30) COMMENT '报名时间',
    status INT DEFAULT 0 COMMENT '状态(0待审核1已通过2已拒绝)',
    note VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (exam_id) REFERENCES exam(exam_id),
    FOREIGN KEY (student_id) REFERENCES student(person_id),
    UNIQUE KEY uk_exam_student (exam_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试报名表';

-- 4.6 成绩表
CREATE TABLE exam_score (
    score_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '成绩ID',
    registration_id INT NOT NULL COMMENT '报名ID',
    exam_id INT NOT NULL COMMENT '考试ID',
    student_id INT NOT NULL COMMENT '学生ID',
    score DECIMAL(5,2) COMMENT '成绩',
    rank_num INT COMMENT '排名',
    state INT DEFAULT 0 COMMENT '状态(0未录入1已录入2已确认)',
    examiner_id INT COMMENT '录入人ID',
    entry_time VARCHAR(30) COMMENT '录入时间',
    confirm_time VARCHAR(30) COMMENT '确认时间',
    FOREIGN KEY (registration_id) REFERENCES exam_registration(registration_id),
    FOREIGN KEY (exam_id) REFERENCES exam(exam_id),
    FOREIGN KEY (student_id) REFERENCES student(person_id),
    UNIQUE KEY uk_registration (registration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 4.7 考场安排表
CREATE TABLE exam_room_plan (
    plan_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '安排ID',
    exam_id INT NOT NULL COMMENT '考试ID',
    room_id INT NOT NULL COMMENT '考场ID',
    seat_count INT COMMENT '安排人数',
    create_time VARCHAR(30) COMMENT '创建时间',
    FOREIGN KEY (exam_id) REFERENCES exam(exam_id),
    FOREIGN KEY (room_id) REFERENCES exam_room(room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考场安排表';

-- 4.8 试卷题目表
CREATE TABLE exam_question (
    eq_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '试卷题目ID',
    exam_id INT NOT NULL COMMENT '考试ID',
    question_id INT NOT NULL COMMENT '题目ID',
    question_order INT COMMENT '题目顺序',
    score DECIMAL(5,2) COMMENT '分值',
    FOREIGN KEY (exam_id) REFERENCES exam(exam_id),
    FOREIGN KEY (question_id) REFERENCES question(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目表';

-- ============================================
-- 4.9 学生事务相关表
-- ============================================

CREATE TABLE course (
    course_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    num VARCHAR(20) COMMENT '课程编号',
    name VARCHAR(60) NOT NULL COMMENT '课程名称',
    teacher VARCHAR(40) COMMENT '授课教师',
    credit DECIMAL(3,1) COMMENT '学分',
    hours INT COMMENT '学时',
    semester VARCHAR(20) COMMENT '学期',
    description VARCHAR(200) COMMENT '描述',
    subject_id INT COMMENT '关联科目',
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

CREATE TABLE student_leave (
    leave_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '请假ID',
    person_id INT NOT NULL COMMENT '学生ID',
    start_date VARCHAR(20) COMMENT '开始日期',
    end_date VARCHAR(20) COMMENT '结束日期',
    reason VARCHAR(500) COMMENT '请假原因',
    state INT DEFAULT 0 COMMENT '状态0待审核1通过2拒绝',
    apply_time VARCHAR(30) COMMENT '申请时间',
    approve_time VARCHAR(30) COMMENT '审批时间',
    note VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (person_id) REFERENCES student(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假表';

CREATE TABLE teacher_leave (
    leave_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '请假ID',
    teacher_id INT NOT NULL COMMENT '教师ID',
    start_date VARCHAR(20) COMMENT '开始日期',
    end_date VARCHAR(20) COMMENT '结束日期',
    reason VARCHAR(500) COMMENT '请假原因',
    state INT DEFAULT 0 COMMENT '状态0待审核1通过2拒绝',
    apply_time VARCHAR(30) COMMENT '申请时间',
    approve_time VARCHAR(30) COMMENT '审批时间',
    note VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (teacher_id) REFERENCES teacher(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师请假表';

CREATE TABLE honor (
    honor_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '荣誉ID',
    person_id INT NOT NULL COMMENT '学生ID',
    title VARCHAR(100) NOT NULL COMMENT '荣誉名称',
    level VARCHAR(30) COMMENT '级别',
    award_date VARCHAR(20) COMMENT '获奖日期',
    description VARCHAR(300) COMMENT '描述',
    FOREIGN KEY (person_id) REFERENCES student(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='荣誉表';

CREATE TABLE social_practice (
    practice_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '实践ID',
    person_id INT NOT NULL COMMENT '学生ID',
    title VARCHAR(100) NOT NULL COMMENT '项目名称',
    organization VARCHAR(100) COMMENT '实践单位',
    start_date VARCHAR(20) COMMENT '开始日期',
    end_date VARCHAR(20) COMMENT '结束日期',
    description VARCHAR(300) COMMENT '描述',
    FOREIGN KEY (person_id) REFERENCES student(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社会实践表';

CREATE TABLE consumption (
    consumption_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '消费ID',
    person_id INT NOT NULL COMMENT '学生ID',
    item VARCHAR(80) NOT NULL COMMENT '消费项目',
    amount DECIMAL(10,2) COMMENT '金额',
    consume_date VARCHAR(20) COMMENT '消费日期',
    category VARCHAR(30) COMMENT '类别',
    note VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (person_id) REFERENCES student(person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费记录表';

-- ============================================
-- 5. 系统数据表
-- ============================================

-- 5.1 数据字典表
CREATE TABLE dictionary_info (
    dict_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '字典ID',
    dict_type VARCHAR(30) NOT NULL COMMENT '字典类型',
    dict_value VARCHAR(50) NOT NULL COMMENT '字典值',
    dict_label VARCHAR(100) NOT NULL COMMENT '字典标签',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_default CHAR(1) DEFAULT '0' COMMENT '是否默认',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典表';

-- 5.2 操作日志表
CREATE TABLE modify_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    table_name VARCHAR(50) COMMENT '操作表名',
    operation_type VARCHAR(20) COMMENT '操作类型',
    operator_id INT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operation_time VARCHAR(30) COMMENT '操作时间',
    old_data TEXT COMMENT '旧数据',
    new_data TEXT COMMENT '新数据',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    description VARCHAR(500) COMMENT '操作描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 5.3 请求日志表
CREATE TABLE request_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    request_url VARCHAR(200) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_params TEXT COMMENT '请求参数',
    response_time INT COMMENT '响应时间(ms)',
    response_status INT COMMENT '响应状态',
    user_id INT COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户名',
    request_time VARCHAR(30) COMMENT '请求时间',
    ip_address VARCHAR(50) COMMENT 'IP地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请求日志表';

-- ============================================
-- 6. 初始化基础数据
-- ============================================

-- 6.1 插入用户类型
INSERT INTO user_type (type_name, type_code, description) VALUES
('系统管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('教师', 'TEACHER', '教师，可以管理考试和成绩'),
('学生', 'STUDENT', '学生，可以查看考试和成绩');

-- 6.2 插入数据字典
INSERT INTO dictionary_info (dict_type, dict_value, dict_label, sort_order, is_default) VALUES
('XBM', '1', '男', 1, '1'),
('XBM', '2', '女', 2, '0'),
('KCLX', 'choice', '选择题', 1, '0'),
('KCLX', 'fill', '填空题', 2, '0'),
('KCLX', 'judge', '判断题', 3, '0'),
('KCLX', 'essay', '简答题', 4, '0'),
('NDD', 'easy', '简单', 1, '0'),
('NDD', 'medium', '中等', 2, '1'),
('NDD', 'hard', '困难', 3, '0');

-- 6.3 插入管理员人员信息
INSERT INTO person (num, name, gender, birthday, card, phone, email, dept) VALUES
('admin', '系统管理员', '1', '1990-01-01', '370102199001010001', '13800000001', 'admin@example.com', '软件学院');

-- 6.4 插入管理员用户
INSERT INTO user (person_id, user_type_id, user_name, password, login_count, create_time) VALUES
(1, 1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()); -- 密码: 123456

-- 6.5 插入教师人员信息
INSERT INTO person (num, name, gender, birthday, card, phone, email, dept) VALUES
('T001', '张老师', '1', '1980-05-15', '370102198005150001', '13800000002', 'zhang@example.com', '软件学院'),
('T002', '李老师', '2', '1985-08-20', '370102198508200001', '13800000003', 'li@example.com', '软件学院');

-- 6.6 插入教师信息
INSERT INTO teacher (person_id, title, department, major) VALUES
(2, '教授', '计算机科学与技术系', '软件工程'),
(3, '副教授', '计算机科学与技术系', '人工智能');

-- 6.7 插入教师用户
INSERT INTO user (person_id, user_type_id, user_name, password, login_count, create_time) VALUES
(2, 2, 'teacher', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()),
(3, 2, 'T002', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW());

-- 6.8 插入学生人员信息
INSERT INTO person (num, name, gender, birthday, card, phone, email, dept) VALUES
('S2021001', '王小明', '1', '2003-03-10', '370102200303100001', '13800000011', 'wang@example.com', '软件学院'),
('S2021002', '李小红', '2', '2003-06-15', '370102200306150001', '13800000012', 'li@example.com', '软件学院'),
('S2021003', '张小刚', '1', '2003-09-20', '370102200309200001', '13800000013', 'zhang@example.com', '软件学院'),
('S2021004', '刘美丽', '2', '2003-12-25', '370102200312250001', '13800000014', 'liu@example.com', '软件学院'),
('S2021005', '陈思思', '2', '2003-04-18', '370102200304180001', '13800000015', 'chen@example.com', '软件学院');

-- 6.9 插入学生信息
INSERT INTO student (person_id, major, class_name, enrollment_year, education) VALUES
(4, '软件工程', '软件2021级1班', '2021', '本科'),
(5, '软件工程', '软件2021级1班', '2021', '本科'),
(6, '计算机科学与技术', '计算机2021级1班', '2021', '本科'),
(7, '人工智能', '人工智能2021级', '2021', '本科'),
(8, '软件工程', '软件2021级2班', '2021', '本科');

-- 6.10 插入学生用户
INSERT INTO user (person_id, user_type_id, user_name, password, login_count, create_time) VALUES
(4, 3, 'student', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()),
(5, 3, 'S2021002', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()),
(6, 3, 'S2021003', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()),
(7, 3, 'S2021004', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW()),
(8, 3, 'S2021005', 'e10adc3949ba59abbe56e057f20f883e', 0, NOW());

-- ============================================
-- 7. 考试相关数据
-- ============================================

-- 7.1 插入考试科目
INSERT INTO subject (num, name, credit, hours, description) VALUES
('CS101', 'Java程序设计', 4.0, 64, 'Java编程基础课程'),
('CS102', '数据结构', 3.5, 56, '数据结构与算法基础'),
('CS103', '数据库原理', 3.0, 48, '数据库设计与应用'),
('CS104', '操作系统', 3.5, 56, '操作系统原理'),
('CS105', '计算机网络', 3.0, 48, '网络通信基础');

-- 7.2 插入题库题目
INSERT INTO question (subject_id, question_type, difficulty, content, option_a, option_b, option_c, option_d, answer, score) VALUES
(1, 'choice', 'medium', 'Java中，以下哪个关键字用于定义类？', 'A. interface', 'B. class', 'C. extends', 'D. implements', 'B', 5.0),
(1, 'choice', 'easy', '下列哪个不是Java的基本数据类型？', 'A. int', 'B. String', 'C. boolean', 'D. double', 'B', 5.0),
(1, 'judge', 'easy', 'Java语言是一种编译型语言。', '正确', '错误', NULL, NULL, '错误', 3.0),
(2, 'choice', 'medium', '下列数据结构中，哪个不是线性结构？', 'A. 栈', 'B. 队列', 'C. 二叉树', 'D. 链表', 'C', 5.0),
(2, 'fill', 'hard', '在二分查找中，时间复杂度为____。', 'O(1)', 'O(log n)', 'O(n)', 'O(n log n)', 'O(log n)', 5.0);

-- 7.3 插入考场
INSERT INTO exam_room (room_name, location, capacity, status) VALUES
('教室201', '教学楼A座2楼', 50, 'available'),
('教室202', '教学楼A座2楼', 45, 'available'),
('教室301', '教学楼A座3楼', 60, 'available'),
('教室302', '教学楼A座3楼', 55, 'available'),
('实验楼101', '实验楼1楼', 40, 'available');

-- 7.4 插入考试计划
INSERT INTO exam (subject_id, name, exam_date, start_time, end_time, duration, total_score, pass_score, state, description, creator_id) VALUES
(1, 'Java程序设计期末考试', '2024-06-15', '09:00', '11:00', 120, 100, 60, 0, '闭卷考试，允许带一张A4纸', 2),
(2, '数据结构期中考试', '2024-05-20', '14:00', '15:30', 90, 100, 60, 0, '闭卷考试', 2),
(3, '数据库原理期末考试', '2024-06-18', '09:00', '11:00', 120, 100, 60, 0, '闭卷考试', 3);

-- 7.5 插入考试报名
INSERT INTO exam_registration (exam_id, student_id, registration_time, status) VALUES
(1, 4, NOW(), 1),
(1, 5, NOW(), 1),
(1, 6, NOW(), 1),
(1, 7, NOW(), 1),
(1, 8, NOW(), 1),
(2, 4, NOW(), 1),
(2, 5, NOW(), 1),
(2, 6, NOW(), 1),
(3, 4, NOW(), 1),
(3, 5, NOW(), 1);

-- 7.6 插入成绩
INSERT INTO exam_score (registration_id, exam_id, student_id, score, rank_num, state, examiner_id, entry_time) VALUES
(1, 1, 4, 85.5, 1, 2, 2, NOW()),
(2, 1, 5, 78.0, 3, 2, 2, NOW()),
(3, 1, 6, 82.5, 2, 2, 2, NOW()),
(4, 1, 7, 91.0, NULL, 1, 2, NOW()),
(5, 1, 8, 76.0, NULL, 1, 2, NOW());

-- ============================================
-- 8. 菜单数据
-- ============================================

CREATE TABLE IF NOT EXISTS menu_info (
    menu_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id INT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_title VARCHAR(100) COMMENT '菜单标题',
    menu_url VARCHAR(200) COMMENT '菜单URL',
    menu_icon VARCHAR(50) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_left INT DEFAULT 1 COMMENT '是否左侧显示',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单信息表';

-- 插入菜单数据
INSERT INTO menu_info (parent_id, menu_name, menu_title, menu_url, menu_icon, sort_order, is_left) VALUES
(0, 'base', '基础管理', NULL, 'folder', 1, 1),
(1, 'student-panel', '学生管理', 'student-panel', 'user', 1, 1),
(1, 'subject-panel', '科目管理', 'subject-panel', 'book', 2, 1),
(1, 'question-panel', '题库管理', 'question-panel', 'question', 3, 1),
(1, 'exam-room-panel', '考场管理', 'exam-room-panel', 'home', 4, 1),
(0, 'exam', '考试管理', NULL, 'file', 2, 1),
(6, 'exam-panel', '考试计划', 'exam-panel', 'calendar', 1, 1),
(6, 'exam-registration-panel', '考试报名', 'exam-registration-panel', 'list', 2, 1),
(6, 'exam-score-panel', '成绩管理', 'exam-score-panel', 'edit', 3, 1),
(0, 'statistics', '统计分析', NULL, 'chart', 3, 1),
(10, 'system-summary-panel', '数据概览', 'system-summary-panel', 'dashboard', 1, 1);

-- ============================================
-- 8.5 选课系统相关表
-- ============================================

CREATE TABLE IF NOT EXISTS subject_major_grade (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    subject_id INT NOT NULL COMMENT '科目ID',
    major VARCHAR(50) NOT NULL COMMENT '专业',
    grade VARCHAR(10) NOT NULL COMMENT '年级',
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目-专业-年级对照表';

CREATE TABLE IF NOT EXISTS student_subject (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    student_id INT NOT NULL COMMENT '学生ID',
    subject_id INT NOT NULL COMMENT '科目ID',
    FOREIGN KEY (student_id) REFERENCES student(person_id),
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id),
    UNIQUE KEY uk_student_subject (student_id, subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生选课表';

-- 8.5.1 科目-专业-年级对照数据
-- 所有科目开放给所有专业和年级
INSERT INTO subject_major_grade (subject_id, major, grade) VALUES
(1, '软件工程', '2021'),
(1, '计算机科学与技术', '2021'),
(1, '人工智能', '2021'),
(2, '软件工程', '2021'),
(2, '计算机科学与技术', '2021'),
(2, '人工智能', '2021'),
(3, '软件工程', '2021'),
(3, '计算机科学与技术', '2021'),
(3, '人工智能', '2021'),
(4, '软件工程', '2021'),
(4, '计算机科学与技术', '2021'),
(4, '人工智能', '2021'),
(5, '软件工程', '2021'),
(5, '计算机科学与技术', '2021'),
(5, '人工智能', '2021');

-- 8.5.2 学生选课数据
INSERT INTO student_subject (student_id, subject_id) VALUES
(4, 1), (4, 2), (4, 3),
(5, 1), (5, 3), (5, 5),
(6, 2), (6, 4), (6, 5),
(7, 1), (7, 4),
(8, 2), (8, 3), (8, 5);

-- ============================================
-- 9. 验证数据
-- ============================================

SELECT '数据库初始化完成！' AS message;
SELECT COUNT(*) AS user_count FROM user;
SELECT COUNT(*) AS student_count FROM student;
SELECT COUNT(*) AS exam_count FROM exam;
SELECT COUNT(*) AS score_count FROM exam_score;
