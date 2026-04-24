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

import top.sephy.infra.paging.PagingQuery;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.SysScheduleJobDTO;
import top.sephy.infra.system.dto.SysScheduleJobLogDTO;
import top.sephy.infra.system.dto.cmd.CreateScheduleJobCmd;
import top.sephy.infra.system.dto.cmd.UpdateScheduleJobCmd;
import top.sephy.infra.system.dto.query.ScheduleJobQuery;

/**
 * 定时任务 Service 接口
 */
public interface SysScheduleJobService {

    /**
     * 分页查询任务列表
     */
    PagingResult<SysScheduleJobDTO> listJobs(PagingQuery pagingQuery, ScheduleJobQuery query);

    /**
     * 获取任务详情
     */
    SysScheduleJobDTO getJob(Long id);

    /**
     * 创建任务
     */
    Long createJob(CreateScheduleJobCmd cmd);

    /**
     * 更新任务
     */
    void updateJob(UpdateScheduleJobCmd cmd);

    /**
     * 删除任务
     */
    void deleteJob(Long id);

    /**
     * 启用任务
     */
    void enableJob(Long id);

    /**
     * 禁用任务
     */
    void disableJob(Long id);

    /**
     * 立即执行任务
     */
    void executeJob(Long id);

    /**
     * 分页查询任务执行日志
     */
    PagingResult<SysScheduleJobLogDTO> listJobLogs(PagingQuery pagingQuery, Long jobId);
}
