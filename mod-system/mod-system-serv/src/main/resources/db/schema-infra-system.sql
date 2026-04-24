-- ============================================================
-- infra-system 模块建表脚本
-- 生成时间: 2026-01-30
-- ============================================================

-- -----------------------------------------------------------
-- 1. 系统用户表
-- -----------------------------------------------------------
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(32) NOT NULL COMMENT '登录名',
  `pwd` varchar(255) NOT NULL COMMENT '密码',
  `email` varchar(255) DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(32) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `nickname` varchar(32) DEFAULT NULL COMMENT '昵称',
  `gender` varchar(32) DEFAULT NULL COMMENT '性别',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注信息',
  `user_status` varchar(32) NOT NULL DEFAULT 'ENABLED' COMMENT '用户状态',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

-- -----------------------------------------------------------
-- 2. 系统角色表
-- -----------------------------------------------------------
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(32) NOT NULL COMMENT '角色代码',
  `role_label` varchar(32) NOT NULL COMMENT '角色名称',
  `role_status` varchar(32) NOT NULL COMMENT '角色状态',
  `sys_build_in` tinyint DEFAULT '0' COMMENT '是否系统内置',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_role_code` (`role_code`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统角色表';

-- -----------------------------------------------------------
-- 3. 系统菜单表
-- -----------------------------------------------------------
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父菜单ID',
  `menu_code` varchar(32) NOT NULL COMMENT '菜单代码',
  `menu_label` varchar(32) NOT NULL COMMENT '菜单名称',
  `permission` varchar(100) NOT NULL DEFAULT '' COMMENT '权限标识',
  `menu_type` varchar(32) NOT NULL DEFAULT 'menu' COMMENT '菜单类型',
  `sort` smallint NOT NULL DEFAULT '100' COMMENT '显示顺序',
  `router_redirect` varchar(255) DEFAULT NULL COMMENT '前端路由重定向',
  `router_path` varchar(200) DEFAULT '' COMMENT '前端路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '前端路由组件路径',
  `meta` json DEFAULT NULL COMMENT '前端路由其他信息',
  `icon` varchar(32) DEFAULT '' COMMENT '菜单图标',
  `resource_url` varchar(255) DEFAULT NULL COMMENT '后端接口url',
  `menu_status` tinyint NOT NULL DEFAULT '0' COMMENT '菜单状态',
  `visible` tinyint NOT NULL DEFAULT '1' COMMENT '是否可见',
  `sys_build_in` tinyint DEFAULT '0' COMMENT '系统内建',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统菜单表';

-- -----------------------------------------------------------
-- 4. 系统部门表
-- -----------------------------------------------------------
CREATE TABLE `sys_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父部门ID',
  `dept_label` varchar(32) NOT NULL COMMENT '部门名称',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_dept_label` (`dept_label`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统部门表';

-- -----------------------------------------------------------
-- 5. 系统职位表
-- -----------------------------------------------------------
CREATE TABLE `sys_position` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `position_label` varchar(32) NOT NULL COMMENT '职位名称',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_label` (`position_label`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统职位表';

-- -----------------------------------------------------------
-- 6. 用户角色关联表
-- -----------------------------------------------------------
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';

-- -----------------------------------------------------------
-- 7. 用户部门关联表
-- -----------------------------------------------------------
CREATE TABLE `sys_user_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_rela` (`user_id`, `dept_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户部门关联表';

-- -----------------------------------------------------------
-- 8. 用户职位关联表
-- -----------------------------------------------------------
CREATE TABLE `sys_user_position` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `position_id` bigint NOT NULL COMMENT '职位ID',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_rela` (`user_id`, `position_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户职位关联表';

-- -----------------------------------------------------------
-- 9. 角色菜单关联表
-- -----------------------------------------------------------
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色菜单关联表';

-- -----------------------------------------------------------
-- 10. 数据字典表
-- -----------------------------------------------------------
CREATE TABLE `sys_dict` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `parent_dict_code` varchar(32) DEFAULT NULL COMMENT '父级码值',
  `dict_type` varchar(50) NOT NULL COMMENT '字典类型',
  `dict_code` varchar(30) NOT NULL COMMENT '字典键',
  `dict_label` varchar(255) DEFAULT NULL COMMENT '字典显示值',
  `disabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否失效',
  `dict_sort` smallint NOT NULL DEFAULT '0' COMMENT '排序',
  `dict_desc` varchar(100) DEFAULT NULL COMMENT '描述说明',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_type_code` (`dict_type`, `dict_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典表';

-- -----------------------------------------------------------
-- 11. 系统配置表
-- -----------------------------------------------------------
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `item_key` varchar(255) NOT NULL COMMENT '配置 key',
  `item_val` varchar(2000) NOT NULL COMMENT '配置值',
  `remark` varchar(255) DEFAULT NULL COMMENT '描述信息',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_key` (`item_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统配置表';

-- -----------------------------------------------------------
-- 12. 长文本存储表
-- -----------------------------------------------------------
CREATE TABLE `sys_long_text` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tags` varchar(255) NOT NULL COMMENT '标签',
  `md5_hash` varchar(32) NOT NULL COMMENT 'MD5哈希',
  `content` longtext NOT NULL COMMENT '内容',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_md5_hash` (`md5_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='长文本存储表';

-- -----------------------------------------------------------
-- 13. 文件存储表
-- -----------------------------------------------------------
CREATE TABLE `sys_file` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(255) NOT NULL COMMENT '文件名',
  `storage_type` int DEFAULT NULL COMMENT '存储类型',
  `storage_path` varchar(500) NOT NULL COMMENT '存储路径',
  `file_hash` varchar(64) DEFAULT NULL COMMENT '文件哈希',
  `file_suffix` varchar(32) DEFAULT NULL COMMENT '文件后缀',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_hash` (`file_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件存储表';

-- -----------------------------------------------------------
-- 14. 登录日志表
-- -----------------------------------------------------------
CREATE TABLE `sys_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL COMMENT '登录用户名',
  `login_method` varchar(32) DEFAULT NULL COMMENT '登录方式',
  `ip_int` int DEFAULT NULL COMMENT 'IP整数形式',
  `ip` varchar(64) DEFAULT NULL COMMENT 'IP地址',
  `login_location` varchar(255) DEFAULT NULL COMMENT '登录地点',
  `login_time` datetime DEFAULT NULL COMMENT '登录时间',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='登录日志表';

-- -----------------------------------------------------------
-- 15. 系统通知表
-- -----------------------------------------------------------
CREATE TABLE `sys_notify` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notify_type` varchar(32) NOT NULL COMMENT '通知类型',
  `content` text COMMENT '通知内容',
  `notify_time` datetime DEFAULT NULL COMMENT '通知时间',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_notify_time` (`notify_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统通知表';

-- -----------------------------------------------------------
-- 16. 短信发送记录表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_message` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mobile` varchar(32) NOT NULL COMMENT '发送的手机号码',
  `template_key` varchar(100) DEFAULT NULL COMMENT '模板key',
  `message` varchar(255) NOT NULL DEFAULT '' COMMENT '短信内容',
  `send_status` smallint DEFAULT '0' COMMENT '发送状态, 0-未发送, 1-指令发送成功, 2-指令发送失败',
  `deliver_result` varchar(500) DEFAULT NULL COMMENT '通道发送结果',
  `error` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `channel` varchar(30) DEFAULT '' COMMENT '发送通道',
  `channel_no` varchar(255) DEFAULT '' COMMENT '通道ID',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_mobile` (`mobile`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信发送记录表';

-- -----------------------------------------------------------
-- 17. 短信通道配置表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_channel` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `channel_type` varchar(32) NOT NULL DEFAULT '' COMMENT '短信通道厂商',
  `channel_status` tinyint NOT NULL DEFAULT '0' COMMENT '通道状态,1-开启,0-关闭',
  `channel_config` json DEFAULT NULL COMMENT '通道配置json',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信通道配置表';

-- -----------------------------------------------------------
-- 18. 短信模板表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_template` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tpl_code` varchar(32) NOT NULL DEFAULT '' COMMENT '模板code',
  `template` varchar(255) NOT NULL DEFAULT '' COMMENT '模板内容',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_tpl_code` (`tpl_code`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信模板表';

-- -----------------------------------------------------------
-- 19. 短信模板通道关联表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_tpl_channel` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tpl_code` varchar(32) NOT NULL COMMENT '短信模板code',
  `channel_id` bigint NOT NULL COMMENT '用来发送的通道ID',
  `use_template` tinyint NOT NULL DEFAULT '0' COMMENT '是否使用模板发送短信',
  `channel_send_config` json DEFAULT NULL COMMENT '通道发送配置',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信模板通道关联表';

-- -----------------------------------------------------------
-- 20. 短信黑名单表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_blacklist` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mobile` varchar(32) NOT NULL COMMENT '拉黑的手机号码',
  `remark` varchar(255) DEFAULT '' COMMENT '备注信息',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unq_mobile` (`mobile`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信黑名单表';

-- -----------------------------------------------------------
-- 21. 短信白名单表
-- -----------------------------------------------------------
CREATE TABLE `sys_sms_whitelist` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `mobile` varchar(32) NOT NULL COMMENT '允许发送的手机号码',
  `remark` varchar(255) DEFAULT '' COMMENT '备注信息',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_mobile` (`mobile`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信白名单表';

-- -----------------------------------------------------------
-- 22. 字典分类表
-- -----------------------------------------------------------
CREATE TABLE `sys_dict_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type_code` varchar(50) NOT NULL DEFAULT '' COMMENT '分类代码（唯一）',
  `type_name` varchar(100) NOT NULL DEFAULT '' COMMENT '分类名称',
  `parent_type_code` varchar(50) DEFAULT NULL COMMENT '父分类代码（NULL或空字符串表示顶级分类）',
  `type_desc` varchar(255) DEFAULT NULL COMMENT '分类描述',
  `sort_order` smallint NOT NULL DEFAULT '0' COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用（1-启用，0-禁用）',
  `sys_build_in` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否系统内置（1-系统内置，0-人工添加）',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`),
  KEY `idx_parent_type_code` (`parent_type_code`),
  KEY `idx_enabled` (`enabled`),
  KEY `idx_sys_build_in` (`sys_build_in`)
) ENGINE=InnoDB COMMENT='字典分类表';

-- -----------------------------------------------------------
-- 23. 字典明细表
-- -----------------------------------------------------------
CREATE TABLE `sys_dict_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type_code` varchar(50) NOT NULL DEFAULT '' COMMENT '所属分类代码（关联 sys_dict_type.type_code）',
  `item_code` varchar(50) NOT NULL DEFAULT '' COMMENT '明细代码',
  `item_label` varchar(100) NOT NULL DEFAULT '' COMMENT '明细显示值',
  `parent_item_code` varchar(50) DEFAULT NULL COMMENT '父明细代码（NULL或空字符串表示顶级明细）',
  `item_value` varchar(255) DEFAULT NULL COMMENT '明细值（可选，用于存储额外值）',
  `item_desc` varchar(255) DEFAULT NULL COMMENT '明细描述',
  `sort_order` smallint NOT NULL DEFAULT '0' COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用（1-启用，0-禁用）',
  `sys_build_in` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否系统内置（1-系统内置，0-人工添加）',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`, `item_code`),
  KEY `idx_type_code` (`type_code`),
  KEY `idx_parent_item_code` (`parent_item_code`),
  KEY `idx_enabled` (`enabled`),
  KEY `idx_sys_build_in` (`sys_build_in`)
) ENGINE=InnoDB COMMENT='字典明细表';
