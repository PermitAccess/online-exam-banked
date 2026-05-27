-- ==================================================
-- 在线考试系统 · 一键初始化全部数据库
-- 使用方法: 用 root 账号登录 MySQL 后执行
--   mysql -u root -p < init-database.sql
-- ==================================================

-- 1. 创建 6 个数据库
CREATE DATABASE IF NOT EXISTS online_exam_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_paper DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_scoring DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_invigilation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS online_exam_message DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- ==================== 数据库: online_exam_user ====================
USE online_exam_user;

CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '密码（建议 BCrypt 加密）',
    `real_name`   VARCHAR(50)  COMMENT '真实姓名',
    `role`        INT          DEFAULT 1 COMMENT '角色: 0=学生, 1=教师, 2=管理员',
    `status`      INT          DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==================== 数据库: online_exam_exam ====================
USE online_exam_exam;

CREATE TABLE IF NOT EXISTS `exam` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `title`       VARCHAR(200) NOT NULL COMMENT '考试名称',
    `start_time`  DATETIME     COMMENT '开始时间',
    `end_time`    DATETIME     COMMENT '结束时间',
    `description` TEXT         COMMENT '考试说明',
    `creator_id`  BIGINT       COMMENT '创建人用户ID',
    `paper_id`    BIGINT       COMMENT '关联试卷ID',
    `total_score` INT          DEFAULT 100 COMMENT '总分',
    `max_attempts`INT          DEFAULT 1 COMMENT '最大可考次数',
    `duration`    INT          COMMENT '考试时长（分钟）',
    `status`      INT          DEFAULT 0 COMMENT '状态',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

CREATE TABLE IF NOT EXISTS `question` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `content`     TEXT         NOT NULL COMMENT '题目内容',
    `option_a`    VARCHAR(500) COMMENT '选项A',
    `option_b`    VARCHAR(500) COMMENT '选项B',
    `option_c`    VARCHAR(500) COMMENT '选项C',
    `option_d`    VARCHAR(500) COMMENT '选项D',
    `answer`      VARCHAR(500) COMMENT '正确答案',
    `score`       INT          DEFAULT 0 COMMENT '分值',
    `type`        INT          COMMENT '类型: 0=单选, 1=多选, 2=判断, 3=主观',
    `difficulty`  INT          COMMENT '难度: 1=简单, 2=中等, 3=困难',
    `category_id` BIGINT       COMMENT '分类ID',
    `paper_id`    BIGINT       COMMENT '所属试卷ID',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题表';

CREATE TABLE IF NOT EXISTS `category` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(100) NOT NULL COMMENT '分类名称',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

CREATE TABLE IF NOT EXISTS `notice` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `title`       VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content`     TEXT         COMMENT '通知内容',
    `type`        INT          COMMENT '通知类型',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

CREATE TABLE IF NOT EXISTS `invigilation_log` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `exam_id`     BIGINT       COMMENT '考试ID',
    `user_id`     BIGINT       COMMENT '用户ID',
    `username`    VARCHAR(50)  COMMENT '用户名',
    `type`        VARCHAR(50)  COMMENT '异常类型',
    `details`     TEXT         COMMENT '异常详情',
    `status`      INT          DEFAULT 0 COMMENT '处理状态: 0=未处理, 1=已处理',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='监考日志表';

-- ==================== 数据库: online_exam_paper ====================
USE online_exam_paper;

CREATE TABLE IF NOT EXISTS `paper` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `title`       VARCHAR(200) NOT NULL COMMENT '试卷名称',
    `total_score` INT          DEFAULT 100 COMMENT '总分',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

CREATE TABLE IF NOT EXISTS `question` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `content`     TEXT         NOT NULL COMMENT '题目内容',
    `option_a`    VARCHAR(500) COMMENT '选项A',
    `option_b`    VARCHAR(500) COMMENT '选项B',
    `option_c`    VARCHAR(500) COMMENT '选项C',
    `option_d`    VARCHAR(500) COMMENT '选项D',
    `answer`      VARCHAR(500) COMMENT '正确答案',
    `score`       INT          DEFAULT 0 COMMENT '分值',
    `type`        INT          COMMENT '类型: 0=单选, 1=多选, 2=判断, 3=主观',
    `difficulty`  INT          COMMENT '难度: 1=简单, 2=中等, 3=困难',
    `category_id` BIGINT       COMMENT '分类ID',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题表';

CREATE TABLE IF NOT EXISTS `paper_question` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `paper_id`    BIGINT       NOT NULL COMMENT '试卷ID',
    `question_id` BIGINT       NOT NULL COMMENT '试题ID',
    `sort`        INT          DEFAULT 0 COMMENT '试题排序'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷-试题关联表';

-- ==================== 数据库: online_exam_scoring ====================
USE online_exam_scoring;

CREATE TABLE IF NOT EXISTS `score` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `exam_id`     BIGINT       COMMENT '考试ID',
    `user_id`     BIGINT       COMMENT '用户ID',
    `total_score` INT          DEFAULT 0 COMMENT '得分',
    `is_pass`     INT          DEFAULT 0 COMMENT '是否通过: 0=未通过, 1=通过',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- ==================== 数据库: online_exam_message ====================
USE online_exam_message;

CREATE TABLE IF NOT EXISTS `message` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT       COMMENT '接收用户ID',
    `title`       VARCHAR(200) COMMENT '消息标题',
    `content`     TEXT         COMMENT '消息内容',
    `is_read`     INT          DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ==================== 数据库: online_exam_invigilation ====================
USE online_exam_invigilation;

CREATE TABLE IF NOT EXISTS `warning_log` (
    `id`           BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `exam_id`      BIGINT       COMMENT '考试ID',
    `user_id`      BIGINT       COMMENT '用户ID',
    `warning_type` VARCHAR(50)  COMMENT '警告类型',
    `description`  VARCHAR(500) COMMENT '描述',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规警告表';

-- ==================== 完成 ====================
-- 检查结果
SELECT 'online_exam_user' AS db_name, COUNT(*) AS table_count FROM online_exam_user.information_schema.TABLES WHERE table_schema='online_exam_user'
UNION ALL
SELECT 'online_exam_exam', COUNT(*) FROM information_schema.TABLES WHERE table_schema='online_exam_exam'
UNION ALL
SELECT 'online_exam_paper', COUNT(*) FROM information_schema.TABLES WHERE table_schema='online_exam_paper'
UNION ALL
SELECT 'online_exam_scoring', COUNT(*) FROM information_schema.TABLES WHERE table_schema='online_exam_scoring'
UNION ALL
SELECT 'online_exam_invigilation', COUNT(*) FROM information_schema.TABLES WHERE table_schema='online_exam_invigilation'
UNION ALL
SELECT 'online_exam_message', COUNT(*) FROM information_schema.TABLES WHERE table_schema='online_exam_message';
