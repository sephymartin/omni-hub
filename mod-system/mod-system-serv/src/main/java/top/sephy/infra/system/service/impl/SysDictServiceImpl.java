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

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.exception.ServiceException;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dao.SysDictDao;
import top.sephy.infra.system.dao.SysDictItemDao;
import top.sephy.infra.system.dao.SysDictTypeDao;
import top.sephy.infra.system.dto.SysDictDTO;
import top.sephy.infra.system.dto.cmd.CreateDictItemCmd;
import top.sephy.infra.system.dto.cmd.CreateDictTypeCmd;
import top.sephy.infra.system.dto.cmd.CreateSysDictCmd;
import top.sephy.infra.system.dto.cmd.EditDictItemCmd;
import top.sephy.infra.system.dto.cmd.EditDictTypeCmd;
import top.sephy.infra.system.dto.cmd.EditSysDictCmd;
import top.sephy.infra.system.dto.query.SysDictQuery;
import top.sephy.infra.system.dto.query.SysDictTypeQuery;
import top.sephy.infra.system.entity.SysDictDO;
import top.sephy.infra.system.entity.SysDictItemDO;
import top.sephy.infra.system.entity.SysDictTypeDO;
import top.sephy.infra.system.service.SysDictService;

@RequiredArgsConstructor
@Service
public class SysDictServiceImpl implements SysDictService {

    private final SysDictDao sysDictDao;
    private final SysDictTypeDao sysDictTypeDao;
    private final SysDictItemDao sysDictItemDao;

    @Override
    public List<SysDictDTO> listAllSysDictDTO() {
        List<SysDictDO> sysDictDOS = sysDictDao.selectAll();
        return sysDictDOS.stream().sorted(Comparator.comparingInt(SysDictDO::getDictSort)).map(src -> {
            SysDictDTO tar = new SysDictDTO();
            tar.setId(src.getId());
            tar.setDictType(src.getDictType());
            tar.setDictCode(src.getDictCode());
            tar.setDictLabel(src.getDictLabel());
            tar.setDisabled(src.getDisabled());
            tar.setDictSort(src.getDictSort());
            tar.setDictDesc(src.getDictDesc());
            return tar;
        }).toList();
    }

