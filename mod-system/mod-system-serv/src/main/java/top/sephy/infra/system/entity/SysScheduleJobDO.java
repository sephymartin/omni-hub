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
import java.util.Map;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 定时任务主表
 */
@Schema(description = "系统-定时任务主表")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_schedule_job", autoResultMap = true)
public class SysScheduleJobDO extends AbstractAuditableEntity {

    /**
     * 删除标记（0-未删除，非0-已删除）
     */
    @TableLogic(value = "0", delval = "id")
    private Long deleted;

    /**
     * 任务名称
     */
    @TableField(value = "job_name")
    @Schema(description = "任务名称")
    private String jobName;

    /**
     * 任务描述
     */
    @TableField(value = "job_description")
    @Schema(description = "任务描述")
    private String jobDescription;

    /**
     * Bean名称
     */
    @TableField(value = "bean_name")
    @Schema(description = "Bean名称")
    private String beanName;

    /**
     * Cron表达式
     */
    @TableField(value = "cron_expression")
    @Schema(description = "Cron表达式")
    private String cronExpression;

    /**
     * 任务参数（JSON格式）
     */
    @TableField(value = "job_params", typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "任务参数（JSON格式）")
    private Map<String, Object> jobParams;

    /**
     * 任务状态（ENABLED/DISABLED）
     */
    @TableField(value = "job_status")
    @Schema(description = "任务状态（ENABLED/DISABLED）")
    private String jobStatus;

    /**
     * 最后执行时间
     */
    @TableField(value = "last_execute_time")
    @Schema(description = "最后执行时间")
    private LocalDateTime lastExecuteTime;

    /**
     * 下次执行时间
     */
    @TableField(value = "next_execute_time")
    @Schema(description = "下次执行时间")
    private LocalDateTime nextExecuteTime;
}
