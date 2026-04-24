-- ============================================================
-- infra-system 模块 - 定时任务状态字段改为字符串
-- 生成时间: 2026-03-05
-- ============================================================

-- 1) job_status 改为 VARCHAR
ALTER TABLE `sys_schedule_job`
  MODIFY COLUMN `job_status` varchar(16) NOT NULL DEFAULT 'DISABLED' COMMENT '任务状态（ENABLED/DISABLED）';

-- 2) execute_status 改为 VARCHAR
ALTER TABLE `sys_schedule_job_log`
  MODIFY COLUMN `execute_status` varchar(16) NOT NULL DEFAULT 'RUNNING' COMMENT '执行状态（RUNNING/SUCCESS/FAILED）';

-- 3) 历史数据刷数
UPDATE `sys_schedule_job`
  SET `job_status` = CASE `job_status`
    WHEN '1' THEN 'ENABLED'
    WHEN '0' THEN 'DISABLED'
    ELSE `job_status`
  END;

UPDATE `sys_schedule_job_log`
  SET `execute_status` = CASE `execute_status`
    WHEN '0' THEN 'RUNNING'
    WHEN '1' THEN 'SUCCESS'
    WHEN '2' THEN 'FAILED'
    ELSE `execute_status`
  END;
