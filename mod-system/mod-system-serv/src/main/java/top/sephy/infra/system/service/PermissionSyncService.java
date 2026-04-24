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

import org.springframework.beans.factory.annotation.Value;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.dao.SysPermissionDao;
import top.sephy.infra.system.entity.SysPermissionDO;

/**
 * 权限同步服务
 */
// @Service
@Slf4j
@RequiredArgsConstructor
public class PermissionSyncService {

    private final SysPermissionDao sysPermissionDao;

    @Value("${system.permission.auto-sync:true}")
    private boolean autoSync;

    @PostConstruct
    public void syncPermissions() {
        if (!autoSync) {
            log.info("权限自动同步已禁用，跳过同步");
            return;
        }

        log.info("开始同步权限定义到数据库...");

        int added = 0;
        int updated = 0;

        for (PermissionDefinitions.PermissionDef def : PermissionDefinitions.ALL_PERMISSIONS) {
            SysPermissionDO existing = sysPermissionDao.selectOne(Wrappers.lambdaQuery(SysPermissionDO.class)
                .eq(SysPermissionDO::getPermissionCode, def.getCode()).last("LIMIT 1"));

            if (existing == null) {
                SysPermissionDO permission = new SysPermissionDO();
                permission.setParentId(0L);
                permission.setPermissionCode(def.getCode());
                permission.setPermissionName(def.getName());
                permission.setPermissionType(def.getType());
                permission.setResourceUrls(def.getResourceUrls());
                permission.setSort((short)100);
                permission.setStatusCode(true);
                permission.setSysBuildIn(true);
                sysPermissionDao.insert(permission);
                log.debug("新增权限: {}", def.getCode());
                added++;
            } else {
                existing.setPermissionName(def.getName());
                existing.setPermissionType(def.getType());
                existing.setResourceUrls(def.getResourceUrls());
                sysPermissionDao.updateById(existing);
                log.debug("更新权限: {}", def.getCode());
                updated++;
            }
        }

        log.info("权限同步完成，新增 {} 个，更新 {} 个", added, updated);
    }
}
