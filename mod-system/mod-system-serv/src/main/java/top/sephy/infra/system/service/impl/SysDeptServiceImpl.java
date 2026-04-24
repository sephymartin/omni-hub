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
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.system.dao.SysDeptDao;
import top.sephy.infra.system.entity.SysDeptDO;
import top.sephy.infra.system.service.SysDeptService;
import top.sephy.infra.system.vo.SysDeptItemVO;
import top.sephy.infra.tree.TreeUtils;

@RequiredArgsConstructor
@Service
public class SysDeptServiceImpl implements SysDeptService {

    private final SysDeptDao sysDeptDao;

    @Override
    public List<SysDeptItemVO> getDeptTree() {
        List<SysDeptDO> doList = sysDeptDao.selectAll();
        return TreeUtils.buildTree(doList.stream().map(sysDeptDO -> {
            SysDeptItemVO sysDeptItemVO = new SysDeptItemVO();
            sysDeptItemVO.setId(sysDeptDO.getId());
            sysDeptItemVO.setParentId(sysDeptDO.getParentId());
            sysDeptItemVO.setDeptLabel(sysDeptDO.getDeptLabel());
            return sysDeptItemVO;
        }).collect(Collectors.toList()));
    }
}
