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

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.sephy.infra.utils.DateTimeUtils;

/**
 * 定时任务执行日志 DTO
 */
@Schema(description = "系统-定时任务执行日志 DTO")
@Data
public class SysScheduleJobLogDTO {
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long jobId;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "执行时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime executeTime;

    @Schema(description = "完成时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime finishTime;

    @Schema(description = "执行耗时（毫秒）")
    private Integer durationMs;

    @Schema(description = "执行状态（RUNNING/SUCCESS/FAILED）")
    private String executeStatus;

    @Schema(description = "执行结果")
    private String executeResult;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD_HH_MM_SS, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime createdTime;
}
