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
package top.sephy.infra.system.service;

import top.sephy.infra.system.dto.cmd.SendNotifyCmd;

/**
 * 消息通知服务接口
 * 
 * @author sephy
 * @date 2026-03-04
 */
public interface SysNotifyService {

    /**
     * 发送消息通知（同步）
     *
     * <p>适用场景：需要立即知道发送结果的场景
     *
     * @param cmd 消息发送命令
     * @return 消息记录ID
     */
    Long sendNotify(SendNotifyCmd cmd);

    /**
     * 发送消息通知（异步）
     *
     * <p>适用场景：不关心发送结果，希望快速返回的场景
     *
     * @param cmd 消息发送命令
     * @return 消息记录ID
     */
    Long sendNotifyAsync(SendNotifyCmd cmd);

}
