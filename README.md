# 在线考试系统 (Online Exam System)

基于 Spring Cloud Alibaba 微服务架构的在线考试后台系统，支持用户管理、考试管理、智能组卷、自动评分、在线监考等功能。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| JDK | 17 | 基础运行环境 |
| Spring Boot | 3.0.2 | 应用框架 |
| Spring Cloud | 2022.0.0 | 微服务框架 |
| Spring Cloud Alibaba | 2022.0.0.0 | Nacos 服务发现 |
| Spring Cloud Gateway | — | API 网关 |
| Spring Cloud OpenFeign | — | 服务间 RPC 调用 |
| MyBatis-Plus | 3.5.3.1 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.0+ | 缓存（仅 user-service 使用） |
| Nacos | 2.x | 服务注册与发现 |
| OptaPlanner | 8.44.0.Final | AI 约束求解器（智能组卷） |
| JJWT | 0.11.5 | JWT 认证 |

## 项目架构

```
┌──────────────────────────────────────────────────────┐
│                    前端 (独立项目)                       │
│              请求通过 Gateway :8080 路由                 │
└──────────────────────┬───────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────┐
│           Spring Cloud Gateway (:8080)                 │
│           路由分发 · JWT 认证 · 负载均衡                  │
└───────┬──────┬──────┬──────┬──────┬──────┬───────────┘
        │      │      │      │      │      │
        ▼      ▼      ▼      ▼      ▼      ▼
   ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐
   │User│ │Exam│ │Papr│ │Scor│ │Invi│ │Mesg│   6 个微服务
   │:81 │ │:82 │ │:83 │ │:84 │ │:85 │ │:86 │
   └──┬─┘ └──┬─┘ └──┬─┘ └──┬─┘ └──┬─┘ └──┬─┘
      │      │      │      │      │      │
      ▼      ▼      ▼      ▼      ▼      ▼
   ┌─────────────────────────────────────────┐
   │        Nacos (:8848) 服务注册发现          │
   └─────────────────────────────────────────┘
      │      │      │      │      │      │
      ▼      ▼      ▼      ▼      ▼      ▼
   ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐
   │ DB │ │ DB │ │ DB │ │ DB │ │ DB │ │ DB │  6 个独立数据库
   └────┘ └────┘ └────┘ └────┘ └────┘ └────┘
```

## 模块说明

```
online-exam-system-master/
├── pom.xml                          # 父 POM，统一依赖管理
├── online-exam-common/              # 公共模块
│   └── src/main/java/com/exam/common/
│       ├── config/MyBatisPlusConfig.java   # 分页插件配置
│       ├── core/Result.java                # 统一响应封装
│       ├── exception/BaseException.java    # 自定义异常
│       ├── exception/GlobalExceptionHandler.java  # 全局异常处理
│       └── utils/JwtUtils.java             # JWT 工具类
├── online-exam-api/                 # Feign 接口 + DTO（服务间调用契约）
│   └── src/main/java/com/exam/api/
│       ├── client/UserClient.java          # 用户服务 Feign 接口
│       ├── client/ExamClient.java          # 考试服务 Feign 接口
│       ├── client/QuestionClient.java      # 试题服务 Feign 接口
│       └── dto/UserDTO.java                # 用户数据传输对象
├── online-exam-gateway/             # API 网关 (:8080)
│   └── src/main/
│       ├── java/com/exam/gateway/
│       │   ├── GatewayApplication.java
│       │   └── filter/AuthFilter.java      # JWT 认证过滤器
│       └── resources/application.yml
└── online-exam-service/             # 微服务聚合模块
    ├── pom.xml
    ├── user-service/                # 用户服务 (:8081)
    │   └── 用户登录/注册/管理，database: online_exam_user
    ├── exam-service/                # 考试服务 (:8082)
    │   └── 考试管理/试题管理/分类/通知/监考日志，database: online_exam_exam
    ├── paper-service/               # 试卷服务 (:8083)
    │   └── 试卷管理/智能组卷(OptaPlanner)，database: online_exam_paper
    ├── scoring-service/             # 评分服务 (:8084)
    │   └── 考试提交/自动评分/成绩查询，database: online_exam_scoring
    ├── invigilation-service/        # 监考服务 (:8085)
    │   └── 违规警告记录，database: online_exam_invigilation
    └── message-service/             # 消息服务 (:8086)
        └── 系统消息推送，database: online_exam_message
```