    @Override
    public PagingResult<SysDictDTO> querySysDictDTO(SysDictQuery query) {
        Page<SysDictDTO> mpPage = query.toMpPage();
        Page<SysDictDTO> result = sysDictDao.queryDictList(mpPage, query);
        return PagingResult.from(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDict(CreateSysDictCmd cmd) {
        String dictType = cmd.getDictType() != null ? cmd.getDictType().toUpperCase() : null;
        String dictCode = cmd.getDictCode() != null ? cmd.getDictCode().toUpperCase() : null;
        if (isCodeExists(dictType, dictCode)) {
            throw new ServiceException("字典编码code已存在");
        }
        SysDictDO newObj = new SysDictDO();
        newObj.setDictType(dictType);
        newObj.setDictCode(dictCode);
        newObj.setDictLabel(cmd.getDictLabel());
        newObj.setDisabled(Boolean.FALSE);
        newObj.setDictSort(cmd.getDictSort());
        newObj.setDictDesc(cmd.getDictDesc());
        sysDictDao.insert(newObj);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDict(EditSysDictCmd cmd) {
        String dictType = cmd.getDictType() != null ? cmd.getDictType().toUpperCase() : null;
        String dictCode = cmd.getDictCode() != null ? cmd.getDictCode().toUpperCase() : null;
        SysDictDO sysDictDO = sysDictDao.selectByTypeAndCode(dictType, dictCode);
        if (sysDictDO != null && !sysDictDO.getId().equals(cmd.getId())) {
            throw new ServiceException("字典编码code已存在");
        }
        SysDictDO updateObj = new SysDictDO();
        updateObj.setId(cmd.getId());
        updateObj.setDictType(dictType);
        updateObj.setDictCode(dictCode);
        updateObj.setDictLabel(cmd.getDictLabel());
        updateObj.setDictSort(cmd.getDictSort());
        updateObj.setDictDesc(cmd.getDictDesc());
        sysDictDao.updateById(updateObj);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDict(Collection<Long> dictIds) {
        sysDictDao.deleteBatchIds(dictIds);
    }

    public boolean isCodeExists(String type, String code) {
        String upperType = type != null ? type.toUpperCase() : null;
        String upperCode = code != null ? code.toUpperCase() : null;
        return sysDictDao.countByTypeAndCode(upperType, upperCode) > 0;
    }

    // ========== 字典分类相关实现 ==========

    @Override
    public List<SysDictTypeDO> listAllDictTypes() {
        return sysDictTypeDao.selectList(null);
    }

    @Override
    public PagingResult<SysDictTypeDO> queryDictTypes(SysDictTypeQuery query) {
        Page<SysDictTypeDO> mpPage = query.toMpPage();
        Page<SysDictTypeDO> result = sysDictTypeDao.queryDictTypes(mpPage, query);
        return PagingResult.from(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createDictType(CreateDictTypeCmd cmd) {
        String typeCode = cmd.getTypeCode() != null ? cmd.getTypeCode().toUpperCase() : null;
        String parentTypeCode = cmd.getParentTypeCode() != null ? cmd.getParentTypeCode().toUpperCase() : null;
        SysDictTypeDO existing = sysDictTypeDao.getByTypeCode(typeCode);
        if (existing != null) {
            throw new ServiceException("分类代码已存在");
        }
        SysDictTypeDO entity = new SysDictTypeDO();
        entity.setTypeCode(typeCode);
        entity.setTypeName(cmd.getTypeName());
        entity.setParentTypeCode(parentTypeCode);
        entity.setTypeDesc(cmd.getTypeDesc());
        entity.setSortOrder(cmd.getSortOrder() != null ? cmd.getSortOrder() : 0);
        entity.setEnabled(cmd.getEnabled() != null ? cmd.getEnabled() : true);
        entity.setSysBuildIn(false);
        sysDictTypeDao.insert(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDictType(EditDictTypeCmd cmd) {
        SysDictTypeDO existing = sysDictTypeDao.selectById(cmd.getId());
        if (existing == null) {
            throw new ServiceException("字典分类不存在");
        }
        String typeCode = cmd.getTypeCode() != null ? cmd.getTypeCode().toUpperCase() : null;
        String parentTypeCode = cmd.getParentTypeCode() != null ? cmd.getParentTypeCode().toUpperCase() : null;
        if (typeCode != null && !typeCode.equals(existing.getTypeCode())) {
            SysDictTypeDO byCode = sysDictTypeDao.getByTypeCode(typeCode);
            if (byCode != null) {
                throw new ServiceException("分类代码已存在");
            }
        }
        SysDictTypeDO update = new SysDictTypeDO();
        update.setId(cmd.getId());
        if (typeCode != null) {
            update.setTypeCode(typeCode);
        }
        if (cmd.getTypeName() != null) {
            update.setTypeName(cmd.getTypeName());
        }
        update.setParentTypeCode(parentTypeCode);
        if (cmd.getTypeDesc() != null) {
            update.setTypeDesc(cmd.getTypeDesc());
        }
        if (cmd.getSortOrder() != null) {
            update.setSortOrder(cmd.getSortOrder());
        }
        if (cmd.getEnabled() != null) {
            update.setEnabled(cmd.getEnabled());
        }
        sysDictTypeDao.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDictType(Long id) {
        SysDictTypeDO existing = sysDictTypeDao.selectById(id);
        if (existing == null) {
            throw new ServiceException("字典分类不存在");
        }
        if (Boolean.TRUE.equals(existing.getSysBuildIn())) {
            throw new ServiceException("系统内置分类不允许删除");
        }
        List<SysDictItemDO> items = sysDictItemDao.listByTypeCode(existing.getTypeCode());
        if (!items.isEmpty()) {
            throw new ServiceException("该分类下存在字典明细，请先删除明细");
        }
        sysDictTypeDao.deleteById(id);
    }

    // ========== 字典明细相关实现 ==========

    @Override
    public List<SysDictItemDO> listDictItemsByTypeCode(String typeCode) {
        String upperTypeCode = typeCode != null ? typeCode.toUpperCase() : null;
        return sysDictItemDao.listByTypeCode(upperTypeCode);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createDictItem(CreateDictItemCmd cmd) {
        String typeCode = cmd.getTypeCode() != null ? cmd.getTypeCode().toUpperCase() : null;
        String itemCode = cmd.getItemCode() != null ? cmd.getItemCode().toUpperCase() : null;
        SysDictItemDO existing = sysDictItemDao.getByTypeCodeAndItemCode(typeCode, itemCode);
        if (existing != null) {
            throw new ServiceException("明细代码在该分类下已存在");
        }
        SysDictItemDO entity = new SysDictItemDO();
        entity.setTypeCode(typeCode);
        entity.setItemCode(itemCode);
        entity.setItemLabel(cmd.getItemLabel());
        entity.setParentItemCode(cmd.getParentItemCode());
        entity.setItemValue(cmd.getItemValue());
        entity.setItemDesc(cmd.getItemDesc());
        entity.setSortOrder(cmd.getSortOrder() != null ? cmd.getSortOrder() : 0);
        entity.setEnabled(cmd.getEnabled() != null ? cmd.getEnabled() : true);
        entity.setSysBuildIn(false);
        sysDictItemDao.insert(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDictItem(EditDictItemCmd cmd) {
        SysDictItemDO existing = sysDictItemDao.selectById(cmd.getId());
        if (existing == null) {
            throw new ServiceException("字典明细不存在");
        }
        String itemCode = cmd.getItemCode() != null ? cmd.getItemCode().toUpperCase() : null;
        String existingItemCode = existing.getItemCode() != null ? existing.getItemCode().toUpperCase() : null;
        if (itemCode != null && !itemCode.equals(existingItemCode)) {
            String typeCode = cmd.getTypeCode() != null ? cmd.getTypeCode().toUpperCase()
                : (existing.getTypeCode() != null ? existing.getTypeCode().toUpperCase() : null);
            SysDictItemDO byCode = sysDictItemDao.getByTypeCodeAndItemCode(typeCode, itemCode);
            if (byCode != null) {
                throw new ServiceException("明细代码在该分类下已存在");
            }
        }
        SysDictItemDO update = new SysDictItemDO();
        update.setId(cmd.getId());
        if (cmd.getTypeCode() != null) {
            update.setTypeCode(cmd.getTypeCode().toUpperCase());
        }
        if (itemCode != null) {
            update.setItemCode(itemCode);
        }
        if (cmd.getItemLabel() != null) {
            update.setItemLabel(cmd.getItemLabel());
        }
        update.setParentItemCode(cmd.getParentItemCode());
        if (cmd.getItemValue() != null) {
            update.setItemValue(cmd.getItemValue());
        }
        if (cmd.getItemDesc() != null) {
            update.setItemDesc(cmd.getItemDesc());
        }
        if (cmd.getSortOrder() != null) {
            update.setSortOrder(cmd.getSortOrder());
        }
        if (cmd.getEnabled() != null) {
            update.setEnabled(cmd.getEnabled());
        }
        sysDictItemDao.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDictItem(Long id) {
        SysDictItemDO existing = sysDictItemDao.selectById(id);
        if (existing == null) {
            throw new ServiceException("字典明细不存在");
        }
        if (Boolean.TRUE.equals(existing.getSysBuildIn())) {
            throw new ServiceException("系统内置明细不允许删除");
        }
        sysDictItemDao.deleteById(id);
    }
}
