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
 * 字典明细实体
 *
 * @author sephy
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_item")
public class SysDictItemDO extends AbstractAuditableEntity {

    /**
     * 所属分类代码（关联 sys_dict_type.type_code）
     */
    private String typeCode;

    /**
     * 明细代码
     */
    private String itemCode;

    /**
     * 明细显示值
     */
    private String itemLabel;

    /**
     * 父明细代码（NULL 或空字符串表示顶级明细）
     */
    private String parentItemCode;

    /**
     * 明细值（可选，用于存储额外值）
     */
    private String itemValue;

    /**
     * 明细描述
     */
    private String itemDesc;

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
