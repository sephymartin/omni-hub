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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.context.ApplicationContext;

import top.sephy.infra.Job;
import top.sephy.infra.consts.GlobalSystemConstants;
import top.sephy.infra.system.dao.SysScheduleJobDao;
import top.sephy.infra.system.dao.SysScheduleJobLogDao;
import top.sephy.infra.system.entity.SysScheduleJobLogDO;
import top.sephy.infra.utils.ThreadContextUtils;

class JobExecutionWrapperTest {

    @AfterEach
    void cleanUpContext() {
        ThreadContextUtils.setTraceId(null);
        MDC.remove(GlobalSystemConstants.TRACE_ID_NAME);
    }

    @Test
    void shouldRestoreOriginalMdcTraceIdAfterExecution() throws Exception {
        ThreadContextUtils.setTraceId(null);
        MDC.put(GlobalSystemConstants.TRACE_ID_NAME, "upstream-mdc-trace");

        ApplicationContext applicationContext = mock(ApplicationContext.class);
        Job job = mock(Job.class);
        when(applicationContext.getBean(eq("testJobBean"), eq(Job.class))).thenReturn(job);
        doNothing().when(job).execute(any());

        SysScheduleJobDao scheduleJobDao = mock(SysScheduleJobDao.class);
        SysScheduleJobLogDao scheduleJobLogDao = mock(SysScheduleJobLogDao.class);

        JobExecutionWrapper wrapper = new JobExecutionWrapper(1L, "jobName", "testJobBean", "{\"k\":\"v\"}", null,
            applicationContext, scheduleJobDao, scheduleJobLogDao);

        wrapper.run();

        ArgumentCaptor<SysScheduleJobLogDO> logCaptor = ArgumentCaptor.forClass(SysScheduleJobLogDO.class);
        verify(scheduleJobLogDao).insert(logCaptor.capture());
        SysScheduleJobLogDO logDO = logCaptor.getValue();
        assertNotNull(logDO.getTraceId());
        assertTrue(!logDO.getTraceId().isBlank());
        assertNull(ThreadContextUtils.getTraceId());
        assertEquals("upstream-mdc-trace", MDC.get(GlobalSystemConstants.TRACE_ID_NAME));
    }

    @Test
    void shouldUseTriggerTraceIdWhenProvided() throws Exception {
        ThreadContextUtils.setTraceId(null);
        MDC.remove(GlobalSystemConstants.TRACE_ID_NAME);

        ApplicationContext applicationContext = mock(ApplicationContext.class);
        Job job = mock(Job.class);
        when(applicationContext.getBean(eq("testJobBean"), eq(Job.class))).thenReturn(job);
        doNothing().when(job).execute(any());

        SysScheduleJobDao scheduleJobDao = mock(SysScheduleJobDao.class);
        SysScheduleJobLogDao scheduleJobLogDao = mock(SysScheduleJobLogDao.class);

        JobExecutionWrapper wrapper = new JobExecutionWrapper(1L, "jobName", "testJobBean", "{\"k\":\"v\"}",
            "trace-from-trigger", applicationContext, scheduleJobDao, scheduleJobLogDao);

        wrapper.run();

        ArgumentCaptor<SysScheduleJobLogDO> logCaptor = ArgumentCaptor.forClass(SysScheduleJobLogDO.class);
        verify(scheduleJobLogDao).insert(logCaptor.capture());
        SysScheduleJobLogDO logDO = logCaptor.getValue();
        assertEquals("trace-from-trigger", logDO.getTraceId());
        assertNull(ThreadContextUtils.getTraceId());
        assertNull(MDC.get(GlobalSystemConstants.TRACE_ID_NAME));
    }
}
