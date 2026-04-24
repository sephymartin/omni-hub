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
package top.sephy.infra.system.service.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.exception.ServiceException;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.consts.CacheConstants;
import top.sephy.infra.system.consts.RBACConstants;
import top.sephy.infra.system.dao.SysMenuDao;
import top.sephy.infra.system.dao.SysRoleDao;
import top.sephy.infra.system.dao.SysRoleMenuDao;
import top.sephy.infra.system.dao.SysUserRoleDao;
import top.sephy.infra.system.dto.SysRoleDTO;
import top.sephy.infra.system.dto.query.SysRoleQuery;
import top.sephy.infra.system.entity.SysMenuDO;
import top.sephy.infra.system.entity.SysPermissionDO;
import top.sephy.infra.system.entity.SysRoleDO;
import top.sephy.infra.system.service.RBACService;
import top.sephy.infra.system.vo.VueRouterItemVO;
import top.sephy.infra.tree.TreeUtils;

@RequiredArgsConstructor
@Slf4j
@Service
public class RBACServiceImpl implements RBACService {

    private final SysRoleDao sysRoleDao;

    private final SysUserRoleDao sysUserRoleDao;

    private final top.sephy.infra.system.dao.SysPermissionDao sysPermissionDao;

    private final top.sephy.infra.system.dao.SysRolePermissionDao sysRolePermissionDao;

    @Deprecated
    private final SysMenuDao sysMenuDao;

    @Deprecated
    private final SysRoleMenuDao sysRoleMenuDao;

    @Override
    public Set<String> getUserPermissionCodes(Long userId) {
        List<Long> roleIds = sysUserRoleDao.selectRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return Collections.emptySet();
        }

        // 检查是否为超级管理员
        List<SysRoleDO> roles = sysRoleDao.selectBatchIds(roleIds);
        for (SysRoleDO role : roles) {
            if (RBACConstants.ROLE_SUPER_ADMIN.equalsIgnoreCase(role.getRoleCode())) {
                log.info("用户 {} 为超级管理员, 返回全部权限代码", userId);
                // 超级管理员返回所有启用的权限代码
                return sysPermissionDao
                    .selectList(Wrappers.lambdaQuery(SysPermissionDO.class).eq(SysPermissionDO::getStatusCode, true))
                    .stream().map(SysPermissionDO::getPermissionCode).filter(StringUtils::hasText)
                    .collect(Collectors.toSet());
            }
        }

        // 普通用户：根据角色获取权限
        List<Long> permissionIds = sysRolePermissionDao.selectPermissionIdsByRoleIds(roleIds);
        if (permissionIds.isEmpty()) {
            return Collections.emptySet();
        }

