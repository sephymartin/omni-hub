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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import lombok.NonNull;
import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.SysUserDeptDO;

public interface SysUserDeptDao extends CustomBaseMapper<SysUserDeptDO> {

    default List<Long> selectDeptIdByUserId(@NonNull Long userId) {
        return this.selectList(Wrappers.lambdaQuery(SysUserDeptDO.class).eq(SysUserDeptDO::getUserId, userId)).stream()
            .map(SysUserDeptDO::getDeptId).toList();
    }

    default List<SysUserDeptDO> selectBatchByUserIds(@NonNull List<Long> userIds) {
        return this.selectList(Wrappers.lambdaQuery(SysUserDeptDO.class).in(SysUserDeptDO::getUserId, userIds));
    }
}
