-- ============================================================
-- infra-system 模块 - 定时任务日志新增 trace_id
-- 生成时间: 2026-03-05
-- ============================================================

ALTER TABLE `sys_schedule_job_log`
  ADD COLUMN `trace_id` varchar(64) DEFAULT NULL COMMENT 'Trace ID' AFTER `error_message`;

CREATE INDEX `idx_trace_id` ON `sys_schedule_job_log`(`trace_id`);
