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
package top.sephy.infra.system.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import top.sephy.infra.system.api.SysNotifyApi;
import top.sephy.infra.system.dto.cmd.SendNotifyCmd;

/**
 * 消息通知测试接口
 * 
 * <p>仅用于手动测试，生产环境应禁用或删除此 Controller
 * 
 * @author sephy
 * @date 2026-03-04
 */
@Tag(name = "消息通知测试接口")
@RestController
@RequestMapping("/test/notify")
@RequiredArgsConstructor
public class NotifyTestController {

    private final SysNotifyApi sysNotifyApi;

    /**
     * 测试同步发送消息
     * 
     * <p>示例请求：
     * <pre>
     * POST /test/notify/send
     * {
     *   "channelCode": "dingtalk_test",
     *   "templateCode": "test_template",
     *   "params": {
     *     "message": "Hello World"
     *   }
     * }
     * </pre>
     * 
     * @param cmd 消息发送命令
     * @return 消息记录ID
     */
    @Operation(summary = "测试同步发送消息", description = "立即发送消息并等待结果返回")
    @PostMapping("/send")
    public Long sendTest(@RequestBody SendNotifyCmd cmd) {
        return sysNotifyApi.sendNotify(cmd);
    }

    /**
     * 测试异步发送消息
     * 
     * <p>示例请求：
     * <pre>
     * POST /test/notify/sendAsync
     * {
     *   "channelCode": "dingtalk_test",
     *   "templateCode": "test_template",
     *   "params": {
     *     "message": "Async Test"
     *   }
     * }
     * </pre>
     * 
     * @param cmd 消息发送命令
     * @return 消息记录ID
     */
    @Operation(summary = "测试异步发送消息", description = "将消息放入线程池异步发送，立即返回")
    @PostMapping("/sendAsync")
    public Long sendAsyncTest(@RequestBody SendNotifyCmd cmd) {
        return sysNotifyApi.sendNotifyAsync(cmd);
    }
}
