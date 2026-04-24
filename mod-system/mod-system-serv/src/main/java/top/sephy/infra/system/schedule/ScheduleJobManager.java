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

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.context.ApplicationContext;
import org.springframework.context.SmartLifecycle;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.system.dao.SysScheduleJobDao;
import top.sephy.infra.system.dao.SysScheduleJobLogDao;
import top.sephy.infra.system.entity.SysScheduleJobDO;
import top.sephy.infra.utils.JacksonUtils;
import top.sephy.infra.utils.ThreadContextUtils;

/**
 * 定时任务调度管理器
 * <p>
 * 实现 SmartLifecycle，在应用启动时自动加载并调度启用的定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleJobManager implements SmartLifecycle {

    private final TaskScheduler taskScheduler;
    private final ApplicationContext applicationContext;
    private final SysScheduleJobDao scheduleJobDao;
    private final SysScheduleJobLogDao scheduleJobLogDao;

    private final ConcurrentHashMap<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();
    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean running = false;

    @Override
    public void start() {
        lock.lock();
        try {
            if (running) {
                return;
            }

            log.info("开始加载并调度定时任务...");

            // 从数据库加载启用状态的任务
            List<SysScheduleJobDO> enabledJobs = scheduleJobDao.selectList(Wrappers.lambdaQuery(SysScheduleJobDO.class)
                .eq(SysScheduleJobDO::getJobStatus, ScheduleJobStatus.ENABLED));

            log.info("找到 {} 个启用的定时任务", enabledJobs.size());

            // 逐个调度任务
            for (SysScheduleJobDO job : enabledJobs) {
                try {
                    scheduleJobInternal(job);
                    log.info("成功调度任务: {}", job.getJobName());
                } catch (Exception e) {
                    log.error("调度任务失败: {}", job.getJobName(), e);
                }
            }

            running = true;
            log.info("定时任务调度完成");

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void stop() {
        lock.lock();
        try {
            if (!running) {
                return;
            }

            log.info("开始停止所有定时任务...");

            // 取消所有任务
            scheduledTasks.forEach((jobName, future) -> {
                try {
                    future.cancel(false);
                    log.info("已取消任务: {}", jobName);
                } catch (Exception e) {
                    log.error("取消任务失败: {}", jobName, e);
                }
            });

            scheduledTasks.clear();
            running = false;

            log.info("所有定时任务已停止");

        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE; // 最后启动
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    /**
     * 调度任务
     */
    public void scheduleJob(SysScheduleJobDO job) {
        lock.lock();
        try {
            // 如果任务已存在，先取消
            cancelJobInternal(job.getJobName());

            // 调度新任务
            scheduleJobInternal(job);

            log.info("任务调度成功: {}", job.getJobName());

        } finally {
            lock.unlock();
        }
    }

    /**
     * 取消任务
     */
    public void cancelJob(String jobName) {
        lock.lock();
        try {
            cancelJobInternal(jobName);
            log.info("任务取消成功: {}", jobName);

        } finally {
            lock.unlock();
        }
    }

    /**
     * 重新调度任务
     */
    public void rescheduleJob(SysScheduleJobDO job) {
        lock.lock();
        try {
            // 先取消旧任务
            cancelJobInternal(job.getJobName());

            // 如果任务是启用状态，重新调度
            if (ScheduleJobStatus.ENABLED.equals(job.getJobStatus())) {
                scheduleJobInternal(job);
            }

            log.info("任务重新调度成功: {}", job.getJobName());

        } finally {
            lock.unlock();
        }
    }

    /**
     * 立即执行任务
     */
    public void executeNow(String jobName) {
        SysScheduleJobDO job = scheduleJobDao
            .selectOne(Wrappers.lambdaQuery(SysScheduleJobDO.class).eq(SysScheduleJobDO::getJobName, jobName));

        if (job == null) {
            throw new SystemException("任务不存在: " + jobName);
        }

        // 创建执行包装器并立即执行
        String jobParams = job.getJobParams() == null ? null : JacksonUtils.toJson(job.getJobParams());
        String triggerTraceId = ThreadContextUtils.getTraceId();
        JobExecutionWrapper wrapper = new JobExecutionWrapper(job.getId(), job.getJobName(), job.getBeanName(),
            jobParams, triggerTraceId, applicationContext, scheduleJobDao, scheduleJobLogDao);

        // 提交到线程池立即执行
        taskScheduler.schedule(wrapper, java.time.Instant.now());

        log.info("任务立即执行: {}", jobName);
    }

    /**
     * 内部方法：调度任务
     */
    private void scheduleJobInternal(SysScheduleJobDO job) {
        // 校验 Cron 表达式
        if (!CronExpression.isValidExpression(job.getCronExpression())) {
            throw new SystemException("无效的 Cron 表达式: " + job.getCronExpression());
        }

        // 创建任务包装器
        String jobParams = job.getJobParams() == null ? null : JacksonUtils.toJson(job.getJobParams());
        // 定时触发没有上游请求上下文，执行时由 wrapper 生成 traceId
        String triggerTraceId = null;
        JobExecutionWrapper wrapper = new JobExecutionWrapper(job.getId(), job.getJobName(), job.getBeanName(),
            jobParams, triggerTraceId, applicationContext, scheduleJobDao, scheduleJobLogDao);

        // 使用 CronTrigger 调度任务
        CronTrigger trigger = new CronTrigger(job.getCronExpression());
        ScheduledFuture<?> future = taskScheduler.schedule(wrapper, trigger);

        // 存储到 Map
        scheduledTasks.put(job.getJobName(), future);
    }

    /**
     * 内部方法：取消任务
     */
    private void cancelJobInternal(String jobName) {
        ScheduledFuture<?> future = scheduledTasks.remove(jobName);
        if (future != null) {
            future.cancel(false);
        }
    }
}
