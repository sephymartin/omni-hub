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
package top.sephy.infra.system.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import jakarta.annotation.Resource;
import lombok.NonNull;
import top.sephy.infra.system.dao.SysConfigDao;
import top.sephy.infra.system.entity.SysConfigDO;
import top.sephy.infra.system.service.SysConfigService;
import top.sephy.infra.utils.JacksonUtils;

/**
 * @author sephy
 * @date 2021-08-03 23:04
 */
@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Resource
    private SysConfigDao sysConfigDao;

    @Override
    public String getConfigString(@NonNull String key) {
        final SysConfigDO configDO =
            sysConfigDao.selectOne(Wrappers.lambdaQuery(SysConfigDO.class).eq(SysConfigDO::getItemKey, key));
        return configDO == null ? null : configDO.getItemVal();
    }

    @Override
    public int getIntVal(String key, int defaultValue) {
        String configString = getConfigString(key);
        if (StringUtils.hasText(configString)) {
            return Integer.parseInt(configString);
        }
        return defaultValue;
    }

    @Override
    public long getLongVal(String key, long defaultValue) {
        String configString = getConfigString(key);
        if (StringUtils.hasText(configString)) {
            return Long.parseLong(configString);
        }
        return defaultValue;
    }

    @Override
    public <E> E getConfigObject(String key, Class<E> klass, E defaultValue) {
        String configString = getConfigString(key);
        if (StringUtils.hasText(configString)) {
            return JacksonUtils.jsonToObject(key, klass);
        }
        return defaultValue;
    }

    @Override
    public <E> List<E> getConfigObjects(String key, Class<E> klass) {
        String configString = getConfigString(key);
        if (StringUtils.hasText(configString)) {
            return JacksonUtils.jsonToList(configString, klass);
        }
        return null;
    }
}
