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
import java.util.Collections;

import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.AdminProfileDTO;
import top.sephy.infra.system.dto.SysUserDTO;
import top.sephy.infra.system.dto.cmd.CreateSysUserCmd;
import top.sephy.infra.system.dto.cmd.EditSysUserCmd;
import top.sephy.infra.system.dto.query.SysUserQuery;
import top.sephy.infra.system.entity.SysUserDO;

/**
 * @author sephy
 * @date 2022-02-19 13:00
 */
public interface SysUserService {

    SysUserDO findByUsername(String username);

    AdminProfileDTO getAdminProfile(Long userId);

    SysUserDTO findSysUser(Long userId);

    void changePassword(Long userId, String oldPassword, String newPassword);

    void doChangePassword(Long userId, String newPassword);

    PagingResult<SysUserDTO> querySysUser(SysUserQuery query);

    default void addSysUser(String username, String password) {
        CreateSysUserCmd cmd = new CreateSysUserCmd();
        cmd.setUsername(username);
        cmd.setPwd(password);
        addSysUser(cmd);
    }

    void addSysUser(CreateSysUserCmd cmd);

    void updateSysUser(EditSysUserCmd cmd);

    default void deleteSysUser(Long userId) {
        deleteSysUsers(Collections.singleton(userId));
    }

    void deleteSysUsers(Collection<Long> userIds);

    void updateUserStatus(Long userId, String userStatus);

    void updateUserPwd(Long userId, String newPassword);
}
