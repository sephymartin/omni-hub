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
package top.sephy.infra.system.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ActiveProfiles;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import jakarta.annotation.Resource;
import top.sephy.infra.mybatis.plus.AbstractBaseMybatisConfig;
import top.sephy.infra.system.entity.SysDictDO;

@ExtendWith(org.springframework.test.context.junit.jupiter.SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
class SysDictDaoTest {

    @Resource
    private SysDictDao sysDictDao;

    @DisplayName("mybatis insertAllColumnList 测试")
    @Description("测试 mybatis insertAllColumnList 方法")
    // 严重程度 BLOCKER > CRITICAL > NORMAL > MINOR > TRIVIAL
    @Severity(SeverityLevel.BLOCKER)
    @Feature("mybatis plus 功能扩展")
    @Test
    public void test() {
        System.out.println(sysDictDao.selectAllTypes());

        String gender = "gender";
        sysDictDao.deleteAndSaveDeleteLogByQueryWrapper(Wrappers.lambdaQuery(SysDictDO.class)
            .eq(SysDictDO::getDictType, gender).likeRight(SysDictDO::getDictCode, "LGBTQ"));

        SysDictDO dict1 = new SysDictDO();
        dict1.setId(100L);
        dict1.setDictType(gender);
        dict1.setDictCode("LGBTQ");
        dict1.setDictLabel("LGBTQ");
        dict1.setDisabled(Boolean.FALSE);
        dict1.setDictSort(10);
        dict1.setDictDesc("");
        dict1.setCreatedBy(0L);
        dict1.setCreatedTime(LocalDateTime.now());
        dict1.setUpdatedBy(0L);
        dict1.setUpdatedTime(LocalDateTime.now());

        SysDictDO dict2 = new SysDictDO();
        dict2.setId(101L);
        dict2.setDictType(gender);
        dict2.setDictCode("LGBTQ2");
        dict2.setDictLabel("LGBTQ2");
        dict2.setDisabled(Boolean.FALSE);
        dict2.setDictSort(10);
        dict2.setDictDesc("");
        dict2.setCreatedBy(0L);
        dict2.setCreatedTime(LocalDateTime.now());
        dict2.setUpdatedBy(0L);
        dict2.setUpdatedTime(LocalDateTime.now());

        sysDictDao.insertAllColumnList(List.of(dict1, dict2));

    }

    @MapperScan(basePackages = {"io.sephy.infra.system.dao"})
    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
        MybatisPlusAutoConfiguration.class})
    public static class TestConfig extends AbstractBaseMybatisConfig {

    }
}