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
package top.sephy.infra.system.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.sephy.infra.utils.DateTimeUtils;

/**
 * 定时任务 DTO
 */
@Schema(description = "系统-定时任务 DTO")
@Data
public class SysScheduleJobDTO {
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "任务描述")
    private String jobDescription;

    @Schema(description = "Bean名称")
    private String beanName;

    @Schema(description = "Cron表达式")
    private String cronExpression;

    @Schema(description = "任务参数（JSON格式）")
    private Map<String, Object> jobParams;

    @Schema(description = "任务状态（ENABLED/DISABLED）")
    private String jobStatus;

    @Schema(description = "最后执行时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime lastExecuteTime;

    @Schema(description = "下次执行时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime nextExecuteTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime updatedTime;
}
