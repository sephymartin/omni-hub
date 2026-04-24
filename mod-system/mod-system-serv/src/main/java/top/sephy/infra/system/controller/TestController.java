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
package top.sephy.infra.system.controller;

import static top.sephy.infra.consts.URLConstants.API_PREFIX;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.system.dao.SysUserDao;

@RestController
@RequestMapping(API_PREFIX + "/test")
public class TestController {

    @Resource
    private SysUserDao sysUserDao;

    @GetMapping("/testDelete")
    public void testDelete() {
        sysUserDao.deleteById(2L);
    }

    @RequestMapping("/throwSystemException")
    public void throwSystemException() {
        throw new SystemException("test SystemException");
    }

    @RequestMapping("/throwException")
    public void throwException() throws Exception {
        throw new Exception("test Exception");
    }
}
