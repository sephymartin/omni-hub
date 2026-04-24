-- ========================================
-- 菜单管理架构重构：sys_menu 重构为 sys_permission
-- 模块：基础设施-系统管理
-- 生成时间：2026-03-02
-- ========================================

-- ----------------------------------------
-- 1. 创建新的 sys_permission 表
-- ----------------------------------------
CREATE TABLE `sys_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父权限ID（用于权限分组）',
  `permission_code` varchar(100) NOT NULL DEFAULT '' COMMENT '权限代码（如 system:user:add）',
  `permission_name` varchar(100) NOT NULL DEFAULT '' COMMENT '权限名称',
  `permission_type` varchar(20) NOT NULL DEFAULT '' COMMENT '权限类型（menu/button/api）',
  `resource_urls` json DEFAULT NULL COMMENT 'API资源路径列表（JSON数组）',
  `description` varchar(255) DEFAULT '' COMMENT '权限描述',
  `sort` smallint NOT NULL DEFAULT '100' COMMENT '排序',
  `status_code` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0-禁用，1-启用）',
  `sys_build_in` tinyint NOT NULL DEFAULT '0' COMMENT '系统内建',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bigint NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，非0-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code_deleted` (`permission_code`, `deleted`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_permission_type` (`permission_type`)
) ENGINE=InnoDB COMMENT='系统权限表';

-- ----------------------------------------
-- 2. 迁移数据：从 sys_menu 迁移到 sys_permission
--    只迁移有权限标识的记录（保留权限数据，丢弃路由数据）
-- ----------------------------------------
INSERT INTO sys_permission (
  id, 
  parent_id, 
  permission_code, 
  permission_name, 
  permission_type, 
  resource_urls, 
  description,
  sort,
  status_code,
  sys_build_in,
  created_by,
  created_time,
  updated_by,
  updated_time,
  deleted
)
SELECT 
  id, 
  parent_id,
  permission AS permission_code,
  menu_label AS permission_name,
  CASE 
    WHEN menu_type = 'menu' THEN 'menu'
    WHEN menu_type = 'button' THEN 'button'
    ELSE 'api'
  END AS permission_type,
  CASE 
    WHEN resource_url IS NOT NULL AND resource_url != '' THEN JSON_ARRAY(resource_url)
    ELSE NULL
  END AS resource_urls,
  '' AS description,
  sort,
  menu_status AS status_code,
  sys_build_in,
  created_by,
  created_time,
  updated_by,
  updated_time,
  deleted
FROM sys_menu
WHERE permission IS NOT NULL AND permission != '';

-- ----------------------------------------
-- 3. 重命名关联表：sys_role_menu -> sys_role_permission
-- ----------------------------------------
RENAME TABLE sys_role_menu TO sys_role_permission;

-- ----------------------------------------
-- 4. 调整关联表字段名：menu_id -> permission_id
-- ----------------------------------------
ALTER TABLE sys_role_permission 
  CHANGE COLUMN menu_id permission_id bigint NOT NULL COMMENT '权限ID';

-- ----------------------------------------
-- 5. 备份旧表（重命名为 sys_menu_backup）
--    注意：不直接删除，保留备份以便回滚
-- ----------------------------------------
RENAME TABLE sys_menu TO sys_menu_backup;

-- ----------------------------------------
-- 说明：
-- 1. sys_menu_backup 表包含完整的旧数据，可用于回滚
-- 2. 如果确认迁移成功且不需要回滚，可手动执行：DROP TABLE sys_menu_backup;
-- 3. 权限数据已迁移到 sys_permission 表
-- 4. 前端路由配置将在代码中维护，不再依赖数据库
-- ----------------------------------------
