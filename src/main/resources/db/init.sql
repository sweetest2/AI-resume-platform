-- AI Resume Platform 数据库初始化脚本
-- 数据库: ai_resume

CREATE DATABASE IF NOT EXISTS ai_resume
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE ai_resume;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(256) NOT NULL COMMENT '密码(BCrypt)',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 简历表
DROP TABLE IF EXISTS `resume`;
CREATE TABLE `resume` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(256) NOT NULL COMMENT '简历标题',
    `content` TEXT NOT NULL COMMENT '简历原始内容(文本)',
    `structured_data` JSON DEFAULT NULL COMMENT '简历结构化JSON数据',
    `version` INT NOT NULL DEFAULT 1 COMMENT '当前版本号',
    `file_url` VARCHAR(512) DEFAULT NULL COMMENT '文件URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历表';

-- 简历版本表
DROP TABLE IF EXISTS `resume_version`;
CREATE TABLE `resume_version` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `version` INT NOT NULL COMMENT '版本号',
    `content` TEXT COMMENT '版本内容',
    `structured_data` JSON DEFAULT NULL COMMENT '结构化JSON',
    `change_log` VARCHAR(512) DEFAULT NULL COMMENT '变更说明',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历版本表';

-- 岗位JD表
DROP TABLE IF EXISTS `job_description`;
CREATE TABLE `job_description` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `job_title` VARCHAR(256) NOT NULL COMMENT '岗位名称',
    `company_name` VARCHAR(256) DEFAULT NULL COMMENT '公司名称',
    `content` TEXT NOT NULL COMMENT 'JD原始文本',
    `parsed_data` JSON DEFAULT NULL COMMENT 'JD解析后的结构化JSON',
    `keywords` VARCHAR(1024) DEFAULT NULL COMMENT '关键词(逗号分隔)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位JD表';

-- 面试会话题
DROP TABLE IF EXISTS `interview_session`;
CREATE TABLE `interview_session` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `jd_id` BIGINT NOT NULL COMMENT 'JD ID',
    `round_type` VARCHAR(32) NOT NULL DEFAULT 'comprehensive' COMMENT '面试轮次: technical/behavioral/comprehensive',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ongoing' COMMENT '状态: ongoing/completed',
    `total_score` INT DEFAULT NULL COMMENT '总分',
    `question_count` INT DEFAULT NULL COMMENT '题目数量',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试会话题';

-- 面试题目表
DROP TABLE IF EXISTS `interview_question`;
CREATE TABLE `interview_question` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `session_id` BIGINT NOT NULL COMMENT '面试会话ID',
    `question_order` INT NOT NULL COMMENT '题目序号',
    `question` TEXT NOT NULL COMMENT '题目内容',
    `type` VARCHAR(32) DEFAULT 'technical' COMMENT '题目类型: technical/behavioral',
    `difficulty` VARCHAR(32) DEFAULT 'medium' COMMENT '难度: easy/medium/hard',
    `expected_points` JSON DEFAULT NULL COMMENT '期望得分点JSON',
    `follow_up` TEXT DEFAULT NULL COMMENT '追问方向',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试题目表';

-- 面试回答表
DROP TABLE IF EXISTS `interview_answer`;
CREATE TABLE `interview_answer` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `question_id` BIGINT NOT NULL COMMENT '题目ID',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `answer` TEXT COMMENT '用户回答内容',
    `score` INT DEFAULT NULL COMMENT 'AI评分(0-100)',
    `score_breakdown` JSON DEFAULT NULL COMMENT '评分明细JSON',
    `strengths` TEXT DEFAULT NULL COMMENT '优点',
    `weaknesses` TEXT DEFAULT NULL COMMENT '不足',
    `suggestion` TEXT DEFAULT NULL COMMENT '改进建议',
    `model_answer` TEXT DEFAULT NULL COMMENT '参考答案',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试回答表';

-- 分析报告表
DROP TABLE IF EXISTS `analysis_report`;
CREATE TABLE `analysis_report` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `jd_id` BIGINT NOT NULL COMMENT 'JD ID',
    `match_score` INT DEFAULT NULL COMMENT '匹配分数(0-100)',
    `optimization_suggestions` JSON DEFAULT NULL COMMENT '简历优化建议JSON',
    `jd_analysis` JSON DEFAULT NULL COMMENT 'JD分析结果JSON',
    `interview_summary` JSON DEFAULT NULL COMMENT '面试汇总JSON',
    `report_content` TEXT DEFAULT NULL COMMENT '综合报告内容',
    `status` VARCHAR(32) NOT NULL DEFAULT 'generating' COMMENT '状态: generating/completed/failed',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分析报告表';