### 服务端口一览

| 服务 | 端口 | 服务名 (Nacos) |
|------|------|----------------|
| API Gateway | 8080 | `gateway-service` |
| User Service | 8081 | `user-service` |
| Exam Service | 8082 | `exam-service` |
| Paper Service | 8083 | `paper-service` |
| Scoring Service | 8084 | `scoring-service` |
| Invigilation Service | 8085 | `invigilation-service` |
| Message Service | 8086 | `message-service` |

## 环境准备

### 1. 基础软件

| 软件 | 最低版本 | 下载地址 | 说明 |
|------|----------|----------|------|
| JDK | 17 | [Adoptium](https://adoptium.net/) / [Oracle](https://www.oracle.com/java/technologies/downloads/#java17) | 必须使用 JDK 17 |
| Maven | 3.8+ | [Maven 官网](https://maven.apache.org/download.cgi) | 项目构建工具 |
| MySQL | 8.0+ | [MySQL 官网](https://dev.mysql.com/downloads/mysql/) | 数据库 |
| Redis | 6.0+ | [Redis 官网](https://redis.io/download/) 或 [Redis for Windows](https://github.com/tporadowski/redis/releases) | 缓存（仅 user-service 使用） |
| Nacos | 2.2.x | [Nacos GitHub](https://github.com/alibaba/nacos/releases) | 服务注册与发现 |

### 2. 安装并启动 Nacos

**Windows 单机模式：**

```bash
# 1. 下载 nacos-server-2.2.x.zip 并解压
# 2. 进入 bin 目录
cd nacos/bin

# 3. 单机模式启动
startup.cmd -m standalone

# 4. 访问控制台
# http://127.0.0.1:8848/nacos
# 默认账号: nacos / 密码: nacos
```

### 3. 安装并启动 Redis

```bash
# Linux / macOS
redis-server

# Windows (使用第三方移植版)
redis-server.exe
```

### 4. 创建数据库

执行以下 SQL 语句创建 6 个独立数据库：

```sql
CREATE DATABASE IF NOT EXISTS online_exam_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_paper DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_scoring DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_invigilation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_message DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

项目启动后，MyBatis-Plus 会根据实体类自动创建表结构（首次启动需确认各服务配置中 `ddl-auto` 行为）。

**如果需要手动建表，各数据库所需表如下：**

<details>
<summary>点击展开建表 SQL</summary>

```sql
-- ==================== online_exam_user ====================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `role` INT DEFAULT 1 COMMENT '角色: 0=学生, 1=教师, 2=管理员',
    `status` INT DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ==================== online_exam_exam ====================
CREATE TABLE IF NOT EXISTS `exam` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL COMMENT '考试名称',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `description` TEXT COMMENT '考试说明',
    `creator_id` BIGINT COMMENT '创建人ID',
    `paper_id` BIGINT COMMENT '试卷ID',
    `total_score` INT DEFAULT 100 COMMENT '总分',
    `max_attempts` INT DEFAULT 1 COMMENT '最大尝试次数',
    `duration` INT COMMENT '考试时长(分钟)',
    `status` INT DEFAULT 0 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `content` TEXT NOT NULL COMMENT '题目内容',
    `option_a` VARCHAR(500) COMMENT '选项A',
    `option_b` VARCHAR(500) COMMENT '选项B',
    `option_c` VARCHAR(500) COMMENT '选项C',
    `option_d` VARCHAR(500) COMMENT '选项D',
    `answer` VARCHAR(500) COMMENT '答案',
    `score` INT DEFAULT 0 COMMENT '分值',
    `type` INT COMMENT '类型: 0=单选, 1=多选, 2=判断, 3=主观',
    `difficulty` INT COMMENT '难度: 1=简单, 2=中等, 3=困难',
    `category_id` BIGINT COMMENT '分类ID',
    `paper_id` BIGINT COMMENT '所属试卷ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` INT COMMENT '类型',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `invigilation_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT COMMENT '考试ID',
    `user_id` BIGINT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `type` VARCHAR(50) COMMENT '异常类型',
    `details` TEXT COMMENT '异常详情',
    `status` INT DEFAULT 0 COMMENT '处理状态: 0=未处理, 1=已处理',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ==================== online_exam_paper ====================
CREATE TABLE IF NOT EXISTS `paper` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL COMMENT '试卷名称',
    `total_score` INT DEFAULT 100 COMMENT '总分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `content` TEXT NOT NULL COMMENT '题目内容',
    `option_a` VARCHAR(500) COMMENT '选项A',
    `option_b` VARCHAR(500) COMMENT '选项B',
    `option_c` VARCHAR(500) COMMENT '选项C',
    `option_d` VARCHAR(500) COMMENT '选项D',
    `answer` VARCHAR(500) COMMENT '答案',
    `score` INT DEFAULT 0 COMMENT '分值',
    `type` INT COMMENT '类型',
    `difficulty` INT COMMENT '难度',
    `category_id` BIGINT COMMENT '分类ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `paper_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `paper_id` BIGINT NOT NULL COMMENT '试卷ID',
    `question_id` BIGINT NOT NULL COMMENT '试题ID',
    `sort` INT DEFAULT 0 COMMENT '排序'
);

-- ==================== online_exam_scoring ====================
CREATE TABLE IF NOT EXISTS `score` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT COMMENT '考试ID',
    `user_id` BIGINT COMMENT '用户ID',
    `total_score` INT DEFAULT 0 COMMENT '得分',
    `is_pass` INT DEFAULT 0 COMMENT '是否通过: 0=未通过, 1=通过',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ==================== online_exam_message ====================
CREATE TABLE IF NOT EXISTS `message` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT COMMENT '接收用户ID',
    `title` VARCHAR(200) COMMENT '消息标题',
    `content` TEXT COMMENT '消息内容',
    `is_read` INT DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ==================== online_exam_invigilation ====================
CREATE TABLE IF NOT EXISTS `warning_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT COMMENT '考试ID',
    `user_id` BIGINT COMMENT '用户ID',
    `warning_type` VARCHAR(50) COMMENT '警告类型',
    `description` VARCHAR(500) COMMENT '描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

</details>

### 5. 配置数据库连接

所有服务的数据库连接配置在各个 `application.yml` 中，默认如下：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://127.0.0.1:3306/online_exam_xxx?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: "2412010328"
```

**如果你的 MySQL 用户名/密码不同，需要修改以下 7 个配置文件：**

- `online-exam-gateway/src/main/resources/application.yml`
- `online-exam-service/user-service/src/main/resources/application.yml`
- `online-exam-service/exam-service/src/main/resources/application.yml`
- `online-exam-service/paper-service/src/main/resources/application.yml`
- `online-exam-service/scoring-service/src/main/resources/application.yml`
- `online-exam-service/invigilation-service/src/main/resources/application.yml`
- `online-exam-service/message-service/src/main/resources/application.yml`

## 启动项目

### 启动顺序

**必须严格按以下顺序启动：**

1. **Nacos** — 必须先启动，所有微服务依赖它进行服务注册发现
2. **MySQL** — 所有微服务依赖
3. **Redis** — user-service 依赖
4. **Gateway** (`GatewayApplication`) — 网关，端口 8080
5. **各业务微服务**（以下可并行启动）：
   - `UserApplication` — 端口 8081
   - `ExamApplication` — 端口 8082
   - `PaperApplication` — 端口 8083
   - `ScoringApplication` — 端口 8084
   - `InvigilationApplication` — 端口 8085
   - `MessageApplication` — 端口 8086

### IDEA 中启动

```bash
# 1. 确保 Maven 依赖已安装
mvn clean install -DskipTests

# 2. 在 IDEA Run Dashboard 中依次启动每个 Application 类
```

### 命令行启动

```bash
# 在根目录编译整个项目
mvn clean package -DskipTests

# 按顺序启动各个 jar
java -jar online-exam-gateway/target/online-exam-gateway-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/user-service/target/user-service-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/exam-service/target/exam-service-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/paper-service/target/paper-service-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/scoring-service/target/scoring-service-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/invigilation-service/target/invigilation-service-1.0.0-SNAPSHOT.jar
java -jar online-exam-service/message-service/target/message-service-1.0.0-SNAPSHOT.jar
```

## API 接口概览

所有接口通过 Gateway 访问：`http://localhost:8080`

### 认证机制

- 除 `/api/user/login` 和 `/api/user/register` 外，所有接口需要在请求头携带 JWT Token：
  ```
  Authorization: Bearer <token>
  ```
- Token 有效期 24 小时
- 登录成功后返回 `token` 字段即为 JWT

### 用户服务 `/api/user`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/user/login` | 用户登录，返回 JWT | 否 |
| POST | `/user/register` | 用户注册（默认角色=学生） | 否 |
| GET | `/user/list` | 用户列表（可筛选 username/role） | 是 |
| PUT | `/user/update` | 更新用户信息 | 是 |
| DELETE | `/user/{id}` | 删除用户（ID=3 受保护不可删除） | 是 |
| GET | `/user/info` | 获取当前登录用户信息 | 是 |
| GET | `/user/status` | 健康检查 | 否 |

**登录请求示例：**
```json
POST /api/user/login
{
    "username": "admin",
    "password": "123456"
}

// 响应
{
    "code": 200,
    "msg": "success",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "userId": 1,
        "role": 2,
        "username": "admin",
        "realName": "管理员"
    }
}
```

### 考试服务 `/api/exam`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/exam/list` | 考试列表 |
| GET | `/exam/info/{id}` | 考试详情 |
| POST | `/exam/save` | 创建/更新考试 |
| DELETE | `/exam/{id}` | 删除考试 |
| GET | `/exam/category/list` | 分类列表 |
| POST | `/exam/category/save` | 保存分类 |
| DELETE | `/exam/category/{id}` | 删除分类 |
| GET | `/exam/question/page` | 试题分页列表 |
| POST | `/exam/question/save` | 保存试题 |
| GET | `/exam/notice/list` | 通知列表 |
| POST | `/exam/notice/save` | 保存通知 |
| GET | `/exam/invigilation/stats` | 监考统计数据 |
| GET | `/exam/invigilation/logs` | 监考日志 |
| POST | `/exam/invigilation/report` | 上报异常行为 |
| PUT | `/exam/invigilation/handle/{id}` | 处理监考日志 |

### 试卷服务 `/api/paper`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/paper/intelligent-generate` | 智能组卷（OptaPlanner AI） |
| GET | `/paper/question/page` | 试题分页 |
| POST | `/paper/question/save` | 保存试题 |
| DELETE | `/paper/question/{id}` | 删除试题 |
| GET | `/paper/list` | 试卷列表 |
| POST | `/paper/save-generated` | 保存生成的试卷 |
| GET | `/paper/content/{id}` | 查看试卷内容（含试题） |

### 评分服务 `/api/score`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/score/check-attempt/{examId}` | 检查是否可参加考试 |
| POST | `/score/submit` | 提交答案并自动评分 |
| POST | `/score/force-submit` | 强制交卷（0分） |
| GET | `/score/check-force-submit/{examId}` | 检查是否已强制交卷 |
| GET | `/score/my-list` | 我的成绩列表 |
| GET | `/score/all` | 全部成绩（可按 examId 筛选） |

### 监考服务 `/api/invigilation`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/invigilation/warning/record` | 记录违规警告 |

### 消息服务 `/api/message`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/message/send` | 发送消息 |
| GET | `/message/list/{userId}` | 获取用户消息 |

## 智能组卷说明

试卷服务集成了 **OptaPlanner** 约束求解引擎，支持根据题目池自动生成试卷：

- **硬约束**：试卷中不能出现重复题目
- **软约束**：试卷总分尽可能接近 100 分
- **计算时限**：最多计算 3 秒（可在 `application.yml` 中调整 `optaplanner.solver.termination.spent-limit`）

调用 `POST /api/paper/intelligent-generate` 即可触发生成。

## 项目特点

1. **微服务架构**：6 个独立微服务，职责清晰，可独立部署扩展
2. **数据库隔离**：每个服务独享一个数据库，数据完全隔离
3. **AI 智能组卷**：基于 OptaPlanner 约束求解器自动生成试卷
4. **自动评分**：支持单选/多选/判断题自动评分，主观题支持关键词匹配
5. **考试监考**：独立的监考日志和违规警告记录系统
6. **JWT 无状态认证**：Gateway 统一鉴权，用户信息通过请求头传递

## 注意事项

- `docker/` 目录为占位目录，暂无可用的 Docker Compose 配置
- 项目为纯后端 API 服务，不含前端界面，前端需独立开发
- scoring-service 的 POM 中引入了 exam-service 作为直接依赖（编译时耦合），若需完全微服务化可改为纯 Feign 调用
- invigilation-service 的部分包路径不规范，建议后续统一为 `com.exam.invigilation`
- 所有敏感配置（数据库密码、JWT 秘钥）均硬编码在 yml 文件中，生产环境建议迁移至 Nacos 配置中心
- 项目无单元测试，建议后续补充
