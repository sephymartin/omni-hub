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
package top.sephy.config;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.support.TaskExecutorAdapter;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import top.sephy.infra.concurrent.PriorityThreadPoolExecutor;

/**
 * @author sephy
 * @date 2022-04-29 17:25
 */
@Configuration(proxyBeanMethods = false)
public class ThreadPoolTaskConfig {

    /**
     * @formatter:off
     * 新任务提交时：若当前线运行的程数量小于核心线程数，则创建一条新线程;
     * 若已经超过核心线程数，则先放入队列中； 队列满后，创建新线程;
     * 当线程总数等于最大线程数时，则执行拒绝策略
     *
     * AbortPolicy，直接抛出RejectedExecutionException
     * CallerRunsPolicy，直接在主线程中执行
     * DiscardOldestPolicy 抛弃队列头的任务，然后重试execute。
     * DiscardPolicy，直接丢弃
     * @formatter:on
     *
     * @return
     */
    @Primary
    @Bean
    public TaskExecutorAdapter taskExecutor() {
        int corePoolSize = Runtime.getRuntime().availableProcessors();
        ThreadFactory threadFactory = new CustomizableThreadFactory("task-executor-");
        PriorityThreadPoolExecutor executor = new PriorityThreadPoolExecutor(corePoolSize, corePoolSize * 2, 5,
            TimeUnit.MINUTES, new PriorityBlockingQueue<>(1000), threadFactory, new ThreadPoolExecutor.AbortPolicy());
        return new TaskExecutorAdapter(executor);
    }
}
