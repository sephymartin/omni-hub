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

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.consts.DictTypeConstants;
import top.sephy.infra.system.dto.SysDictDTO;
import top.sephy.infra.system.dto.query.SysDictQuery;
import top.sephy.infra.system.entity.SysDictDO;

public interface SysDictDao extends CustomBaseMapper<SysDictDO> {

    default List<SysDictDO> selectAllTypes() {
        return this.selectList(Wrappers.lambdaQuery(SysDictDO.class)
            .eq(SysDictDO::getDictType, DictTypeConstants.DICT_TYPE_ALL).orderByAsc(SysDictDO::getDictSort));
    }

    Page<SysDictDTO> queryDictList(Page<SysDictDTO> page, @Param("query") SysDictQuery query);

    int countByTypeAndCode(@Param("dictType") String dictType, @Param("dictCode") String dictCode);

    SysDictDO selectByTypeAndCode(@Param("dictType") String dictType, @Param("dictCode") String dictCode);
}
