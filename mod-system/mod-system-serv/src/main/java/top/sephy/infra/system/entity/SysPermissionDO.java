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

import java.util.List;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;

import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 系统权限
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_permission", autoResultMap = true)
public class SysPermissionDO extends AbstractAuditableEntity {

    /**
     * 删除标记（0-未删除，非0-已删除）
     */
    @TableLogic(value = "0", delval = "id")
    private Long deleted;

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
     * API资源路径列表（JSON数组）
     */
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private List<String> resourceUrls;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 显示顺序
     */
    private Short sort;

    /**
     * 权限状态（0-禁用，1-启用）
     */
    private Boolean statusCode;

    /**
     * 系统内建
     */
    private Boolean sysBuildIn;
}
