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

import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.LeafAllocDO;

public interface LeafAllocDao extends CustomBaseMapper<LeafAllocDO> {

    default boolean isExist(String bizTag) {
        return selectById(bizTag) != null;
    }

    int updateMaxIdAndGetLeafAlloc(@Param("tag") String tag);

    int updateMaxIdByCustomStep(@Param("step") int step, @Param("tag") String tag);

    List<String> getAllTags();

    int initId(@Param("tag") String tag, @Param("maxId") long maxId, @Param("step") int step,
        @Param("description") String description);
}
