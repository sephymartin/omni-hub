-- ============================================================
-- infra-system 模块 - 定时任务管理系统建表脚本
-- 生成时间: 2026-03-04
-- ============================================================

-- -----------------------------------------------------------
-- 1. 定时任务主表
-- -----------------------------------------------------------
CREATE TABLE `sys_schedule_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_name` varchar(128) NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_description` varchar(255) DEFAULT NULL COMMENT '任务描述',
  `bean_name` varchar(128) NOT NULL DEFAULT '' COMMENT 'Bean名称',
  `cron_expression` varchar(128) NOT NULL DEFAULT '' COMMENT 'Cron表达式',
  `job_params` json DEFAULT NULL COMMENT '任务参数（JSON格式）',
  `job_status` tinyint NOT NULL DEFAULT '0' COMMENT '任务状态（0-禁用，1-启用）',
  `last_execute_time` datetime DEFAULT NULL COMMENT '最后执行时间',
  `next_execute_time` datetime DEFAULT NULL COMMENT '下次执行时间',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_job_name_deleted` (`job_name`, `deleted`),
  KEY `idx_bean_name` (`bean_name`),
  KEY `idx_job_status` (`job_status`)
) ENGINE=InnoDB COMMENT='定时任务主表';

-- -----------------------------------------------------------
-- 2. 定时任务执行日志表
-- -----------------------------------------------------------
CREATE TABLE `sys_schedule_job_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_id` bigint NOT NULL COMMENT '任务ID',
  `job_name` varchar(128) NOT NULL DEFAULT '' COMMENT '任务名称',
  `execute_time` datetime NOT NULL COMMENT '执行时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `duration_ms` int DEFAULT NULL COMMENT '执行耗时（毫秒）',
  `execute_status` tinyint NOT NULL DEFAULT '0' COMMENT '执行状态（0-执行中，1-成功，2-失败）',
  `execute_result` varchar(500) DEFAULT NULL COMMENT '执行结果',
  `error_message` text DEFAULT NULL COMMENT '错误信息',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_job_id` (`job_id`),
  KEY `idx_job_name` (`job_name`),
  KEY `idx_execute_time` (`execute_time`),
  KEY `idx_execute_status` (`execute_status`)
) ENGINE=InnoDB COMMENT='定时任务执行日志表';
