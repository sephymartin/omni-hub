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

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.SysNotifyTemplateDO;

@Mapper
public interface SysNotifyTemplateDao extends CustomBaseMapper<SysNotifyTemplateDO> {

    /**
     * 根据模板编码查询
     */
    default SysNotifyTemplateDO getByTemplateCode(String templateCode) {
        return selectOne(
            Wrappers.lambdaQuery(SysNotifyTemplateDO.class).eq(SysNotifyTemplateDO::getTemplateCode, templateCode));
    }

    /**
     * 根据模板编码加载（不存在则抛异常）
     */
    default SysNotifyTemplateDO loadByTemplateCode(String templateCode) {
        return loadById(getByTemplateCode(templateCode), "消息模板不存在: " + templateCode);
    }
}
