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

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfigurationMigrator;

import jakarta.annotation.Resource;
import top.sephy.config.MybatisConfig;
import top.sephy.infra.system.dao.SmsChannelDao;
import top.sephy.infra.system.dao.SmsMessageDao;
import top.sephy.infra.system.dao.SmsTemplateDao;
import top.sephy.infra.system.dao.SmsTplChannelDao;
import top.sephy.infra.system.dto.SmsContextDTO;
import top.sephy.infra.system.service.impl.SmsServiceImpl;

@TestPropertySource(properties = {"spring.main.allow-bean-definition-overriding=true"})
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = { //
    //
    SmsChannelDao.class, //
    SmsMessageDao.class, //
    SmsTemplateDao.class, //
    SmsTplChannelDao.class, //
    MybatisConfig.class,})
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, MybatisPlusAutoConfigurationMigrator.class,
    TransactionAutoConfiguration.class, DataSourceTransactionManagerAutoConfiguration.class, SmsServiceImpl.class,})
class SmsServiceTest {

    @Resource
    private SmsService smsService;

    // @Test
    void sendSms() {
        SmsContextDTO contextDTO = new SmsContextDTO();
        contextDTO.setMobile("13685857377");
        contextDTO.setTplCode("VERIFY_CODE");
        contextDTO.setParams(null);

        smsService.sendSms(contextDTO);
    }
}