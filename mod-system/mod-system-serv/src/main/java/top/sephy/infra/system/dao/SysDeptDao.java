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

import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.SysDeptDO;

public interface SysDeptDao extends CustomBaseMapper<SysDeptDO> {

    /**
     * 根据上级部门 id 递归查询
     * 
     * @param parentId
     * @return
     */
    List<SysDeptDO> selectRecursiveByParentId(Long parentId);
}
