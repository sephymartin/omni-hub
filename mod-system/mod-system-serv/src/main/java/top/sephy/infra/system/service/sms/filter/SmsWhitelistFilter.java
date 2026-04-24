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
package top.sephy.infra.system.service.sms.filter;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import lombok.AllArgsConstructor;
import top.sephy.infra.system.dao.SmsWhitelistDao;
import top.sephy.infra.system.dto.SmsContextDTO;
import top.sephy.infra.system.entity.SmsWhitelistDO;

@AllArgsConstructor
public class SmsWhitelistFilter implements SmsFilter {

    private final SmsWhitelistDao smsWhitelistDao;

    @Override
    public CheckResult canSend(SmsContextDTO smsContextDTO) {
        boolean exists = smsWhitelistDao.exists(
            Wrappers.lambdaQuery(SmsWhitelistDO.class).eq(SmsWhitelistDO::getMobile, smsContextDTO.getMobile()));
        if (!exists) {
            return CheckResult.deny("白名单校验未通过");
        }
        return CheckResult.PASS;
    }
}
