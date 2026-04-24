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
package top.sephy.controller;

import static top.sephy.infra.consts.URLConstants.API_PREFIX;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.dto.LoginDTO;
import top.sephy.infra.system.service.RBACService;
import top.sephy.infra.system.vo.LoginResultVO;

@Slf4j
@Tag(name = "登录模块")
@RestController
@RequiredArgsConstructor
@RequestMapping(API_PREFIX)
public class AuthController {

    private final RBACService rbacService;

    @Operation(summary = "1. 登录", description = "由 spring security 实现, 目前基于 cookie session 模式")
    @PostMapping(value = "/auth/login")
    public LoginResultVO login(@RequestBody LoginDTO loginDTO) {
        return new LoginResultVO();
    }

    @Operation(summary = "10. 退出", description = "由 spring security 实现, 目前基于 cookie session 模式")
    @PostMapping("/auth/logout")
    public void logout() {}

    @Operation(hidden = true)
    @RequestMapping("/logoutSuccess")
    public void logoutSuccess(HttpServletRequest request) {

    }
}
