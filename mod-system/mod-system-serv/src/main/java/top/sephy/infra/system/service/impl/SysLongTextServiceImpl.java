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

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import jakarta.annotation.Resource;
import lombok.NonNull;
import top.sephy.infra.system.dao.SysLongTextDao;
import top.sephy.infra.system.entity.SysLongTextDO;
import top.sephy.infra.system.service.SysLongTextService;

@Service
class SysLongTextServiceImpl implements SysLongTextService {

    @Resource
    private SysLongTextDao sysLongTextDao;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long saveTextContent(@NonNull String tag, @NonNull String content) {
        String md5Hash = DigestUtils.md5Hex(content);
        SysLongTextDO longText =
            sysLongTextDao.selectOne(Wrappers.lambdaQuery(SysLongTextDO.class).eq(SysLongTextDO::getMd5Hash, md5Hash));

        if (longText != null) {
            return longText.getId();
        }

        longText = new SysLongTextDO();
        longText.setTags(tag);
        longText.setMd5Hash(md5Hash);
        longText.setContent(content);
        sysLongTextDao.insert(longText);
        return longText.getId();
    }

    @Override
    public String getContent(Long id) {
        SysLongTextDO longText = sysLongTextDao.selectById(id);
        return longText != null ? longText.getContent() : null;
    }
}
