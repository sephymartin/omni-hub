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
package top.sephy.infra.system.schedule;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.skywalking.apm.agent.core.context.ids.GlobalIdGenerator;
import org.slf4j.MDC;
import org.springframework.context.ApplicationContext;

import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.Job;
import top.sephy.infra.consts.GlobalSystemConstants;
import top.sephy.infra.system.dao.SysScheduleJobDao;
import top.sephy.infra.system.dao.SysScheduleJobLogDao;
import top.sephy.infra.system.entity.SysScheduleJobDO;
import top.sephy.infra.system.entity.SysScheduleJobLogDO;
import top.sephy.infra.utils.ThreadContextUtils;

/**
 * 任务执行包装器
 * <p>
 * 负责包装任务执行逻辑，记录执行日志，更新任务执行时间
 */
@Slf4j
public class JobExecutionWrapper implements Runnable {

    private final Long jobId;
    private final String jobName;
    private final String beanName;
    private final String jobParams;
    private final String triggerTraceId;
    private final ApplicationContext applicationContext;
    private final SysScheduleJobDao scheduleJobDao;
    private final SysScheduleJobLogDao scheduleJobLogDao;

    public JobExecutionWrapper(Long jobId, String jobName, String beanName, String jobParams, String triggerTraceId,
        ApplicationContext applicationContext, SysScheduleJobDao scheduleJobDao,
        SysScheduleJobLogDao scheduleJobLogDao) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.beanName = beanName;
        this.jobParams = jobParams;
        this.triggerTraceId = triggerTraceId;
        this.applicationContext = applicationContext;
        this.scheduleJobDao = scheduleJobDao;
        this.scheduleJobLogDao = scheduleJobLogDao;
    }

    @Override
    public void run() {
        LocalDateTime executeTime = LocalDateTime.now();
        SysScheduleJobLogDO logDO = new SysScheduleJobLogDO();
        logDO.setJobId(jobId);
        logDO.setJobName(jobName);
        logDO.setExecuteTime(executeTime);
        logDO.setCreatedTime(executeTime);

        String previousTraceId = ThreadContextUtils.getTraceId();
        String previousMdcTraceId = MDC.get(GlobalSystemConstants.TRACE_ID_NAME);
        String traceId = triggerTraceId;
        if (StringUtils.isBlank(traceId)) {
            traceId = GlobalIdGenerator.generate();
        }
        ThreadContextUtils.setTraceId(traceId);
        MDC.put(GlobalSystemConstants.TRACE_ID_NAME, traceId);
        logDO.setTraceId(traceId);

        try {
            log.info("开始执行定时任务: {}, Bean: {}", jobName, beanName);

            // 获取 Job Bean
            Job job = applicationContext.getBean(beanName, Job.class);

            // 执行任务
            job.execute(jobParams);

            // 记录成功日志
            LocalDateTime finishTime = LocalDateTime.now();
            long duration = ChronoUnit.MILLIS.between(executeTime, finishTime);

            logDO.setFinishTime(finishTime);
            logDO.setDurationMs((int)duration);
            logDO.setExecuteStatus(ScheduleJobExecuteStatus.SUCCESS);
            logDO.setExecuteResult("执行成功");

            log.info("定时任务执行成功: {}, 耗时: {}ms", jobName, duration);

        } catch (Exception e) {
            log.error("定时任务执行失败: {}, Bean: {}", jobName, beanName, e);

            // 记录失败日志
            LocalDateTime finishTime = LocalDateTime.now();
            long duration = ChronoUnit.MILLIS.between(executeTime, finishTime);

            logDO.setFinishTime(finishTime);
            logDO.setDurationMs((int)duration);
            logDO.setExecuteStatus(ScheduleJobExecuteStatus.FAILED);
            logDO.setExecuteResult("执行失败");
            logDO.setErrorMessage(e.getMessage());
        } finally {
            // 插入日志记录
            scheduleJobLogDao.insert(logDO);

            // 更新主表最后执行时间
            SysScheduleJobDO updateDO = new SysScheduleJobDO();
            updateDO.setId(jobId);
            updateDO.setLastExecuteTime(executeTime);
            scheduleJobDao.updateById(updateDO);

            if (StringUtils.isBlank(previousTraceId)) {
                ThreadContextUtils.setTraceId(null);
            } else {
                ThreadContextUtils.setTraceId(previousTraceId);
            }

            if (StringUtils.isBlank(previousMdcTraceId)) {
                MDC.remove(GlobalSystemConstants.TRACE_ID_NAME);
            } else {
                MDC.put(GlobalSystemConstants.TRACE_ID_NAME, previousMdcTraceId);
            }
        }
    }
}
