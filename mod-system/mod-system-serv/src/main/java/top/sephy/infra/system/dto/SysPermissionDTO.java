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

import java.util.List;

import lombok.Data;

/**
 * 系统权限DTO
 */
@Data
public class SysPermissionDTO {

    /**
     * 权限ID
     */
    private Long id;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 权限代码
     */
    private String permissionCode;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限类型（menu/button/api）
     */
    private String permissionType;

    /**
     * 显示顺序
     */
    private Short sort;

    /**
     * 权限状态（0-禁用，1-启用）
     */
    private Boolean statusCode;

    /**
     * 子权限列表
     */
    private List<SysPermissionDTO> children;
}
