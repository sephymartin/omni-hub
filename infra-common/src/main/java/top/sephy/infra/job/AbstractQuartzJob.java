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
package top.sephy.infra.job;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobKey;
import org.quartz.Trigger;

import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.utils.JacksonUtils;

/**
 * @author sephy
 * @date 2022-04-11 12:46
 */
@Slf4j
public abstract class AbstractQuartzJob implements Job {

    private static final String PARAM_RUN_ASYNC = "runAsync";

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            Trigger trigger = context.getTrigger();
            JobDetail jobDetail = context.getJobDetail();
            JobDataMap mergedJobDataMap = context.getMergedJobDataMap();
            JobKey jobKey = trigger.getJobKey();
            Class<? extends Job> jobClass = jobDetail.getJobClass();
            log.info("开始执行任务: trigger: {}, jobDetail: {}, mergedJobDataMap: {}",
                jobKey.getName() + ":" + jobKey.getGroup(), jobClass.getName(),
                JacksonUtils.toJson(mergedJobDataMap.getWrappedMap()));
        } catch (Exception e) {
            log.error("记录任务日志异常", e);
        }
        this.doExecute(context);
    }

    protected abstract void doExecute(JobExecutionContext context) throws JobExecutionException;

    protected boolean getRunAsync(JobExecutionContext context) {
        boolean runAsync = true;
        JobDataMap jobDataMap = context.getMergedJobDataMap();
        if (jobDataMap.containsKey(PARAM_RUN_ASYNC)) {
            runAsync = jobDataMap.getBoolean(PARAM_RUN_ASYNC);
        }
        return runAsync;
    }
}
