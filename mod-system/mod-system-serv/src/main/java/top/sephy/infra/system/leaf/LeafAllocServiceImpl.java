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
package top.sephy.infra.system.leaf;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.system.dao.LeafAllocDao;
import top.sephy.infra.system.dto.IdInitDTO;
import top.sephy.infra.system.entity.LeafAllocDO;

@RequiredArgsConstructor
@Service
public class LeafAllocServiceImpl implements LeafAllocService {

    private final LeafAllocDao leafAllocDao;

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW,
        isolation = Isolation.READ_COMMITTED)
    @Override
    public LeafAllocDO updateMaxIdAndGetLeafAlloc(String tag) {
        leafAllocDao.updateMaxIdAndGetLeafAlloc(tag);
        return leafAllocDao.selectById(tag);
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW,
        isolation = Isolation.READ_COMMITTED)
    @Override
    public LeafAllocDO updateMaxIdByCustomStepAndGetLeafAlloc(String key, int customStep) {
        leafAllocDao.updateMaxIdByCustomStep(customStep, key);
        return leafAllocDao.selectById(key);
    }

    @Override
    public List<String> getAllTags() {
        return leafAllocDao.getAllTags();
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW,
        isolation = Isolation.READ_COMMITTED)
    @Override
    public int initId(IdInitDTO dto) {
        if (leafAllocDao.isExist(dto.getTag())) {
            return 0;
        }
        return leafAllocDao.initId(dto.getTag(), dto.getMaxId(), dto.getStep(), dto.getDescription());
    }
}
