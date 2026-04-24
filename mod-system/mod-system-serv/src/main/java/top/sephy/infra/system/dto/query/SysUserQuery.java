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
package top.sephy.infra.system.dto.query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.sephy.infra.mybatis.query.ConverterStrategy;
import top.sephy.infra.mybatis.query.IgnoreQuery;
import top.sephy.infra.mybatis.query.QueryCondition;
import top.sephy.infra.mybatis.query.QueryOperator;
import top.sephy.infra.paging.QueryObject;
import top.sephy.infra.utils.DateTimeUtils;

@Data
public class SysUserQuery extends QueryObject {

    @Schema(description = "部门ID")
    @IgnoreQuery
    private Long deptId;

    @Schema(hidden = true, description = "部门ID列表")
    @QueryCondition(tableAlias = "t2", name = "dept_id", operator = QueryOperator.IN)
    private List<Long> deptIds;

    @Schema(description = "用户名")
    @QueryCondition(tableAlias = "t1")
    private String username;

    @Schema(description = "邮箱")
    @QueryCondition(tableAlias = "t1")
    private String email;

    @Schema(description = "手机号")
    @QueryCondition(tableAlias = "t1")
    private String mobile;

    @Schema(description = "昵称")
    @QueryCondition(tableAlias = "t1", converterStrategy = ConverterStrategy.LIKE_STRING)
    private String nickname;

    @QueryCondition(tableAlias = "t1")
    @Schema(description = "状态")
    private String userStatus;

    @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
    @Schema(description = "创建时间")
    @IgnoreQuery
    private LocalDate[] createdTime;

    @QueryCondition(tableAlias = "t1", name = "created_time", operator = QueryOperator.GE,
        converterStrategy = ConverterStrategy.TO_DATE_START)
    private LocalDateTime createdTimeStart;

    @QueryCondition(tableAlias = "t1", name = "created_time", operator = QueryOperator.LT,
        converterStrategy = ConverterStrategy.TO_DATE_END)
    private LocalDateTime createdTimeEnd;
}
