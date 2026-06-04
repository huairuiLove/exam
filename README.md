# 考试管理系统

山东大学软件学院 - 基于 Spring Boot + JavaFX + Vue.js 的全栈考试管理系统。

## 项目结构

```
exam/
├── README.md                           # 本文件
├── init_database.sql                   # 数据库初始化脚本（含建表语句和种子数据）
│
├── java-server/                        # Spring Boot 后端服务（端口 22222）
│   ├── pom.xml                         # Maven 配置
│   └── src/main/
│       ├── java/cn/edu/sdu/java/server/
│       │   ├── JavaServerApplication.java      # 应用入口
│       │   ├── SystemApplicationListener.java  # 启动初始化监听器
│       │   ├── config/                         # 异常处理配置
│       │   ├── configs/                        # 安全配置、JWT 配置、数据初始化
│       │   ├── controllers/                    # REST API 控制器（19 个）
│       │   ├── models/                         # JPA 实体类（21 个）
│       │   ├── payload/                        # 请求/响应 DTO
│       │   │   ├── request/                    # 请求体定义
│       │   │   └── response/                   # 响应体定义
│       │   ├── repositorys/                    # JPA Repository 接口（24 个）
│       │   ├── services/                       # 业务逻辑层（20 个）
│       │   └── util/                           # 工具类
│       └── resources/
│           ├── application.yml                 # 应用配置（数据库、JWT、文件上传等）
│           ├── loggback.xml                    # 日志配置
│           └── public/                         # Vue.js Web 前端（编译后静态文件）
│
└── java-fx/                            # JavaFX 桌面客户端
    ├── pom.xml                         # Maven 配置
    └── src/main/
        ├── java/com/teach/javafx/
        │   ├── MainApplication.java            # JavaFX 应用入口
        │   ├── AppStore.java                   # 全局状态管理（JWT、用户信息）
        │   ├── controller/                     # FXML 控制器（18 个）
        │   │   └── base/                       # 基础控制器（登录、主框架等）
        │   ├── models/                         # 客户端数据模型
        │   ├── request/                        # HTTP 请求/响应封装
        │   └── util/                           # 工具类
        └── resources/
            ├── com/teach/javafx/
            │   ├── base/                       # 基础页面 FXML（登录、主框架等）
            │   ├── student/                    # 学生管理 FXML
            │   ├── course/                     # 课程管理 FXML
            │   ├── exam/                       # 考试相关 FXML
            │   ├── score/                      # 成绩管理 FXML
            │   ├── question/                   # 题库管理 FXML
            │   ├── attendance/                 # 考勤管理 FXML
            │   ├── honor/                      # 荣誉管理 FXML
            │   ├── statistics/                 # 统计分析 FXML
            │   └── css/                        # 样式表 + 图片资源
            └── user_config.properties          # 用户配置（记住密码等）
```

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.3.5 |
| 数据库 | H2 (内嵌，文件持久化) / MySQL（可选） | - |
| ORM | Spring Data JPA (Hibernate) | - |
| 安全认证 | Spring Security + JWT (jjwt) | 0.11.5 |
| 缓存 | Spring Data Redis | - |
| 邮件 | Spring Mail | - |
| Excel 操作 | Apache POI | 5.2.2 |
| 桌面客户端 | JavaFX (OpenJFX) | 21 |
| Web 前端 | Vue.js (Element Plus) | - |
| JDK 版本 | Java | 21 |

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- (无需安装 MySQL，已内置 H2 文件数据库)

### 1. 数据库说明

**默认使用 H2 内嵌数据库**，数据文件持久化在 `java-server/data/exam.mv.db`。启动应用即自动创建。

如需切换回 MySQL，编辑 `java-server/src/main/resources/application.yml`，注释掉 H2 配置并启用 MySQL 配置即可。MySQL 初始化脚本 `init_database.sql` 仅供参考。

### 2. H2 控制台（可选）

