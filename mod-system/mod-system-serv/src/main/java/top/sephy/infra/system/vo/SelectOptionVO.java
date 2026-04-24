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
package top.sephy.infra.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 对应前端的SelectOption
 * 
 * @param value
 * @param label
 * @param disabled
 */
public record SelectOptionVO<T>(@Schema(name = "对应 option 的 value") T value,
    @Schema(name = "对应 option 的 label") String label, @Schema(name = "是否失效") Boolean disabled) {

}
