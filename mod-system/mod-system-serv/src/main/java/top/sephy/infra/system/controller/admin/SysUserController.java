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

import java.time.LocalDate;
import java.util.Set;

import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import top.sephy.infra.auth.AuthenticationInfo;
import top.sephy.infra.exception.ServiceException;
import top.sephy.infra.option.DictEntryTranslator;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysUserDTO;
import top.sephy.infra.system.dto.cmd.ChangeSysUserStatusCmd;
import top.sephy.infra.system.dto.cmd.CreateSysUserCmd;
import top.sephy.infra.system.dto.cmd.EditSysUserCmd;
import top.sephy.infra.system.dto.query.SysUserQuery;
import top.sephy.infra.system.service.SysUserService;
import top.sephy.infra.utils.DesensitizationUtils;

@AllArgsConstructor
@Validated
@Tag(name = "30. 系统用户模块")
@RestController
@RequestMapping(ADMIN_API_PREFIX + "/sys/user")
public class SysUserController {

    private final SysUserService sysUserService;

    private final DictEntryTranslator dictEntryTranslator;

    @Operation(summary = "1. 分页查询系统用户 POST, 返回的手机号会脱敏")
    @GetMapping(value = "/query")
    public PagingResult<SysUserDTO> query(SysUserQuery query) {
        return _query(query);
    }

    @Operation(summary = "1. 分页查询系统用户 GET, 返回的手机号会脱敏")
    @PostMapping(value = "/query")
    public PagingResult<SysUserDTO> _query(@RequestBody SysUserQuery query) {
        LocalDate[] createdTime = query.getCreatedTime();
        if (createdTime != null) {
            if (createdTime.length > 0) {
                query.setCreatedTimeStart(createdTime[0].atStartOfDay());
            }
            if (createdTime.length > 1) {
                query.setCreatedTimeEnd(createdTime[1].atStartOfDay());
            }
        }
        PagingResult<SysUserDTO> sysUserDTOS = sysUserService.querySysUser(query);
        for (SysUserDTO sysUserDTO : sysUserDTOS) {
            dictEntryTranslator.translate(sysUserDTO);
            sysUserDTO.setMobile(DesensitizationUtils.mobilePhone(sysUserDTO.getMobile()));
        }
        return sysUserDTOS;
    }

    @Operation(summary = "20. 获取系统用户详情, 手机号不脱敏")
    @GetMapping("/get")
    public SysUserDTO get(Long userId) {
        return sysUserService.findSysUser(userId);
    }

    @Operation(summary = "30. 添加系统用户")
    @PostMapping("/add")
    public void add(@RequestBody CreateSysUserCmd cmd) {
        sysUserService.addSysUser(cmd);
    }

    @Operation(summary = "40. 修改系统用户")
    @PostMapping("/update")
    public void update(@RequestBody EditSysUserCmd cmd) {
        sysUserService.updateSysUser(cmd);
    }

    @Operation(summary = "删除系统用户")
    @PostMapping("/delete")
    public void delete(@RequestBody @Parameter(description = "要批量删除的用户id") Set<Long> userIds,
        @Parameter(hidden = true) AuthenticationInfo authenticationInfo) {
        if (!CollectionUtils.isEmpty(userIds)) {
            if (userIds.contains(authenticationInfo.getUserId())) {
                throw new ServiceException("不能删除自己");
            }
            sysUserService.deleteSysUsers(userIds);
        }
    }

    @Operation(summary = "60. 修改用户状态")
    @PostMapping("/updateUserStatus")
    public void updateUserStatus(@RequestBody ChangeSysUserStatusCmd cmd) {
        sysUserService.updateUserStatus(cmd.getUserId(), cmd.getUserStatus());
    }
}
