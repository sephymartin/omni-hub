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

import java.util.List;

import top.sephy.infra.system.dto.SmsContextDTO;

public class CompositeSmsFilter implements SmsFilter {

    private List<SmsFilter> filters;

    public CompositeSmsFilter(List<SmsFilter> filters) {
        this.filters = filters;
    }

    @Override
    public CheckResult canSend(SmsContextDTO smsContextDTO) {
        for (SmsFilter filter : filters) {
            CheckResult result = filter.canSend(smsContextDTO);
            if (!result.isPass()) {
                return result;
            }
        }
        return CheckResult.PASS;
    }
}
