/*
 * Copyright 2022-2026 sephy.top
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package top.sephy.infra.system.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractBaseEntity;

/**
 * 定时任务执行日志表
 */
@Schema(description = "系统-定时任务执行日志表")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_schedule_job_log")
public class SysScheduleJobLogDO extends AbstractBaseEntity {

    /**
     * 任务ID
     */
    @TableField(value = "job_id")
    @Schema(description = "任务ID")
    private Long jobId;

    /**
     * 任务名称
     */
    @TableField(value = "job_name")
    @Schema(description = "任务名称")
    private String jobName;

    /**
     * 执行时间
     */
    @TableField(value = "execute_time")
    @Schema(description = "执行时间")
    private LocalDateTime executeTime;

    /**
     * 完成时间
     */
    @TableField(value = "finish_time")
    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    /**
     * 执行耗时（毫秒）
     */
    @TableField(value = "duration_ms")
    @Schema(description = "执行耗时（毫秒）")
    private Integer durationMs;

    /**
     * 执行状态（RUNNING/SUCCESS/FAILED）
     */
    @TableField(value = "execute_status")
    @Schema(description = "执行状态（RUNNING/SUCCESS/FAILED）")
    private String executeStatus;

    /**
     * 执行结果
     */
    @TableField(value = "execute_result")
    @Schema(description = "执行结果")
    private String executeResult;

    /**
     * 错误信息
     */
    @TableField(value = "error_message")
    @Schema(description = "错误信息")
    private String errorMessage;

    /**
     * Trace ID
     */
    @TableField(value = "trace_id")
    @Schema(description = "Trace ID")
    private String traceId;
}
