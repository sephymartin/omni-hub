-- ========================================
-- 修复 sys_permission 表的父子级关系
-- 模块：基础设施-系统管理
-- 生成时间：2026-03-02
-- 说明：基于实际数据分析生成的修复脚本
-- ========================================

-- ----------------------------------------
-- 1. 修复无效的 parent_id（指向不存在的记录）
-- ----------------------------------------

-- 1.1 修复 system:dict:view (id=1500) 的 parent_id=1000（不存在）→ 改为 id=1 (system:view)
UPDATE sys_permission
SET parent_id = 1,
    updated_time = NOW()
WHERE id = 1500
    AND deleted = 0
    AND parent_id = 1000;

-- ----------------------------------------
-- 2. 修复应该有关联但 parent_id=0 的记录（根据 permission_code 层级关系）
-- ----------------------------------------

-- 2.1 system 模块权限修复
-- system:role:view (id=8) → system:view (id=1)
UPDATE sys_permission
SET parent_id = 1,
    updated_time = NOW()
WHERE id = 8
    AND deleted = 0
    AND permission_code = 'system:role:view'
    AND parent_id = 0;

-- system:role:status (id=12) → system:role:view (id=8)
UPDATE sys_permission
SET parent_id = 8,
    updated_time = NOW()
WHERE id = 12
    AND deleted = 0
    AND permission_code = 'system:role:status'
    AND parent_id = 0;

-- system:dept:view (id=17) → system:view (id=1)
UPDATE sys_permission
SET parent_id = 1,
    updated_time = NOW()
WHERE id = 17
    AND deleted = 0
    AND permission_code = 'system:dept:view'
    AND parent_id = 0;

-- system:dept:add (id=18) → system:dept:view (id=17)
UPDATE sys_permission
SET parent_id = 17,
    updated_time = NOW()
WHERE id = 18
    AND deleted = 0
    AND permission_code = 'system:dept:add'
    AND parent_id = 0;

-- system:dept:edit (id=19) → system:dept:view (id=17)
UPDATE sys_permission
SET parent_id = 17,
    updated_time = NOW()
WHERE id = 19
    AND deleted = 0
    AND permission_code = 'system:dept:edit'
    AND parent_id = 0;

-- system:dept:delete (id=20) → system:dept:view (id=17)
UPDATE sys_permission
SET parent_id = 17,
    updated_time = NOW()
WHERE id = 20
    AND deleted = 0
    AND permission_code = 'system:dept:delete'
    AND parent_id = 0;

-- system:menu:view (id=1504) → system:view (id=1)
UPDATE sys_permission
SET parent_id = 1,
    updated_time = NOW()
WHERE id = 1504
    AND deleted = 0
    AND permission_code = 'system:menu:view'
    AND parent_id = 0;

-- system:menu:add (id=1505) → system:menu:view (id=1504)
UPDATE sys_permission
SET parent_id = 1504,
    updated_time = NOW()
WHERE id = 1505
    AND deleted = 0
    AND permission_code = 'system:menu:add'
    AND parent_id = 0;

-- system:menu:edit (id=1506) → system:menu:view (id=1504)
UPDATE sys_permission
SET parent_id = 1504,
    updated_time = NOW()
WHERE id = 1506
    AND deleted = 0
    AND permission_code = 'system:menu:edit'
    AND parent_id = 0;

-- system:menu:delete (id=1507) → system:menu:view (id=1504)
UPDATE sys_permission
SET parent_id = 1504,
    updated_time = NOW()
WHERE id = 1507
    AND deleted = 0
    AND permission_code = 'system:menu:delete'
    AND parent_id = 0;

-- 2.2 saobei 模块权限修复
-- saobei:merchant:view (id=22) → saobei:view (id=21)
UPDATE sys_permission
SET parent_id = 21,
    updated_time = NOW()
WHERE id = 22
    AND deleted = 0
    AND permission_code = 'saobei:merchant:view'
    AND parent_id = 0;

-- saobei:merchant:add (id=23) → saobei:merchant:view (id=22)
UPDATE sys_permission
SET parent_id = 22,
    updated_time = NOW()
WHERE id = 23
    AND deleted = 0
    AND permission_code = 'saobei:merchant:add'
    AND parent_id = 0;

-- saobei:merchant:edit (id=24) → saobei:merchant:view (id=22)
UPDATE sys_permission
SET parent_id = 22,
    updated_time = NOW()
WHERE id = 24
    AND deleted = 0
    AND permission_code = 'saobei:merchant:edit'
    AND parent_id = 0;

-- saobei:merchant:delete (id=25) → saobei:merchant:view (id=22)
UPDATE sys_permission
SET parent_id = 22,
    updated_time = NOW()
WHERE id = 25
    AND deleted = 0
    AND permission_code = 'saobei:merchant:delete'
    AND parent_id = 0;

