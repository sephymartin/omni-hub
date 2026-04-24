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
 * 数据字典
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDictDO extends AbstractAuditableEntity {

    /**
     * 字典类型
     */
    private String dictType;

    /**
     * 上级字典码值
     */
    private String parentDictCode;

    /**
     * 字典码值
     */
    private String dictCode;

    /**
     * 字典显示值
     */
    private String dictLabel;

    /**
     * 是否失效
     */
    private Boolean disabled;

    /**
     * 排序
     */
    private Integer dictSort;

    /**
     * 描述说明
     */
    private String dictDesc;
}
