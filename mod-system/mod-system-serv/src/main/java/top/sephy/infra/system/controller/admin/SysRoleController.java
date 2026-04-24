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

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysRoleDTO;
import top.sephy.infra.system.dto.SysRoleDetailDTO;
import top.sephy.infra.system.dto.cmd.ChangeSysRoleStatusCmd;
import top.sephy.infra.system.dto.cmd.CreateSysRoleCmd;
import top.sephy.infra.system.dto.cmd.UpdateSysRoleCmd;
import top.sephy.infra.system.dto.query.SysRoleQuery;
import top.sephy.infra.system.service.RBACService;

@RestController
@RequiredArgsConstructor
@RequestMapping(ADMIN_API_PREFIX + "/sys/role")
public class SysRoleController {

    private final RBACService rbacService;

    @PostMapping("/query")
    public PagingResult<SysRoleDTO> queryRoles(@RequestBody SysRoleQuery queryDTO) {
        return rbacService.queryRoles(queryDTO);
    }

    @GetMapping("/query")
    public PagingResult<SysRoleDTO> _queryRoles(SysRoleQuery queryDTO) {
        return rbacService.queryRoles(queryDTO);
    }

    @PostMapping("/updateRoleStatus")
    public void updateRoleStatus(@RequestBody ChangeSysRoleStatusCmd cmd) {
        rbacService.updateRoleStatus(cmd.getRoleId(), cmd.getRoleStatus());
    }

    @Operation(summary = "获取角色详情", description = "返回角色详情及其关联的权限ID列表")
    @GetMapping("/getPermission")
    public SysRoleDetailDTO getRoleDetail(@RequestParam Long roleId) {
        return rbacService.getRoleDetail(roleId);
    }

    @Operation(summary = "创建角色")
    @PostMapping("/add")
    public void createRole(@Valid @RequestBody CreateSysRoleCmd cmd) {
        rbacService.createRole(cmd);
    }

    @Operation(summary = "更新角色")
    @PostMapping("/update")
    public void updateRole(@Valid @RequestBody UpdateSysRoleCmd cmd) {
        rbacService.updateRole(cmd);
    }

}
