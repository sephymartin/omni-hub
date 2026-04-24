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

import java.util.List;
import java.util.Map;

import org.springframework.scheduling.quartz.QuartzJobBean;

import top.sephy.infra.paging.PagingQuery;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.dto.ScheduleJobDTO;

/**
 * @author sephy
 * @date 2022-02-08 21:55
 */
public interface ScheduleService {

    /**
     * 增加一个任务job
     * 
     * @param jobClass 任务job实现类
     * @param jobName 任务job名称（保证唯一性）
     * @param jobGroupName 任务job组名
     * @param jobTime 任务时间间隔（秒）
     * @param jobTimes 任务运行次数（若<0，则不限次数）
     * @param jobData 任务参数
     */
    void addJob(Class<? extends QuartzJobBean> jobClass, String jobName, String jobGroupName, int jobTime, int jobTimes,
        Map jobData);

    /**
     * 增加一个任务job
     * 
     * @param jobClass 任务job实现类
     * @param jobName 任务job名称（保证唯一性）
     * @param jobGroupName 任务job组名
     * @param jobTime 任务时间表达式
     * @param jobData 任务参数
     */
    void addJob(Class<? extends QuartzJobBean> jobClass, String jobName, String jobGroupName, String jobTime,
        Map jobData);

    /**
     * 修改一个任务job
     * 
     * @param jobName 任务名称
     * @param jobGroupName 任务组名
     * @param jobTime cron时间表达式
     */
    void updateJob(String jobName, String jobGroupName, String jobTime);

    void unScheduleJob(String name, String group);

    /**
     * 删除一个任务job
     * 
     * @param jobName
     * @param jobGroupName
     */
    void deleteJob(String jobName, String jobGroupName);

    /**
     * 暂停一个任务job
     * 
     * @param jobName
     * @param jobGroupName
     */
    void pauseJob(String jobName, String jobGroupName);

    /**
     * 恢复一个任务job
     * 
     * @param jobName
     * @param jobGroupName
     */
    void resumeJob(String jobName, String jobGroupName);

    /**
     * 立即执行一个任务job
     * 
     * @param jobName
     * @param jobGroupName
     */
    void runAJobNow(String jobName, String jobGroupName);

    /**
     * 立即执行一个任务job
     * 
     * @param jobName
     * @param jobGroupName
     * @param params
     */
    void runAJobNow(String jobName, String jobGroupName, Map<String, Object> params);

    /**
     * 获取所有任务job
     * 
     * @return
     */
    List<Map<String, Object>> queryAllJob();

    /**
     * 获取正在运行的任务job
     * 
     * @return
     */
    List<Map<String, Object>> queryRunJob();

    PagingResult<ScheduleJobDTO> listJobs(PagingQuery pagingQuery);
}
