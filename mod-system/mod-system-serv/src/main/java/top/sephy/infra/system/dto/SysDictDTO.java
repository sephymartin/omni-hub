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

import lombok.Data;

@Data
public class SysDictDTO {

    protected Long id;

    private String dictType;

    /**
     * 字典键
     */
    private String dictCode;

    /**
     *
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
