-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_resume DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_resume;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 简历表
CREATE TABLE IF NOT EXISTS `resume` (
    `id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `content` TEXT,
    `structured_data` JSON DEFAULT NULL,
    `version` INT DEFAULT 1,
    `file_url` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 简历版本表
CREATE TABLE IF NOT EXISTS `resume_version` (
    `id` BIGINT NOT NULL,
    `resume_id` BIGINT NOT NULL,
    `version` INT NOT NULL,
    `content` TEXT,
    `structured_data` JSON DEFAULT NULL,
    `change_log` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 岗位JD表
CREATE TABLE IF NOT EXISTS `job_description` (
    `id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `job_title` VARCHAR(100) NOT NULL,
    `company_name` VARCHAR(100) DEFAULT NULL,
    `content` TEXT,
    `parsed_data` JSON DEFAULT NULL,
    `keywords` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 面试会话表
CREATE TABLE IF NOT EXISTS `interview_session` (
    `id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `resume_id` BIGINT DEFAULT NULL,
    `jd_id` BIGINT DEFAULT NULL,
    `round_type` VARCHAR(20) NOT NULL COMMENT 'technical/behavioral/comprehensive',
    `status` VARCHAR(20) DEFAULT 'ongoing',
    `total_score` INT DEFAULT NULL,
    `question_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 面试题目表
CREATE TABLE IF NOT EXISTS `interview_question` (
    `id` BIGINT NOT NULL,
    `session_id` BIGINT NOT NULL,
    `question_order` INT NOT NULL,
    `question` TEXT NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'technical/behavioral',
    `difficulty` VARCHAR(10) DEFAULT 'medium',
    `expected_points` JSON DEFAULT NULL,
    `follow_up` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 面试回答表
CREATE TABLE IF NOT EXISTS `interview_answer` (
    `id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `session_id` BIGINT NOT NULL,
    `answer` TEXT,
    `score` INT DEFAULT NULL,
    `score_breakdown` JSON DEFAULT NULL,
    `strengths` JSON DEFAULT NULL,
    `weaknesses` JSON DEFAULT NULL,
    `suggestion` TEXT DEFAULT NULL,
    `model_answer` TEXT DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 分析报告表
CREATE TABLE IF NOT EXISTS `analysis_report` (
    `id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `resume_id` BIGINT DEFAULT NULL,
    `jd_id` BIGINT DEFAULT NULL,
    `match_score` INT DEFAULT NULL,
    `optimization_suggestions` JSON DEFAULT NULL,
    `jd_analysis` JSON DEFAULT NULL,
    `interview_summary` JSON DEFAULT NULL,
    `report_content` TEXT DEFAULT NULL,
    `status` VARCHAR(20) DEFAULT 'generating',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
