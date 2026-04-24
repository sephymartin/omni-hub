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
package top.sephy.infra.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.RunnableFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import lombok.NonNull;

public class PriorityThreadPoolExecutor extends ThreadPoolExecutor {

    public PriorityThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
        PriorityBlockingQueue<Runnable> workQueue, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
    }

    // @Override
    // protected BlockingQueue<Runnable> createQueue(int queueCapacity) {
    // if (queueCapacity > 0) {
    // return new PriorityBlockingQueue<>(queueCapacity);
    // } else {
    // return new SynchronousQueue<>();
    // }
    // }

    @Override
    protected <T> RunnableFuture<T> newTaskFor(Runnable runnable, T value) {
        RunnableFuture<T> runnableFuture = super.newTaskFor(runnable, value);
        TaskPriority taskPriority = TaskPriority.MEDIUM;
        long nanoTime = System.nanoTime();
        if (runnable instanceof PriorityTask) {
            PriorityTask priorityTask = (PriorityTask)runnable;
            taskPriority = priorityTask.getTaskPriority();
            nanoTime = priorityTask.getNanoTime();
        }
        return new PriorityFutureRunnableWrapper<>(runnableFuture, taskPriority, nanoTime);
    }

    @Override
    protected <T> RunnableFuture<T> newTaskFor(Callable<T> callable) {
        RunnableFuture<T> runnableFuture = super.newTaskFor(callable);
        TaskPriority taskPriority = TaskPriority.MEDIUM;
        long nanoTime = System.nanoTime();
        if (callable instanceof PriorityTask) {
            PriorityTask priorityTask = (PriorityTask)callable;
            taskPriority = priorityTask.getTaskPriority();
            nanoTime = priorityTask.getNanoTime();
        }
        return new PriorityFutureRunnableWrapper<>(runnableFuture, taskPriority, nanoTime);
    }

    @Override
    public void execute(@NonNull Runnable command) {
        if (!(command instanceof PriorityTask)) {
            command = new PriorityRunnableWrapper(command, TaskPriority.MEDIUM, System.nanoTime());
        }
        super.execute(command);
    }
}
