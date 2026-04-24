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

/**
 * @author sephy
 * @date 2022-04-30 22:15
 */
public interface PriorityTask extends Comparable<PriorityTask> {

    /**
     * 获取任务优先级
     * 
     * @return
     */
    TaskPriority getTaskPriority();

    /**
     * 获取任务建立时间
     * 
     * @return
     */
    long getNanoTime();

    @Override
    default int compareTo(PriorityTask o) {
        int ret = Integer.compare(this.getTaskPriority().getPriority(), o.getTaskPriority().getPriority());
        if (ret == 0) {
            return Long.compare(this.getNanoTime(), o.getNanoTime());
        }
        return ret;
    }
}
