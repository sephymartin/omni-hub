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
package top.sephy.infra.system.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import top.sephy.infra.utils.DateTimeUtils;

@Data
public class SysUserDTO {

    private Long id;

    private String username;

    // private String pwd;

    private String email;

    // @JsonDesensitize(DesensitizationStrategy.MOBILE_PHONE)
    private String mobile;

    private String avatar;

    private String nickname;

    private String userStatus;

    // @TranslateDict(type = DictTypeConstants.ENABLE_STATUS, keyFieldName = "userStatus", defaultValue = "未知")
    // private String userStatusName;

    private Long deptId;

    private List<Long> roleIds;

    private List<Long> positionIds;

    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    private LocalDateTime createdTime;
}
