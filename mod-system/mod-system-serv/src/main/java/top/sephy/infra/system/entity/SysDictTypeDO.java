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

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 字典分类实体
 *
 * @author sephy
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_type")
public class SysDictTypeDO extends AbstractAuditableEntity {

    /**
     * 分类代码（唯一）
     */
    private String typeCode;

    /**
     * 分类名称
     */
    private String typeName;

    /**
     * 父分类代码（NULL 或空字符串表示顶级分类）
     */
    private String parentTypeCode;

    /**
     * 分类描述
     */
    private String typeDesc;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 是否启用（1-启用，0-禁用）
     */
    private Boolean enabled;

    /**
     * 是否系统内置（1-系统内置，0-人工添加）
     */
    private Boolean sysBuildIn;
}
