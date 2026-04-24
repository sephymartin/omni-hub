-- ========================================
-- 初始化系统权限数据
-- 模块：基础设施-系统管理
-- 生成时间：2026-03-02
-- ========================================

-- ----------------------------------------
-- 1. 系统管理模块权限
-- ----------------------------------------

-- 系统管理-查看权限（父权限）
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1000, 0, 'system:view', '系统管理-查看', 'menu', 100, 1, 1);

-- 用户管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1100, 1000, 'system:user:view', '用户管理-查看', 'menu', 110, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1101, 1100, 'system:user:add', '用户管理-新增', 'button', 111, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1102, 1100, 'system:user:edit', '用户管理-编辑', 'button', 112, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1103, 1100, 'system:user:delete', '用户管理-删除', 'button', 113, 1, 1);

-- 角色管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1200, 1000, 'system:role:view', '角色管理-查看', 'menu', 120, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1201, 1200, 'system:role:add', '角色管理-新增', 'button', 121, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1202, 1200, 'system:role:edit', '角色管理-编辑', 'button', 122, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1203, 1200, 'system:role:delete', '角色管理-删除', 'button', 123, 1, 1);

-- 菜单管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1300, 1000, 'system:menu:view', '菜单管理-查看', 'menu', 130, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1301, 1300, 'system:menu:add', '菜单管理-新增', 'button', 131, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1302, 1300, 'system:menu:edit', '菜单管理-编辑', 'button', 132, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1303, 1300, 'system:menu:delete', '菜单管理-删除', 'button', 133, 1, 1);

-- 部门管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1400, 1000, 'system:dept:view', '部门管理-查看', 'menu', 140, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1401, 1400, 'system:dept:add', '部门管理-新增', 'button', 141, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1402, 1400, 'system:dept:edit', '部门管理-编辑', 'button', 142, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1403, 1400, 'system:dept:delete', '部门管理-删除', 'button', 143, 1, 1);

-- 字典管理权限
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1500, 1000, 'system:dict:view', '字典管理-查看', 'menu', 150, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1501, 1500, 'system:dict:add', '字典管理-新增', 'button', 151, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1502, 1500, 'system:dict:edit', '字典管理-编辑', 'button', 152, 1, 1);

INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, sort, status_code, sys_build_in) 
VALUES (1503, 1500, 'system:dict:delete', '字典管理-删除', 'button', 153, 1, 1);

-- ----------------------------------------
-- 2. 为超级管理员角色授予所有权限
-- ----------------------------------------

-- 假设超级管理员角色ID为1，将上述权限全部授予
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE sys_build_in = 1
ON DUPLICATE KEY UPDATE role_id = role_id;

-- ----------------------------------------
-- 说明：
-- 1. 权限ID规则：
--    - 1000: 系统管理模块
--    - 1100: 用户管理
--    - 1200: 角色管理
--    - 1300: 菜单管理
--    - 1400: 部门管理
--    - 1500: 字典管理
-- 2. 权限类型：
--    - menu: 菜单权限（控制菜单显示）
--    - button: 按钮权限（控制页面内按钮显示）
-- 3. 如需添加新模块权限，按相同规则增加即可
-- ----------------------------------------
