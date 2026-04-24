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

import lombok.NonNull;

/**
 * @author sephy
 * @date 2022-04-30 22:24
 */
public class AbstractPriorityTask implements PriorityTask {

    private final TaskPriority taskPriority;

    private final long nanoTime;

    public AbstractPriorityTask(@NonNull PriorityTask priorityTask) {
        this(priorityTask.getTaskPriority(), priorityTask.getNanoTime());
    }

    public AbstractPriorityTask(@NonNull TaskPriority taskPriority, Long nanoTime) {
        this.taskPriority = taskPriority;
        this.nanoTime = nanoTime == null ? System.nanoTime() : nanoTime;
    }

    @Override
    public TaskPriority getTaskPriority() {
        return taskPriority;
    }

    @Override
    public long getNanoTime() {
        return nanoTime;
    }
}
