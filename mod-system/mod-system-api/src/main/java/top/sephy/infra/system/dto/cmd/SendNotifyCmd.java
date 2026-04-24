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

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendNotifyCmd {

    /**
     * 通道编码（必填）
     */
    private String channelCode;

    /**
     * 模板编码（必填）
     */
    private String templateCode;

    /**
     * 模板参数（必填）
     */
    private Map<String, String> params;

    /**
     * 业务类型（选填，用于去重）
     */
    private String bizType;

    /**
     * 业务编号（选填，用于去重）
     */
    private String bizNo;

    /**
     * 去重时间窗口（小时，默认24小时）
     */
    private Integer dedupWindowHours = 24;
}
