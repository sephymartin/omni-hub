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

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import top.sephy.infra.command.AbstractCommand;

/**
 * 创建字典明细 Command
 *
 * @author sephy
 */
@Data
@Schema(description = "创建字典明细")
public class CreateDictItemCmd implements AbstractCommand {

    @Schema(description = "所属分类代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类代码不能为空")
    @Size(max = 50, message = "分类代码长度不能超过50个字符")
    private String typeCode;

    @Schema(description = "明细代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "明细代码不能为空")
    @Size(max = 50, message = "明细代码长度不能超过50个字符")
    private String itemCode;

    @Schema(description = "明细显示值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "明细显示值不能为空")
    @Size(max = 100, message = "明细显示值长度不能超过100个字符")
    private String itemLabel;

    @Schema(description = "父明细代码（为空表示顶级明细）")
    @Size(max = 50, message = "父明细代码长度不能超过50个字符")
    private String parentItemCode;

    @Schema(description = "明细值（可选，用于存储额外值）")
    @Size(max = 255, message = "明细值长度不能超过255个字符")
    private String itemValue;

    @Schema(description = "明细描述")
    @Size(max = 255, message = "明细描述长度不能超过255个字符")
    private String itemDesc;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "是否启用")
    private Boolean enabled;
}
