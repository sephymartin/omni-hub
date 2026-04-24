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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import top.sephy.infra.system.dao.SysPermissionDao;
import top.sephy.infra.system.dto.SysPermissionDTO;
import top.sephy.infra.system.entity.SysPermissionDO;

/**
 * 系统权限管理
 */
@Tag(name = "系统权限管理")
@RestController
@RequiredArgsConstructor
@RequestMapping(ADMIN_API_PREFIX + "/sys/permission")
public class SysPermissionController {

    private final SysPermissionDao sysPermissionDao;

    @Operation(summary = "获取权限列表（树形结构）", description = "返回所有权限的树形结构，用于角色授权")
    @GetMapping("/list")
    public List<SysPermissionDTO> getPermissionList() {
        // 查询所有启用的权限
        List<SysPermissionDO> allPermissions = sysPermissionDao.selectList(Wrappers.lambdaQuery(SysPermissionDO.class)
            .eq(SysPermissionDO::getStatusCode, true).orderByAsc(SysPermissionDO::getSort));

        // 转换为DTO
        List<SysPermissionDTO> dtoList = allPermissions.stream().map(this::convertToDTO).collect(Collectors.toList());

        // 构建树形结构
        return buildTree(dtoList);
    }

    /**
     * 转换DO为DTO
     */
    private SysPermissionDTO convertToDTO(SysPermissionDO permissionDO) {
        SysPermissionDTO dto = new SysPermissionDTO();
        dto.setId(permissionDO.getId());
        dto.setParentId(permissionDO.getParentId());
        dto.setPermissionCode(permissionDO.getPermissionCode());
        dto.setPermissionName(permissionDO.getPermissionName());
        dto.setPermissionType(permissionDO.getPermissionType());
        dto.setSort(permissionDO.getSort());
        dto.setStatusCode(permissionDO.getStatusCode());
        return dto;
    }

    /**
     * 构建树形结构
     */
    private List<SysPermissionDTO> buildTree(List<SysPermissionDTO> allPermissions) {
        // 创建ID映射
        Map<Long, SysPermissionDTO> idMap = new HashMap<>();
        for (SysPermissionDTO permission : allPermissions) {
            idMap.put(permission.getId(), permission);
            permission.setChildren(new ArrayList<>());
        }

        // 构建父子关系
        List<SysPermissionDTO> rootNodes = new ArrayList<>();
        for (SysPermissionDTO permission : allPermissions) {
            Long parentId = permission.getParentId();
            if (parentId == null || parentId == 0) {
                // 顶级节点
                rootNodes.add(permission);
            } else {
                // 添加到父节点的children中
                SysPermissionDTO parent = idMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(permission);
                }
            }
        }

        // 清理空的children列表
        cleanEmptyChildren(rootNodes);

        return rootNodes;
    }

    /**
     * 清理空的children列表
     */
    private void cleanEmptyChildren(List<SysPermissionDTO> nodes) {
        for (SysPermissionDTO node : nodes) {
            if (node.getChildren() != null) {
                if (node.getChildren().isEmpty()) {
                    node.setChildren(null);
                } else {
                    cleanEmptyChildren(node.getChildren());
                }
            }
        }
    }
}
