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

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.SysNotifyMessageDO;

@Mapper
public interface SysNotifyMessageDao extends CustomBaseMapper<SysNotifyMessageDO> {

    /**
     * 检查是否存在重复消息（去重检查）
     *
     * @param bizType 业务类型
     * @param bizNo 业务编号
     * @param excludeMessageId 排除的消息ID
     * @return 是否存在
     */
    default boolean existsByBizTypeAndBizNo(String bizType, String bizNo, Long excludeMessageId) {
        Long count = selectCount(Wrappers.lambdaQuery(SysNotifyMessageDO.class)
            .eq(SysNotifyMessageDO::getBizType, bizType).eq(SysNotifyMessageDO::getBizNo, bizNo)
            .ne(SysNotifyMessageDO::getId, excludeMessageId).in(SysNotifyMessageDO::getSendStatus, 1, 2)
            .gt(SysNotifyMessageDO::getDedupExpireTime, LocalDateTime.now()));
        return count != null && count > 0;
    }
}
