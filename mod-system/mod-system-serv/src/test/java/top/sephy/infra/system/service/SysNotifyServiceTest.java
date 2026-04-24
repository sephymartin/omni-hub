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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import top.sephy.infra.system.dao.SysNotifyMessageDao;
import top.sephy.infra.system.dto.cmd.SendNotifyCmd;
import top.sephy.infra.system.entity.SysNotifyMessageDO;

/**
 * NotifyService 单元测试
 *
 * @author sephy
 * @date 2026-03-04
 */
@SpringBootTest
@DisplayName("NotifyService 单元测试")
class SysNotifyServiceTest {

    @Resource
    private SysNotifyService sysNotifyService;

    @Resource
    private SysNotifyMessageDao messageDao;

    @Test
    @DisplayName("测试同步发送成功场景")
    void testSendNotify_Success() {
        // Given
        SendNotifyCmd cmd = new SendNotifyCmd();
        cmd.setChannelCode("dingtalk_test");
        cmd.setTemplateCode("test_template");
        cmd.setParams(Map.of("message", "Hello World"));

        // When
        Long messageId = sysNotifyService.sendNotify(cmd);

        // Then
        assertNotNull(messageId, "消息ID不应为空");
        SysNotifyMessageDO message = messageDao.selectById(messageId);
        assertNotNull(message, "消息记录不应为空");
        assertEquals("dingtalk_test", message.getChannelCode(), "通道编码应匹配");
        assertEquals("test_template", message.getTemplateCode(), "模板编码应匹配");
        assertTrue(message.getMessageContent().contains("Hello World"), "消息内容应包含参数值");
    }

    @Test
    @DisplayName("测试异步发送成功场景")
    void testSendNotifyAsync_Success() throws InterruptedException {
        // Given
        SendNotifyCmd cmd = new SendNotifyCmd();
        cmd.setChannelCode("dingtalk_test");
        cmd.setTemplateCode("test_template");
        cmd.setParams(Map.of("message", "Async Test"));

        // When
        Long messageId = sysNotifyService.sendNotifyAsync(cmd);

        // Then
        assertNotNull(messageId, "消息ID不应为空");

        // 等待异步执行完成
        Thread.sleep(2000);

        SysNotifyMessageDO message = messageDao.selectById(messageId);
        assertNotNull(message, "消息记录不应为空");
        assertEquals("dingtalk_test", message.getChannelCode(), "通道编码应匹配");
        assertTrue(message.getMessageContent().contains("Async Test"), "消息内容应包含参数值");
    }

    @Test
    @DisplayName("测试去重逻辑")
    void testDeduplication() {
        // Given
        SendNotifyCmd cmd = new SendNotifyCmd();
        cmd.setChannelCode("dingtalk_test");
        cmd.setTemplateCode("test_template");
        cmd.setParams(Map.of("message", "Dedup Test"));
        cmd.setBizType("test");
        cmd.setBizNo("dedup001_" + System.currentTimeMillis());

        // When: 第一次发送
        Long messageId1 = sysNotifyService.sendNotify(cmd);

        // When: 第二次发送（应该被去重拦截）
        Long messageId2 = sysNotifyService.sendNotify(cmd);

        // Then
        assertNotNull(messageId1, "第一条消息ID不应为空");
        assertNotNull(messageId2, "第二条消息ID不应为空");
        assertNotEquals(messageId1, messageId2, "两条消息ID应不同");

        // 验证第二条消息因去重未实际发送
        SysNotifyMessageDO message1 = messageDao.selectById(messageId1);
        SysNotifyMessageDO message2 = messageDao.selectById(messageId2);

        assertNotNull(message1, "第一条消息记录不应为空");
        assertNotNull(message2, "第二条消息记录不应为空");

        // 第一条消息应该已发送（状态为 1-发送中 或 2-发送成功）
        assertTrue(message1.getSendStatus() >= 1, "第一条消息应已开始发送");

        // 第二条消息因去重未发送（状态为 0-待发送）
        assertEquals(0, message2.getSendStatus(), "第二条消息应因去重而未发送");
    }
}
