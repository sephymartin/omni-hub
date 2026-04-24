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
package top.sephy.infra.system.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.paging.PagingQuery;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dao.SysScheduleJobDao;
import top.sephy.infra.system.dao.SysScheduleJobLogDao;
import top.sephy.infra.system.dto.SysScheduleJobDTO;
import top.sephy.infra.system.dto.SysScheduleJobLogDTO;
import top.sephy.infra.system.dto.cmd.CreateScheduleJobCmd;
import top.sephy.infra.system.dto.cmd.UpdateScheduleJobCmd;
import top.sephy.infra.system.dto.query.ScheduleJobQuery;
import top.sephy.infra.system.entity.SysScheduleJobDO;
import top.sephy.infra.system.entity.SysScheduleJobLogDO;
import top.sephy.infra.system.schedule.ScheduleJobManager;
import top.sephy.infra.system.schedule.ScheduleJobStatus;
import top.sephy.infra.system.service.SysScheduleJobService;

/**
 * 定时任务 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class SysScheduleJobServiceImpl implements SysScheduleJobService {

    private final SysScheduleJobDao scheduleJobDao;
    private final SysScheduleJobLogDao scheduleJobLogDao;
    private final ScheduleJobManager scheduleJobManager;

    @Override
    public PagingResult<SysScheduleJobDTO> listJobs(PagingQuery pagingQuery, ScheduleJobQuery query) {
        Page<SysScheduleJobDO> page = scheduleJobDao.selectPage(pagingQuery.toMpPage(),
            Wrappers.lambdaQuery(SysScheduleJobDO.class)
                .like(query.getJobName() != null, SysScheduleJobDO::getJobName, query.getJobName())
                .eq(query.getBeanName() != null, SysScheduleJobDO::getBeanName, query.getBeanName())
                .eq(query.getJobStatus() != null, SysScheduleJobDO::getJobStatus, query.getJobStatus())
                .orderByDesc(SysScheduleJobDO::getCreatedTime));

        List<SysScheduleJobDTO> dtoList =
            page.getRecords().stream().map(this::convertToDTO).collect(Collectors.toList());

        return PagingResult.from(page, dtoList);
    }

    @Override
    public SysScheduleJobDTO getJob(Long id) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(id);
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }
        return convertToDTO(jobDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createJob(CreateScheduleJobCmd cmd) {
        // 检查任务名称是否重复
        long count = scheduleJobDao.selectCount(
            Wrappers.lambdaQuery(SysScheduleJobDO.class).eq(SysScheduleJobDO::getJobName, cmd.getJobName()));
        if (count > 0) {
            throw new SystemException("任务名称已存在: " + cmd.getJobName());
        }

        // 创建任务
        SysScheduleJobDO jobDO = new SysScheduleJobDO();
        BeanUtils.copyProperties(cmd, jobDO);
        scheduleJobDao.insert(jobDO);

        // 如果是启用状态，立即调度
        if (ScheduleJobStatus.ENABLED.equals(jobDO.getJobStatus())) {
            scheduleJobManager.scheduleJob(jobDO);
        }

        return jobDO.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(UpdateScheduleJobCmd cmd) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(cmd.getId());
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }

        // 更新任务
        SysScheduleJobDO updateDO = new SysScheduleJobDO();
        updateDO.setId(cmd.getId());
        if (cmd.getJobDescription() != null) {
            updateDO.setJobDescription(cmd.getJobDescription());
        }
        if (cmd.getCronExpression() != null) {
            updateDO.setCronExpression(cmd.getCronExpression());
        }
        if (cmd.getJobParams() != null) {
            updateDO.setJobParams(cmd.getJobParams());
        }
        scheduleJobDao.updateById(updateDO);

        // 重新调度任务
        SysScheduleJobDO updatedJob = scheduleJobDao.selectById(cmd.getId());
        scheduleJobManager.rescheduleJob(updatedJob);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Long id) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(id);
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }

        // 取消调度
        scheduleJobManager.cancelJob(jobDO.getJobName());

        // 逻辑删除
        scheduleJobDao.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableJob(Long id) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(id);
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }

        if (ScheduleJobStatus.ENABLED.equals(jobDO.getJobStatus())) {
            return; // 已经是启用状态
        }

        // 更新状态
        SysScheduleJobDO updateDO = new SysScheduleJobDO();
        updateDO.setId(id);
        updateDO.setJobStatus(ScheduleJobStatus.ENABLED);
        scheduleJobDao.updateById(updateDO);

        // 调度任务
        jobDO.setJobStatus(ScheduleJobStatus.ENABLED);
        scheduleJobManager.scheduleJob(jobDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableJob(Long id) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(id);
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }

        if (ScheduleJobStatus.DISABLED.equals(jobDO.getJobStatus())) {
            return; // 已经是禁用状态
        }

        // 更新状态
        SysScheduleJobDO updateDO = new SysScheduleJobDO();
        updateDO.setId(id);
        updateDO.setJobStatus(ScheduleJobStatus.DISABLED);
        scheduleJobDao.updateById(updateDO);

        // 取消调度
        scheduleJobManager.cancelJob(jobDO.getJobName());
    }

    @Override
    public void executeJob(Long id) {
        SysScheduleJobDO jobDO = scheduleJobDao.selectById(id);
        if (jobDO == null) {
            throw new SystemException("任务不存在");
        }

        scheduleJobManager.executeNow(jobDO.getJobName());
    }

    @Override
    public PagingResult<SysScheduleJobLogDTO> listJobLogs(PagingQuery pagingQuery, Long jobId) {
        Page<SysScheduleJobLogDO> page = scheduleJobLogDao.selectPage(pagingQuery.toMpPage(),
            Wrappers.lambdaQuery(SysScheduleJobLogDO.class).eq(jobId != null, SysScheduleJobLogDO::getJobId, jobId)
                .orderByDesc(SysScheduleJobLogDO::getExecuteTime));

        List<SysScheduleJobLogDTO> dtoList =
            page.getRecords().stream().map(this::convertLogToDTO).collect(Collectors.toList());

        return PagingResult.from(page, dtoList);
    }

    private SysScheduleJobDTO convertToDTO(SysScheduleJobDO jobDO) {
        SysScheduleJobDTO dto = new SysScheduleJobDTO();
        BeanUtils.copyProperties(jobDO, dto);
        return dto;
    }

    private SysScheduleJobLogDTO convertLogToDTO(SysScheduleJobLogDO logDO) {
        SysScheduleJobLogDTO dto = new SysScheduleJobLogDTO();
        BeanUtils.copyProperties(logDO, dto);
        return dto;
    }
}
