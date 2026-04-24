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

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新角色命令
 */
@Data
public class UpdateSysRoleCmd {

    /**
     * 角色ID
     */
    @NotNull(message = "角色ID不能为空")
    private Long id;

    /**
     * 角色代码
     */
    private String code;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色状态：ENABLED-启用, DISABLED-禁用
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 关联的权限ID列表
     */
    private List<Long> permissions;
}
