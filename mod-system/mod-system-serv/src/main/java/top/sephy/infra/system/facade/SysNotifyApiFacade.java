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
package top.sephy.infra.system.facade;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.system.api.SysNotifyApi;
import top.sephy.infra.system.dto.cmd.SendNotifyCmd;
import top.sephy.infra.system.service.SysNotifyService;

/**
 * 消息通知 Facade
 * 
 * <p>实现 NotifyApi 接口，作为 API 层的统一入口，委托给 NotifyService 处理业务逻辑
 * 
 * @author sephy
 * @date 2026-03-04
 */
@RequiredArgsConstructor
@Service
public class SysNotifyApiFacade implements SysNotifyApi {

    private final SysNotifyService sysNotifyService;

    @Override
    public Long sendNotify(SendNotifyCmd cmd) {
        return sysNotifyService.sendNotify(cmd);
    }

    @Override
    public Long sendNotifyAsync(SendNotifyCmd cmd) {
        return sysNotifyService.sendNotifyAsync(cmd);
    }

}
