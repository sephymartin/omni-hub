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
package top.sephy.security;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.auth.AuthenticationInfo;
import top.sephy.infra.security.CustomSecurityUser;
import top.sephy.infra.system.consts.UserStatusConstants;
import top.sephy.infra.system.entity.SysUserDO;
import top.sephy.infra.system.service.SysUserService;

@AllArgsConstructor
@Slf4j
@Component
public class SpringSecurityService implements CustomUserDetailsService {

    private final SysUserService sysUserService;

    @Override
    public UserDetails loadUser(String username, String userType) throws UsernameNotFoundException {
        return loadSysUser(username);
    }

    private UserDetails loadSysUser(String username) throws UsernameNotFoundException {
        SysUserDO sysUser = sysUserService.findByUsername(username);
        if (sysUser == null) {
            log.info("用户名不存在: {}", username);
            throw new UsernameNotFoundException("username not found");
        }

        Map<String, Object> otherInfo = new HashMap<>();
        if (sysUser.getId() != null) {
            otherInfo.put(AuthenticationInfo.KEY_USER_ID, sysUser.getId());
        }

        if (sysUser.getId() != null) {
            otherInfo.put(AuthenticationInfo.KEY_NICKNAME, sysUser.getNickname());
        }

        return new CustomSecurityUser(sysUser.getUsername(), sysUser.getPwd(), true, true, true,
            !UserStatusConstants.STATUS_DISABLED.equals(sysUser.getUserStatus()), Collections.emptyList(), otherInfo);
    }
}