启动后访问 `http://localhost:22222/h2-console`
登录信息：
- JDBC URL: `jdbc:h2:file:./data/exam;MODE=MySQL`
- 用户名: `sa`
- 密码: 留空

### 3. 启动后端服务

**方式一：在 IDE (IntelliJ IDEA) 中打开**

1. 用 IDEA 打开 `exam` 目录
2. 识别为 Maven 项目后，展开 `java-server`
3. 运行 `cn.edu.sdu.java.server.JavaServerApplication` 的 `main` 方法
4. 服务启动在 `http://localhost:22222`

**方式二：命令行启动**

```bash
cd java-server
mvn clean compile
mvn spring-boot:run
```

### 4. 启动 JavaFX 桌面客户端

**方式一：在 IDE 中运行**

1. 在 IDEA 中展开 `java-fx` 子项目
2. 运行 `com.teach.javafx.MainApplication` 的 `main` 方法
3. 确保后端先启动，客户端默认连接 `http://localhost:22222`

**方式二：命令行启动**

```bash
cd java-fx
mvn clean compile
mvn javafx:run
```

### 5. 访问 Web 前端（已编译内嵌）

后端启动后，直接在浏览器访问：

```
http://localhost:22222
```

Web 前端已编译打包在 `java-server/src/main/resources/public/` 目录中，由 Spring Boot 作为静态资源提供服务。

## 测试账户

所有账户默认密码均为 `123456`。

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| T003 | 123456 | 教师（赵明1） |
| T004 | 123456 | 教师（钱芳1） |
| S20220001 | 123456 | 学生（李芳） |
| S20220002 | 123456 | 学生（王伟） |

## 功能模块

| 模块 | 说明 |
|------|------|
| 认证授权 | JWT 登录，管理员/教师/学生三种角色权限控制 |
| 学生管理 | 学生信息 CRUD、Excel 导入导出、家庭成员管理、分页查询 |
| 科目管理 | 考试科目增删改查 |
| 题库管理 | 选择题/填空题/判断题/简答题、难度分级 |
| 考场管理 | 考场信息、容量管理 |
| 考试管理 | 考试计划、生命周期流程（创建→审核→发布→开始→结束） |
| 考试报名 | 学生自主报名、审核通过/拒绝、取消报名 |
| 成绩管理 | 成绩录入、确认审批 |
| 考试组卷 | 从题库选题组卷、题目排序与分值设定 |
| 考场分配 | 为考试分配考场 |
| 统计分析 | 成绩分布、班级平均分、趋势分析、仪表盘 |
| 课程管理 | 课程目录维护 |
| 学工管理 | 请假申请/审批、荣誉奖项、社会实践、消费记录 |
| 系统管理 | 菜单管理、数据字典、角色管理 |
| 审计日志 | 数据修改日志、请求日志 |

## 架构说明

```
┌─────────────────────┐     ┌─────────────────────┐
│  JavaFX 桌面客户端    │     │   Vue.js Web 前端    │
│  (java-fx)          │     │   (public/)         │
└──────────┬──────────┘     └──────────┬──────────┘
           │  HTTP REST + JWT          │  HTTP REST + JWT
           └──────────┬───────────────┘
                      │
           ┌──────────▼──────────┐
           │  Spring Boot 后端    │
           │  (java-server)      │
           │  端口: 22222         │
           ├─────────────────────┤
           │  Security + JWT     │
           │  Service Layer      │
           │  JPA Repository     │
           └──────────┬──────────┘
                      │
           ┌──────────▼──────────┐
           │  MySQL 数据库        │
           └─────────────────────┘
```

- 后端统一提供 REST API，桌面端和 Web 端共用同一套接口
- JWT 无状态认证，Token 有效期 24 小时
- 三种角色权限：`ROLE_ADMIN` / `ROLE_TEACHER` / `ROLE_STUDENT`
- 所有 `/api/**` 接口需要携带 JWT Token（Header: `Authorization: Bearer <token>`）
- 文件上传存储在 `/teach-2025/` 目录
