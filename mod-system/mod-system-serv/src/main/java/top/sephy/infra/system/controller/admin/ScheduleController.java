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
package top.sephy.infra.system.controller.admin;

import static top.sephy.infra.consts.URLConstants.ADMIN_API_PREFIX;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import lombok.Data;
import top.sephy.infra.paging.PagingQuery;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.ScheduleJobDTO;
import top.sephy.infra.system.service.ScheduleService;

/**
 * @author sephy
 * @date 2022-02-13 18:42
 */
@RequestMapping(ADMIN_API_PREFIX + "/schedule")
// @RestController
public class ScheduleController {

    @Resource
    private ScheduleService scheduleService;

    @PostMapping("/list")
    public PagingResult<ScheduleJobDTO> listJobs(PagingQuery pagingQuery) {
        return scheduleService.listJobs(pagingQuery);
    }

    @PostMapping("/unScheduleJob")
    public void unScheduleJob(@RequestBody ScheduleIdentity request) {
        scheduleService.unScheduleJob(request.getName(), request.getGroup());
    }

    @PostMapping("/scheduleJob")
    public void scheduleJob() {
        // scheduleService
    }

    @PostMapping("/executeJob")
    public void executeJob(@RequestBody ScheduleIdentity request) {

        scheduleService.runAJobNow(request.getName(), request.getGroup(), request.getParams());
    }

    @Data
    public static class ScheduleIdentity {

        private String name;

        private String group;

        private Map<String, Object> params;
    }
}
