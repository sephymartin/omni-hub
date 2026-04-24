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
package top.sephy.infra.consts;

/**
 * URL 路径常量定义
 * <p>
 * 所有 API 路径的单一真相来源，用于 Controller 的 @RequestMapping 和 Security 配置
 */
public interface URLConstants {

    // ============ 基础路径 ============
    String API_PREFIX = "/api";
    String OPEN_API_PREFIX = "/openapi";

    // ============ 模块路径 ============
    String ADMIN_API_PREFIX = API_PREFIX + "/admin";
    String APP_API_PREFIX = API_PREFIX + "/app";

    // ============ 认证路径 ============
    String AUTH_PATH = "/auth";
    String LOGIN_PATH = "/login";
    String LOGOUT_PATH = "/logout";
    String LOGIN_URL = AUTH_PATH + LOGIN_PATH;
    String LOGOUT_URL = AUTH_PATH + LOGOUT_PATH;
    String API_LOGIN_URL = API_PREFIX + LOGIN_URL;
    String API_LOGOUT_URL = API_PREFIX + LOGOUT_URL;

    // ============ Ant 路径匹配（用于 Security） ============
    String ADMIN_ANT_PATTERN = ADMIN_API_PREFIX + "/**";
    String APP_ANT_PATTERN = APP_API_PREFIX + "/**";

    // ============ 其他 ============
    String LOGIN_SUCCESS_FORWARD_URL = "/loginSuccess";
    String LOGOUT_SUCCESS_FORWARD_URL = "/logoutSuccess";
}
