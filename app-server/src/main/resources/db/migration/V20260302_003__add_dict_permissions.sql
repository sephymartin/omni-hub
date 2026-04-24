-- ========================================
-- 补充字典管理权限数据
-- 模块：基础设施-系统管理
-- 生成时间：2026-03-02
-- ========================================

-- 字典管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1500, 1000, 'system:dict:view', '字典管理-查看', 'menu', 150, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1501, 1500, 'system:dict:add', '字典管理-新增', 'button', 151, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1502, 1500, 'system:dict:edit', '字典管理-编辑', 'button', 152, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1503, 1500, 'system:dict:delete', '字典管理-删除', 'button', 153, 1, 1);

-- 为超级管理员角色授予字典管理权限
INSERT INTO sys_role_permission (role_id, permission_id)
VALUES 
  (1, 1500),
  (1, 1501),
  (1, 1502),
  (1, 1503)
ON DUPLICATE KEY UPDATE role_id = role_id;

-- ----------------------------------------
-- 说明：
-- 1. 权限ID: 1500-1503 (字典管理)
-- 2. 包含权限：
--    - system:dict:view   (查看)
--    - system:dict:add    (新增)
--    - system:dict:edit   (编辑)
--    - system:dict:delete (删除)
-- ----------------------------------------
