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

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.NonNull;
import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.dto.SysUserDTO;
import top.sephy.infra.system.dto.query.SysUserQuery;
import top.sephy.infra.system.entity.SysUserDO;

/**
 * @author sephy
 * @date 2022-02-19 12:51
 */
public interface SysUserDao extends CustomBaseMapper<SysUserDO> {

    /**
     * 判断用户名是否存在
     *
     * @param username
     * @return
     */
    default boolean isUsernameExists(@NonNull String username) {
        return this.selectCount(Wrappers.lambdaQuery(SysUserDO.class).eq(SysUserDO::getUsername, username)) > 0;
    }

    default SysUserDO findByUsername(String username) {
        return this.selectOne(Wrappers.lambdaQuery(SysUserDO.class).eq(SysUserDO::getUsername, username));
    }

    Page<SysUserDTO> querySysUserDTO(Page<SysUserDTO> page, @Param("query") SysUserQuery sysUserQuery);
}