        return sysPermissionDao.selectBatchIds(permissionIds).stream()
            .filter(p -> p.getStatusCode() != null && p.getStatusCode())
            .map(top.sephy.infra.system.entity.SysPermissionDO::getPermissionCode).filter(StringUtils::hasText)
            .collect(Collectors.toSet());
    }

    @Deprecated
    @Override
    public List<VueRouterItemVO> getRouterItems(Long userId) {

        List<Long> roleIds = sysUserRoleDao.selectRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }

        boolean isSuperAdmin = false;

        List<SysRoleDO> roles = sysRoleDao.selectBatchIds(roleIds);
        for (SysRoleDO role : roles) {
            if (RBACConstants.ROLE_SUPER_ADMIN.equalsIgnoreCase(role.getRoleCode())) {
                isSuperAdmin = true;
                log.info("用户 {} 为超级管理员, 准备返回全部菜单权限", userId);
                break;
            }
        }

        List<Long> menuIds = sysRoleMenuDao.selectMenuIdsByRoleIds(roleIds);
        List<SysMenuDO> userMenus = isSuperAdmin ? sysMenuDao.selectAll() : sysMenuDao.selectBatchIds(menuIds);

        return userMenus.stream()
            .filter(sysMenuDO -> RBACConstants.MENU_TYPE_MENU.equalsIgnoreCase(sysMenuDO.getMenuType()))
            .map(sysMenuDO -> {
                VueRouterItemVO vueRouterItemVO = new VueRouterItemVO();
                vueRouterItemVO.setId(sysMenuDO.getId());
                vueRouterItemVO.setParentId(sysMenuDO.getParentId());
                vueRouterItemVO.setPath(sysMenuDO.getRouterPath());
                vueRouterItemVO.setComponent(sysMenuDO.getComponent());
                vueRouterItemVO.setRedirect(sysMenuDO.getRouterRedirect());
                vueRouterItemVO.setName(sysMenuDO.getMenuCode());
                vueRouterItemVO.setComponentName(sysMenuDO.getMenuCode());

                Map<String, Object> meta = sysMenuDO.getMeta();
                if (meta == null) {
                    meta = new HashMap<>();
                }
                meta.computeIfAbsent("title", k -> sysMenuDO.getMenuLabel());
                vueRouterItemVO.setMeta(meta);
                return vueRouterItemVO;
            }).toList();
    }

    @Deprecated
    @Override
    public List<VueRouterItemVO> getRouterItemsTree(Long userId) {
        List<VueRouterItemVO> routers = getRouterItems(userId);
        routers = TreeUtils.buildTree(routers);
        return routers;
    }

    static void appendRouterPath(VueRouterItemVO parent) {
        if (!CollectionUtils.isEmpty(parent.getChildren())) {
            for (VueRouterItemVO child : parent.getChildren()) {
                child.setPath(parent.getPath() + "/" + child.getPath());
                appendRouterPath(child);
            }
        }
    }

    @Override
    public PagingResult<SysRoleDTO> queryRoles(SysRoleQuery queryDTO) {
        Page<SysRoleDTO> mpPage = queryDTO.toMpPage();
        Page<SysRoleDTO> result = sysRoleDao.queryRoles(mpPage, queryDTO);
        return PagingResult.from(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRoleStatus(Long roleId, String roleStatus) {
        SysRoleDO sysRoleDO = sysRoleDao.loadById(roleId, "角色不存在: " + roleId);
        if (sysRoleDO.getSysBuildIn()) {
            throw new ServiceException("系统内置角色不能修改状态: " + roleId);
        }
        sysRoleDao.updateRoleStatus(roleId, roleStatus);
    }

    @Override
    public top.sephy.infra.system.dto.SysRoleDetailDTO getRoleDetail(Long roleId) {
        // 查询角色基本信息
        SysRoleDO roleDO = sysRoleDao.selectById(roleId);
        if (roleDO == null) {
            throw new IllegalArgumentException("角色不存在: " + roleId);
        }

        // 转换为DTO
        top.sephy.infra.system.dto.SysRoleDetailDTO detailDTO = new top.sephy.infra.system.dto.SysRoleDetailDTO();
        detailDTO.setId(roleDO.getId());
        detailDTO.setRoleCode(roleDO.getRoleCode());
        detailDTO.setRoleLabel(roleDO.getRoleLabel());
        detailDTO.setRoleStatus(roleDO.getRoleStatus());

        // 查询关联的权限ID列表
        List<Long> permissionIds = sysRolePermissionDao.selectPermissionIdsByRoleIds(Collections.singletonList(roleId));
        detailDTO.setPermissionIds(permissionIds);

        return detailDTO;
    }

    @Override
    public Set<String> resolveResourcePermissions(String resourceUrl) {
        Set<String> permissions = findAllNeedPermissionResources().get(resourceUrl);
        return permissions != null ? permissions : Collections.emptySet();
    }

    @Cacheable(value = CacheConstants.CACHE_SYS_RESOURCES)
    @Override
    public Map<String, Set<String>> findAllNeedPermissionResources() {
        List<top.sephy.infra.system.entity.SysPermissionDO> list =
            sysPermissionDao.selectList(Wrappers.lambdaQuery(top.sephy.infra.system.entity.SysPermissionDO.class)
                .eq(top.sephy.infra.system.entity.SysPermissionDO::getStatusCode, true)
                .isNotNull(top.sephy.infra.system.entity.SysPermissionDO::getResourceUrls));

        Map<String, Set<String>> result = new HashMap<>();
        for (top.sephy.infra.system.entity.SysPermissionDO permission : list) {
            if (permission.getResourceUrls() != null && !permission.getResourceUrls().isEmpty()) {
                for (String url : permission.getResourceUrls()) {
                    if (StringUtils.hasText(url)) {
                        result.computeIfAbsent(url, k -> new java.util.HashSet<>()).add(permission.getPermissionCode());
                    }
                }
            }
        }
        return result;
    }

    @Deprecated
    public Set<String> getUserPermissions(Long userId) {
        List<Long> roleIds = sysUserRoleDao.selectRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return Collections.emptySet();
        }

        boolean isSuperAdmin = false;
        List<SysRoleDO> roles = sysRoleDao.selectBatchIds(roleIds);
        for (SysRoleDO role : roles) {
            if (RBACConstants.ROLE_SUPER_ADMIN.equalsIgnoreCase(role.getRoleCode())) {
                isSuperAdmin = true;
                log.info("用户 {} 为超级管理员, 准备返回全部菜单权限", userId);
                break;
            }
        }

        if (isSuperAdmin) {
            return sysMenuDao.selectList(Wrappers.lambdaQuery(SysMenuDO.class).isNotNull(SysMenuDO::getPermission))
                .stream().map(SysMenuDO::getPermission).collect(Collectors.toSet());
        } else {
            List<Long> menuIds = sysRoleMenuDao.selectMenuIdsByRoleIds(roleIds);
            return sysMenuDao.selectBatchIds(menuIds).stream().map(SysMenuDO::getPermission)
                .filter(StringUtils::hasText).collect(Collectors.toSet());
        }
    }

    @Override
    public boolean hasPermission(@NonNull Long userId, @NonNull String permissionCode) {
        return getUserPermissionCodes(userId).contains(permissionCode);
    }

    @Override
    public boolean hasPermission(@NonNull Long userId, @NonNull Collection<String> permissionCodes) {
        Set<String> userPermissions = getUserPermissionCodes(userId);
        if (userPermissions.contains("*:*:*")) {
            return true;
        }
        for (String permission : permissionCodes) {
            if (userPermissions.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRole(top.sephy.infra.system.dto.cmd.CreateSysRoleCmd cmd) {
        // 创建角色基本信息
        SysRoleDO roleDO = new SysRoleDO();
        roleDO.setRoleCode(StringUtils.hasText(cmd.getCode()) ? cmd.getCode() : cmd.getName());
        roleDO.setRoleLabel(cmd.getName());
        roleDO.setRoleStatus(StringUtils.hasText(cmd.getStatus()) ? cmd.getStatus() : "ENABLED");
        roleDO.setSysBuildIn(false);

        sysRoleDao.insert(roleDO);

        // 关联权限
        if (!CollectionUtils.isEmpty(cmd.getPermissions())) {
            List<top.sephy.infra.system.entity.SysRolePermissionDO> rolePermissions =
                cmd.getPermissions().stream().map(permissionId -> {
                    top.sephy.infra.system.entity.SysRolePermissionDO rp =
                        new top.sephy.infra.system.entity.SysRolePermissionDO();
                    rp.setRoleId(roleDO.getId());
                    rp.setPermissionId(permissionId);
                    return rp;
                }).collect(Collectors.toList());

            sysRolePermissionDao.insertBatchSomeColumn(rolePermissions);
        }

        log.info("创建角色成功: roleId={}, roleName={}", roleDO.getId(), roleDO.getRoleLabel());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(top.sephy.infra.system.dto.cmd.UpdateSysRoleCmd cmd) {
        // 检查角色是否存在
        SysRoleDO existingRole = sysRoleDao.selectById(cmd.getId());
        if (existingRole == null) {
            throw new IllegalArgumentException("角色不存在: " + cmd.getId());
        }

        // 更新角色基本信息
        SysRoleDO roleDO = new SysRoleDO();
        roleDO.setId(cmd.getId());
        if (StringUtils.hasText(cmd.getCode())) {
            roleDO.setRoleCode(cmd.getCode());
        }
        if (StringUtils.hasText(cmd.getName())) {
            roleDO.setRoleLabel(cmd.getName());
        }
        if (StringUtils.hasText(cmd.getStatus())) {
            roleDO.setRoleStatus(cmd.getStatus());
        }

        sysRoleDao.updateById(roleDO);

        // 更新权限关联：先删除旧的，再插入新的
        if (cmd.getPermissions() != null) {
            // 删除旧的权限关联
            sysRolePermissionDao.delete(Wrappers.lambdaQuery(top.sephy.infra.system.entity.SysRolePermissionDO.class)
                .eq(top.sephy.infra.system.entity.SysRolePermissionDO::getRoleId, cmd.getId()));

            // 插入新的权限关联
            if (!CollectionUtils.isEmpty(cmd.getPermissions())) {
                List<top.sephy.infra.system.entity.SysRolePermissionDO> rolePermissions =
                    cmd.getPermissions().stream().map(permissionId -> {
                        top.sephy.infra.system.entity.SysRolePermissionDO rp =
                            new top.sephy.infra.system.entity.SysRolePermissionDO();
                        rp.setRoleId(cmd.getId());
                        rp.setPermissionId(permissionId);
                        rp.setDeleted(0L);
                        return rp;
                    }).collect(Collectors.toList());

                sysRolePermissionDao.insertBatchSomeColumn(rolePermissions);
            }
        }

        log.info("更新角色成功: roleId={}, roleName={}", cmd.getId(), cmd.getName());
    }
}
