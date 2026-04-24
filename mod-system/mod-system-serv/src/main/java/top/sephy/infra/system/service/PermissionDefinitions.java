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

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 权限定义
 */
public class PermissionDefinitions {

    public static final List<PermissionDef> ALL_PERMISSIONS = List.of(permission("system:view", "系统管理", "menu", null),
        permission("system:user:view", "用户查看", "menu", List.of("/admin/user/list", "/admin/user/get/*")),
        permission("system:user:add", "用户新增", "button", List.of("/admin/user/add")),
        permission("system:user:edit", "用户编辑", "button", List.of("/admin/user/update")),
        permission("system:user:delete", "用户删除", "button", List.of("/admin/user/delete/*")),
        permission("system:user:export", "用户导出", "button", List.of("/admin/user/export")),
        permission("system:user:import", "用户导入", "button", List.of("/admin/user/import")),

        permission("system:role:view", "角色查看", "menu", List.of("/admin/role/list", "/admin/role/get/*")),
        permission("system:role:add", "角色新增", "button", List.of("/admin/role/add")),
        permission("system:role:edit", "角色编辑", "button", List.of("/admin/role/update")),
        permission("system:role:delete", "角色删除", "button", List.of("/admin/role/delete/*")),
        permission("system:role:status", "角色状态", "button", List.of("/admin/role/updateStatus")),

        permission("system:menu:view", "菜单查看", "menu", List.of("/admin/menu/list", "/admin/menu/get/*")),
        permission("system:menu:add", "菜单新增", "button", List.of("/admin/menu/add")),
        permission("system:menu:edit", "菜单编辑", "button", List.of("/admin/menu/update")),
        permission("system:menu:delete", "菜单删除", "button", List.of("/admin/menu/delete/*")),

        permission("system:dept:view", "部门查看", "menu", List.of("/admin/dept/list", "/admin/dept/get/*")),
        permission("system:dept:add", "部门新增", "button", List.of("/admin/dept/add")),
        permission("system:dept:edit", "部门编辑", "button", List.of("/admin/dept/update")),
        permission("system:dept:delete", "部门删除", "button", List.of("/admin/dept/delete/*")),

        permission("saobei:view", "扫呗管理", "menu", null),
        permission("saobei:merchant:view", "商户查看", "menu", List.of("/admin/saobei/merchant/list")),
        permission("saobei:merchant:add", "商户新增", "button", List.of("/admin/saobei/merchant/add")),
        permission("saobei:merchant:edit", "商户编辑", "button", List.of("/admin/saobei/merchant/update")),
        permission("saobei:merchant:delete", "商户删除", "button", List.of("/admin/saobei/merchant/delete/*")),

        permission("saobei:token:view", "令牌查看", "menu", List.of("/admin/saobei/token/list")),
        permission("saobei:token:add", "令牌新增", "button", List.of("/admin/saobei/token/add")),
        permission("saobei:token:delete", "令牌删除", "button", List.of("/admin/saobei/token/delete/*")),

        permission("saobei:payment:view", "支付查看", "menu", List.of("/admin/saobei/payment/list")),
        permission("saobei:payment:export", "支付导出", "button", List.of("/admin/saobei/payment/export")));

    private static PermissionDef permission(String code, String name, String type, List<String> urls) {
        return new PermissionDef(code, name, type, urls);
    }

    @Data
    @AllArgsConstructor
    public static class PermissionDef {
        private String code;
        private String name;
        private String type;
        private List<String> resourceUrls;
    }
}
