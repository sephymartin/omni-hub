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
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新定时任务命令
 */
@Schema(description = "更新定时任务命令")
@Data
public class UpdateScheduleJobCmd {

    @Schema(description = "任务ID", required = true)
    @NotNull(message = "任务ID不能为空")
    private Long id;

    @Schema(description = "任务描述")
    private String jobDescription;

    @Schema(description = "Cron表达式")
    private String cronExpression;

    @Schema(description = "任务参数（JSON格式）")
    private Map<String, Object> jobParams;
}
