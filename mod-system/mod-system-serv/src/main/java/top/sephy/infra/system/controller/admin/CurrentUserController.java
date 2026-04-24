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
package top.sephy.infra.system.controller.admin;

import static top.sephy.infra.consts.URLConstants.ADMIN_API_PREFIX;

import java.util.List;
import java.util.Set;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.auth.Authentication;
import top.sephy.infra.auth.AuthenticationInfo;
import top.sephy.infra.system.dto.AdminProfileDTO;
import top.sephy.infra.system.dto.ChangePasswordDTO;
import top.sephy.infra.system.service.RBACService;
import top.sephy.infra.system.service.SysUserService;
import top.sephy.infra.system.vo.VueRouterItemVO;

/**
 * @author sephy
 * @date 2020-07-04 20:37
 */
@Slf4j
@Tag(name = "10. 当前用户模块")
@RestController
@RequiredArgsConstructor
@RequestMapping(ADMIN_API_PREFIX + "/user")
public class CurrentUserController {

    private final SysUserService sysUserService;

    private final RBACService rbacService;

    @GetMapping("/info")
    public Object getUserInfo(AuthenticationInfo authenticationInfo) {
        LoginUserInfo loginUserInfo = new LoginUserInfo();
        loginUserInfo.setUserId(authenticationInfo.getUserId());
        loginUserInfo.setUsername(authenticationInfo.getNickname());
        loginUserInfo.setRealName(authenticationInfo.getNickname());
        loginUserInfo.setAvatar("");

        // 添加权限代码列表
        Set<String> permissions = rbacService.getUserPermissionCodes(authenticationInfo.getUserId());
        loginUserInfo.setPermissions(List.copyOf(permissions));

        return loginUserInfo;
    }

    @Data
    public static class LoginUserInfo {

        private Long userId;
        private String username;
        private String realName;
        private String email;
        private String phone;
        private String avatar;
        private String role;
        private List<String> permissions;
    }

    @Operation(summary = "1. 获取当前登录用户信息")
    @GetMapping("/getProfile")
    public AdminProfileDTO getProfile(@Parameter(hidden = true) @Authentication AuthenticationInfo authentication) {
        AdminProfileDTO adminProfile = sysUserService.getAdminProfile(authentication.getUserId());
        adminProfile.setMenus(rbacService.getRouterItems(authentication.getUserId()));
        Set<String> permissions = rbacService.getUserPermissionCodes(authentication.getUserId());
        adminProfile.setPermissions(List.copyOf(permissions));
        return adminProfile;
    }

    @Operation(summary = "10. 修改密码", description = "修改密码后会话会失效, 需要重新登录")
    @PostMapping("/changePassword")
    public void changePassword(HttpSession session,
        @Parameter(hidden = true) @Authentication AuthenticationInfo authentication,
        @RequestBody ChangePasswordDTO changePasswordDTO) {
        sysUserService.changePassword(authentication.getUserId(), changePasswordDTO.getOldPassword(),
            changePasswordDTO.getNewPassword());
        session.invalidate();
    }

    @Operation(summary = "15. 获取用户权限列表", description = "返回用户的权限代码列表，用于前端路由和按钮权限控制")
    @GetMapping("/permissions")
    public Set<String> getUserPermissions(@Authentication AuthenticationInfo authentication) {
        return rbacService.getUserPermissionCodes(authentication.getUserId());
    }

    @Deprecated
    @Operation(summary = "20. 获取路由信息", description = "已过期，前端路由已代码化，请使用 /permissions 接口获取权限")
    @GetMapping("/getRouter")
    public List<VueRouterItemVO> getRouterItems(@Authentication AuthenticationInfo authentication) {
        return rbacService.getRouterItemsTree(authentication.getUserId());
    }
}
