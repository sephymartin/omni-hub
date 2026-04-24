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
package top.sephy.infra.system.dto.cmd;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import top.sephy.infra.system.schedule.ScheduleJobStatus;

/**
 * 创建定时任务命令
 */
@Schema(description = "创建定时任务命令")
@Data
public class CreateScheduleJobCmd {

    @Schema(description = "任务名称", required = true)
    @NotBlank(message = "任务名称不能为空")
    private String jobName;

    @Schema(description = "任务描述")
    private String jobDescription;

    @Schema(description = "Bean名称", required = true)
    @NotBlank(message = "Bean名称不能为空")
    private String beanName;

    @Schema(description = "Cron表达式", required = true)
    @NotBlank(message = "Cron表达式不能为空")
    private String cronExpression;

    @Schema(description = "任务参数（JSON格式）")
    private Map<String, Object> jobParams;

    @Schema(description = "任务状态（ENABLED/DISABLED），默认启用")
    private String jobStatus = ScheduleJobStatus.ENABLED; // 默认启用
}
