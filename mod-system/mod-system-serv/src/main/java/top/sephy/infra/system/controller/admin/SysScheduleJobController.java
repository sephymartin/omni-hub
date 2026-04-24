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

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.paging.PagingQuery;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysScheduleJobDTO;
import top.sephy.infra.system.dto.SysScheduleJobLogDTO;
import top.sephy.infra.system.dto.cmd.CreateScheduleJobCmd;
import top.sephy.infra.system.dto.cmd.UpdateScheduleJobCmd;
import top.sephy.infra.system.dto.query.ScheduleJobQuery;
import top.sephy.infra.system.service.SysScheduleJobService;

/**
 * 定时任务管理 Controller
 */
@RestController
@RequestMapping(ADMIN_API_PREFIX + "/schedule/job")
@RequiredArgsConstructor
public class SysScheduleJobController {

    private final SysScheduleJobService scheduleJobService;

    /**
     * 分页查询任务列表
     */
    @PostMapping("/list")
    public PagingResult<SysScheduleJobDTO> listJobs(PagingQuery pagingQuery,
        @RequestBody(required = false) ScheduleJobQuery query) {
        if (query == null) {
            query = new ScheduleJobQuery();
        }
        return scheduleJobService.listJobs(pagingQuery, query);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{id}")
    public SysScheduleJobDTO getJob(@PathVariable Long id) {
        return scheduleJobService.getJob(id);
    }

    /**
     * 创建任务
     */
    @PostMapping("/create")
    public Long createJob(@RequestBody @Validated CreateScheduleJobCmd cmd) {
        return scheduleJobService.createJob(cmd);
    }

    /**
     * 更新任务
     */
    @PostMapping("/update")
    public void updateJob(@RequestBody @Validated UpdateScheduleJobCmd cmd) {
        scheduleJobService.updateJob(cmd);
    }

    /**
     * 删除任务
     */
    @PostMapping("/delete")
    public void deleteJob(@RequestParam Long id) {
        scheduleJobService.deleteJob(id);
    }

    /**
     * 启用任务
     */
    @PostMapping("/enable")
    public void enableJob(@RequestParam Long id) {
        scheduleJobService.enableJob(id);
    }

    /**
     * 禁用任务
     */
    @PostMapping("/disable")
    public void disableJob(@RequestParam Long id) {
        scheduleJobService.disableJob(id);
    }

    /**
     * 立即执行任务
     */
    @PostMapping("/execute")
    public void executeJob(@RequestParam Long id) {
        scheduleJobService.executeJob(id);
    }

    /**
     * 分页查询任务执行日志
     */
    @PostMapping("/log/list")
    public PagingResult<SysScheduleJobLogDTO> listJobLogs(PagingQuery pagingQuery,
        @RequestParam(required = false) Long jobId) {
        return scheduleJobService.listJobLogs(pagingQuery, jobId);
    }
}
