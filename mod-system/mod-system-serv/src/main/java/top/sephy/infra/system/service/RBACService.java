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
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.NonNull;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysRoleDTO;
import top.sephy.infra.system.dto.query.SysRoleQuery;
import top.sephy.infra.system.vo.VueRouterItemVO;

public interface RBACService {

    /**
     * 获取用户权限代码列表（返回给前端）
     * 
     * @param userId 用户ID
     * @return 权限代码集合
     */
    Set<String> getUserPermissionCodes(Long userId);

    PagingResult<SysRoleDTO> queryRoles(SysRoleQuery queryDTO);

    void updateRoleStatus(Long roleId, String roleStatus);

    /**
     * 获取角色详情（包含关联的权限ID列表）
     * 
     * @param roleId 角色ID
     * @return 角色详情
     */
    top.sephy.infra.system.dto.SysRoleDetailDTO getRoleDetail(Long roleId);

    /**
     * 创建角色
     * 
     * @param cmd 创建角色命令
     */
    void createRole(top.sephy.infra.system.dto.cmd.CreateSysRoleCmd cmd);

    /**
     * 更新角色
     * 
     * @param cmd 更新角色命令
     */
    void updateRole(top.sephy.infra.system.dto.cmd.UpdateSysRoleCmd cmd);

    /**
     * 根据资源URL解析需要的权限
     * 
     * @param resourceUrl 资源URL
     * @return 权限代码集合
     */
    Set<String> resolveResourcePermissions(String resourceUrl);

    /**
     * 查询所有需要权限控制的资源, 返回的Map的key为资源的url, value为该资源所需要的权限字符串
     * 
     * @return 资源权限映射
     */
    Map<String, Set<String>> findAllNeedPermissionResources();

    /**
     * 检查用户是否有权限
     * 
     * @param userId 用户ID
     * @param permissionCode 权限代码
     * @return 是否有权限
     */
    boolean hasPermission(@NonNull Long userId, @NonNull String permissionCode);

    /**
     * 检查用户是否有任一权限
     * 
     * @param userId 用户ID
     * @param permissionCodes 权限代码集合
     * @return 是否有权限
     */
    boolean hasPermission(@NonNull Long userId, @NonNull Collection<String> permissionCodes);

    /**
     * @deprecated 使用 getUserPermissionCodes 替代，前端路由已代码化，不再从后端获取
     */
    @Deprecated
    List<VueRouterItemVO> getRouterItems(Long userId);

    /**
     * @deprecated 使用 getUserPermissionCodes 替代，前端路由已代码化，不再从后端获取
     */
    @Deprecated
    List<VueRouterItemVO> getRouterItemsTree(Long userId);
}