-- saobei:token:view (id=26) → saobei:view (id=21)
UPDATE sys_permission
SET parent_id = 21,
    updated_time = NOW()
WHERE id = 26
    AND deleted = 0
    AND permission_code = 'saobei:token:view'
    AND parent_id = 0;

-- saobei:token:add (id=27) → saobei:token:view (id=26)
UPDATE sys_permission
SET parent_id = 26,
    updated_time = NOW()
WHERE id = 27
    AND deleted = 0
    AND permission_code = 'saobei:token:add'
    AND parent_id = 0;

-- saobei:token:delete (id=28) → saobei:token:view (id=26)
UPDATE sys_permission
SET parent_id = 26,
    updated_time = NOW()
WHERE id = 28
    AND deleted = 0
    AND permission_code = 'saobei:token:delete'
    AND parent_id = 0;

-- saobei:payment:view (id=29) → saobei:view (id=21)
UPDATE sys_permission
SET parent_id = 21,
    updated_time = NOW()
WHERE id = 29
    AND deleted = 0
    AND permission_code = 'saobei:payment:view'
    AND parent_id = 0;

-- saobei:payment:export (id=30) → saobei:payment:view (id=29)
UPDATE sys_permission
SET parent_id = 29,
    updated_time = NOW()
WHERE id = 30
    AND deleted = 0
    AND permission_code = 'saobei:payment:export'
    AND parent_id = 0;

-- ----------------------------------------
-- 3. 通用修复：修复其他可能的无效 parent_id
-- ----------------------------------------

-- 3.1 修复 parent_id 为 NULL 的记录，设置为 0（根节点）
UPDATE sys_permission
SET parent_id = 0,
    updated_time = NOW()
WHERE deleted = 0
    AND parent_id IS NULL;

-- 3.2 修复指向不存在记录的 parent_id（除了上面已修复的）
UPDATE sys_permission p1
LEFT JOIN sys_permission p2 ON p1.parent_id = p2.id AND p2.deleted = 0
SET p1.parent_id = 0,
    p1.updated_time = NOW()
WHERE p1.deleted = 0
    AND p1.parent_id != 0
    AND p2.id IS NULL;

-- 3.3 修复指向自己的记录
UPDATE sys_permission
SET parent_id = 0,
    updated_time = NOW()
WHERE deleted = 0
    AND id = parent_id;

-- 3.4 修复指向已删除记录的 parent_id
UPDATE sys_permission p1
LEFT JOIN sys_permission p2 ON p1.parent_id = p2.id
SET p1.parent_id = 0,
    p1.updated_time = NOW()
WHERE p1.deleted = 0
    AND p1.parent_id != 0
    AND (p2.id IS NULL OR p2.deleted != 0);

-- ----------------------------------------
-- 4. 验证修复结果
-- ----------------------------------------

-- 4.1 验证所有记录的 parent_id 都有效
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN parent_id = 0 OR parent_id IS NULL THEN 1 ELSE 0 END) AS root_count,
    SUM(CASE WHEN parent_id != 0 AND parent_id IS NOT NULL THEN 1 ELSE 0 END) AS child_count,
    SUM(CASE 
        WHEN parent_id = 0 OR parent_id IS NULL THEN 0
        WHEN EXISTS (
            SELECT 1 FROM sys_permission p2 
            WHERE p2.id = p1.parent_id AND p2.deleted = 0
        ) THEN 0
        ELSE 1
    END) AS invalid_parent_count
FROM sys_permission p1
WHERE p1.deleted = 0;

-- 4.2 显示修复后的树形结构（前3层）
SELECT 
    p1.id,
    p1.permission_code,
    p1.permission_name,
    p1.parent_id,
    p2.permission_code AS parent_permission_code,
    p2.permission_name AS parent_permission_name,
    CASE 
        WHEN p1.parent_id = 0 THEN '根节点'
        WHEN p1.parent_id IS NOT NULL AND p2.id IS NOT NULL THEN '正常'
        ELSE '异常'
    END AS status
FROM sys_permission p1
LEFT JOIN sys_permission p2 ON p1.parent_id = p2.id AND p2.deleted = 0
WHERE p1.deleted = 0
ORDER BY p1.permission_code;

-- ----------------------------------------
-- 说明：
-- 1. 此脚本修复了以下问题：
--    - id=1500 (system:dict:view) 的 parent_id=1000（不存在）→ 改为 id=1
--    - 19 个应该有关联但 parent_id=0 的记录，根据 permission_code 层级关系修复
--    - parent_id 为 NULL 的记录
--    - parent_id 指向不存在或已删除记录的记录
--    - parent_id 指向自己的记录
-- 2. 修复策略：
--    - 根据 permission_code 的层级关系（如 system:role:view → system:view）确定正确的 parent_id
--    - 对于无法确定父节点的记录，设置为 0（根节点）
-- 3. 执行后运行验证查询，确认修复结果
-- 4. 建议执行前备份数据
-- ----------------------------------------
