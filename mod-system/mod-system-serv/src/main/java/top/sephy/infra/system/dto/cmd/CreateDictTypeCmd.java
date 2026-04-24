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
 * 创建字典分类 Command
 *
 * @author sephy
 */
@Data
@Schema(description = "创建字典分类")
public class CreateDictTypeCmd implements AbstractCommand {

    @Schema(description = "分类代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类代码不能为空")
    @Size(max = 50, message = "分类代码长度不能超过50个字符")
    private String typeCode;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100个字符")
    private String typeName;

    @Schema(description = "父分类代码（为空表示顶级分类）")
    @Size(max = 50, message = "父分类代码长度不能超过50个字符")
    private String parentTypeCode;

    @Schema(description = "分类描述")
    @Size(max = 255, message = "分类描述长度不能超过255个字符")
    private String typeDesc;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "是否启用")
    private Boolean enabled;
}
