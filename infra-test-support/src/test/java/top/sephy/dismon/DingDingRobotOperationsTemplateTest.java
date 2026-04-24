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
package top.sephy.dismon;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.annotation.Resource;
import top.sephy.config.DingDingConfig;
import top.sephy.thirdapi.dingding.DingDingRobotOperationsTemplate;
import top.sephy.thirdapi.dingding.MessageFactory;

/**
 * @author sephy
 * @date 2021-07-25 21:19
 */
@ActiveProfiles("test")
@Import({DingDingConfig.class})
@ExtendWith(SpringExtension.class)
@ContextConfiguration(initializers = ConfigDataApplicationContextInitializer.class)
class DingDingRobotOperationsTemplateTest {

    @Resource
    private DingDingRobotOperationsTemplate dingDingRobotOperationsTemplate;

    // @Test
    public void sendTextMessage() {
        dingDingRobotOperationsTemplate.sendMessage(MessageFactory.createLinkMessage("测试", "测试", null,
            "https://www.baidu.com", "ad663359acb683536e269f8a82e8dd2a65089e32718a942f4b8db453383f70de",
            "SEC1dbc04aaebe14d781f4be592c296b887bd69ea73a6f79a08d941d5228eb6582a"));
    }

    // @Test
    public void sendLinkMessage() {
        dingDingRobotOperationsTemplate.sendMessage(MessageFactory.createLinkMessage("icloud+AppleMusic长期车 空出1坑 月付15",
            "icloud+AppleMusic长期车 空出1坑 月付15", null, "https://bbs.nga.cn/read.php?tid=32013387&_fp=2",
            "ad663359acb683536e269f8a82e8dd2a65089e32718a942f4b8db453383f70de",
            "SEC1dbc04aaebe14d781f4be592c296b887bd69ea73a6f79a08d941d5228eb6582a"));
    }

    // @Test
    public void sendMarkdownMessage() {
        // MarkdownMessage message = new MarkdownMessage("测试二维码",
        // "### 测试用二维码
        // \n![downloadQrCode](data:image/png;base64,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)",
        // null);
        // dingDingRobotOperationsTemplate.sendMessage(message);
    }

    // @Test
    public void sendMessage() {
        // SingleActionCardMessage message = new SingleActionCardMessage("测试二维码",
        // "[二维码](data:image/png;base64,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)",
        // "测试二维码", "https://www.baidu.com", "1");
        // dingDingRobotOperationsTemplate.sendMessage(message);
    }
}