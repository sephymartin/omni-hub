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
package top.sephy.infra.common.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import top.sephy.infra.concurrent.PriorityCallableWrapper;
import top.sephy.infra.concurrent.PriorityRunnableWrapper;
import top.sephy.infra.concurrent.PriorityThreadPoolExecutor;
import top.sephy.infra.concurrent.TaskPriority;

/**
 * @author sephy
 * @date 2022-04-30 22:52
 */
public class PriorityThreadPoolExecutorTest {

    public static void main(String[] args) throws Exception {

        PriorityBlockingQueue<Runnable> queue = new PriorityBlockingQueue<>(1000);
        CustomizableThreadFactory threadFactory = new CustomizableThreadFactory();
        threadFactory.setThreadNamePrefix("test-priority-threads-");
        PriorityThreadPoolExecutor executor = new PriorityThreadPoolExecutor(1, 1, 60, TimeUnit.SECONDS, queue,
            threadFactory, new ThreadPoolExecutor.AbortPolicy());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    TimeUnit.SECONDS.sleep(5L);
                    System.out.println("none priority task");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        executor.submit(new PriorityCallableWrapper(new Callable<Void>() {
            @Override
            public Void call() {
                try {
                    TimeUnit.SECONDS.sleep(5L);
                    System.out.println("low priority task");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                return null;
            }
        }, TaskPriority.LOW, null));

        executor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    TimeUnit.SECONDS.sleep(5L);
                    System.out.println("medim priority task");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        executor.submit(new PriorityRunnableWrapper(new Runnable() {
            @Override
            public void run() {
                try {
                    TimeUnit.SECONDS.sleep(5L);
                    System.out.println("high priority task");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }, TaskPriority.HIGH, null));

        executor.shutdown();
        executor.awaitTermination(30L, TimeUnit.SECONDS);
    }

}