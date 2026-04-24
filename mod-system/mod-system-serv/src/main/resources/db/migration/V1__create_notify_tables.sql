-- ============================================================
-- infra-system 模块 - 消息通知系统建表脚本
-- 生成时间: 2026-03-04
-- ============================================================

-- -----------------------------------------------------------
-- 1. 通道配置表
-- -----------------------------------------------------------
CREATE TABLE `sys_notify_channel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_code` varchar(64) NOT NULL DEFAULT '' COMMENT '通道编码',
  `channel_name` varchar(128) NOT NULL DEFAULT '' COMMENT '通道名称',
  `channel_type` varchar(32) NOT NULL DEFAULT '' COMMENT '通道类型',
  `channel_config` json DEFAULT NULL COMMENT '通道配置（JSON格式）',
  `channel_status` tinyint NOT NULL DEFAULT '1' COMMENT '通道状态',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_channel_code_deleted` (`channel_code`, `deleted`),
  KEY `idx_channel_type` (`channel_type`)
) ENGINE=InnoDB COMMENT='通道配置表';

-- -----------------------------------------------------------
-- 2. 消息模板表
-- -----------------------------------------------------------
CREATE TABLE `sys_notify_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_code` varchar(64) NOT NULL DEFAULT '' COMMENT '模板编码',
  `template_name` varchar(128) NOT NULL DEFAULT '' COMMENT '模板名称',
  `template_content` text NOT NULL COMMENT '模板内容',
  `template_type` varchar(32) NOT NULL DEFAULT '' COMMENT '模板类型',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_template_code_deleted` (`template_code`, `deleted`)
) ENGINE=InnoDB COMMENT='消息模板表';

-- -----------------------------------------------------------
-- 3. 消息记录表
-- -----------------------------------------------------------
CREATE TABLE `sys_notify_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_id` bigint NOT NULL COMMENT '通道ID',
  `channel_code` varchar(64) NOT NULL DEFAULT '' COMMENT '通道编码',
  `template_code` varchar(64) NOT NULL DEFAULT '' COMMENT '模板编码',
  `message_content` text NOT NULL COMMENT '消息内容',
  `biz_type` varchar(64) NOT NULL DEFAULT '' COMMENT '业务类型',
  `biz_no` varchar(128) NOT NULL DEFAULT '' COMMENT '业务编号',
  `send_status` tinyint NOT NULL DEFAULT '0' COMMENT '发送状态',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `error_msg` varchar(1000) DEFAULT NULL COMMENT '错误信息',
  `dedup_expire_time` datetime DEFAULT NULL COMMENT '去重过期时间',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_channel_id` (`channel_id`),
  KEY `idx_biz_type_no` (`biz_type`, `biz_no`),
  KEY `idx_send_status` (`send_status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB COMMENT='消息记录表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 测试通道：钉钉测试通道
INSERT INTO sys_notify_channel (id, channel_code, channel_name, channel_type, channel_config, channel_status, remark, created_time, updated_time, deleted)
VALUES (1, 'dingtalk_test', '钉钉测试通道', 'dingtalk', '{"webhookUrl":"https://oapi.dingtalk.com/robot/send?access_token=test","secret":""}', 1, '测试用通道', NOW(), NOW(), 0);

-- 测试模板：测试消息模板
INSERT INTO sys_notify_template (id, template_code, template_name, template_content, template_type, remark, created_time, updated_time, deleted)
VALUES (1, 'test_template', '测试消息模板', '测试消息：#{message}', 'text', '测试用模板', NOW(), NOW(), 0);
