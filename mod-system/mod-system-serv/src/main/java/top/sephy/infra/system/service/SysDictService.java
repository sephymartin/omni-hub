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

import java.util.Collection;
import java.util.List;

import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysDictDTO;
import top.sephy.infra.system.dto.cmd.CreateDictItemCmd;
import top.sephy.infra.system.dto.cmd.CreateDictTypeCmd;
import top.sephy.infra.system.dto.cmd.CreateSysDictCmd;
import top.sephy.infra.system.dto.cmd.EditDictItemCmd;
import top.sephy.infra.system.dto.cmd.EditDictTypeCmd;
import top.sephy.infra.system.dto.cmd.EditSysDictCmd;
import top.sephy.infra.system.dto.query.SysDictQuery;
import top.sephy.infra.system.dto.query.SysDictTypeQuery;
import top.sephy.infra.system.entity.SysDictItemDO;
import top.sephy.infra.system.entity.SysDictTypeDO;

public interface SysDictService {

    List<SysDictDTO> listAllSysDictDTO();

    PagingResult<SysDictDTO> querySysDictDTO(SysDictQuery query);

    void addDict(CreateSysDictCmd cmd);

    void updateDict(EditSysDictCmd cmd);

    void deleteDict(Collection<Long> dictIds);

    // ========== 字典分类相关 ==========

    List<SysDictTypeDO> listAllDictTypes();

    PagingResult<SysDictTypeDO> queryDictTypes(SysDictTypeQuery query);

    void createDictType(CreateDictTypeCmd cmd);

    void updateDictType(EditDictTypeCmd cmd);

    void deleteDictType(Long id);

    // ========== 字典明细相关 ==========

    List<SysDictItemDO> listDictItemsByTypeCode(String typeCode);

    void createDictItem(CreateDictItemCmd cmd);

    void updateDictItem(EditDictItemCmd cmd);

    void deleteDictItem(Long id);
}
