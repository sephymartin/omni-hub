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
package top.sephy.infra.system.leaf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.InitializingBean;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.system.api.IdGenerator;
import top.sephy.infra.system.dto.IdInitDTO;
import top.sephy.infra.system.entity.LeafAllocDO;

/**
 * 参考美团leaf 号段实现
 */
@Slf4j
@RequiredArgsConstructor
public class SegmentIdGeneratorImpl implements IdGenerator, InitializingBean {
    /**
     * 最大步长不超过100,0000
     */
    private static final int MAX_STEP = 1000000;
    /**
     * 一个Segment维持时间为15分钟
     */
    private static final long SEGMENT_DURATION = 15 * 60 * 1000L;

    private final ExecutorService service = new ThreadPoolExecutor(5, Integer.MAX_VALUE, 60L, TimeUnit.SECONDS,
        new SynchronousQueue<>(), new UpdateThreadFactory());

    private final ScheduledExecutorService scheduledExecutorService =
        Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable);
            t.setName("SegmentIdGenerator-SyncCache-thread");
            t.setDaemon(true);
            return t;
        });

    private volatile boolean initOK = false;

    private final Map<String, SegmentBuffer> cache = new ConcurrentHashMap<>();

    private final LeafProperties leafProperties;

    private final LeafAllocService leafAllocService;

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("SegmentIdGenerator Init ...");
        // 确保加载到kv后才初始化成功
        initIds(leafProperties.getInitIds());
        updateCacheFromDbAtEveryMinute();
        initOK = true;
    }

    public static class UpdateThreadFactory implements ThreadFactory {

        private static int threadInitNumber = 0;

        private static synchronized int nextThreadNum() {
            return threadInitNumber++;
        }

        @Override
        public Thread newThread(Runnable runnable) {
            return new Thread(runnable, "SegmentIdGenerator-Update-" + nextThreadNum());
        }
    }

    private void updateCacheFromDbAtEveryMinute() {
        scheduledExecutorService.scheduleWithFixedDelay(this::updateCacheFromDb, 60, 60, TimeUnit.SECONDS);
    }

    private synchronized void updateCacheFromDb() {
        log.info("update cache from db");
        try {
            List<String> dbTags = leafAllocService.getAllTags();
            if (dbTags == null || dbTags.isEmpty()) {
                return;
            }
            List<String> cacheTags = new ArrayList<>(cache.keySet());
            Set<String> insertTagsSet = new HashSet<>(dbTags);
            Set<String> removeTagsSet = new HashSet<>(cacheTags);
            // db中新加的tags灌进cache
            for (String tmp : cacheTags) {
                // 移除已经存在的，剩下的就是需要准备放到cache中的
                insertTagsSet.remove(tmp);
            }

            // 初始化
            for (String tag : insertTagsSet) {
                SegmentBuffer buffer = new SegmentBuffer();
                buffer.setKey(tag);
                Segment segment = buffer.getCurrent();
                segment.setValue(new AtomicLong(0));
                segment.setMax(0);
                segment.setStep(0);
                cache.put(tag, buffer);
                log.info("Add tag {} from db to IdCache, SegmentBuffer {}", tag, buffer);
            }
            // cache中已失效的tags从cache删除
            for (String tmp : dbTags) {
                // 移除已经存在的，剩下的就是需要从cache中删除的
                removeTagsSet.remove(tmp);
            }
            for (String tag : removeTagsSet) {
                cache.remove(tag);
                log.info("Remove tag {} from IdCache", tag);
            }
        } catch (Exception e) {
            log.warn("update cache from db exception", e);
        }
    }

    @Override
    public void initIds(Map<String, IdInitDTO> keyMap) {
        if (keyMap != null && !keyMap.isEmpty()) {
            for (Map.Entry<String, IdInitDTO> entry : keyMap.entrySet()) {
                leafAllocService.initId(entry.getValue());
            }
        }
        updateCacheFromDb();
    }

    @Override
    public long getNextId(final String key) {
        if (!initOK) {
            throw new SystemException("ID 生成失败");
        }
        if (cache.containsKey(key)) {
            SegmentBuffer buffer = cache.get(key);
            if (!buffer.isInitOk()) {
                synchronized (buffer) {
                    if (!buffer.isInitOk()) {
                        try {
                            updateSegmentFromDb(key, buffer.getCurrent());
                            log.info("Init buffer. Update leafkey {} {} from db", key, buffer.getCurrent());
                            buffer.setInitOk(true);
                        } catch (Exception e) {
                            log.warn("Init buffer {} exception", buffer.getCurrent(), e);
                        }
                    }
                }
            }
            return getIdFromSegmentBuffer(cache.get(key));
        }
        log.error("数据库中不存在【" + key + "】的序列信息");
        throw new SystemException("ID 生成失败");
    }

    public void updateSegmentFromDb(String key, Segment segment) {
        SegmentBuffer buffer = segment.getBuffer();
        LeafAllocDO leafAllocDO;
        if (!buffer.isInitOk()) {
            leafAllocDO = leafAllocService.updateMaxIdAndGetLeafAlloc(key);
            buffer.setStep(leafAllocDO.getStep());
            buffer.setMinStep(leafAllocDO.getStep());// leafAlloc中的step为DB中的step
        } else if (buffer.getUpdateTimestamp() == 0) {
            leafAllocDO = leafAllocService.updateMaxIdAndGetLeafAlloc(key);
            buffer.setUpdateTimestamp(System.currentTimeMillis());
            buffer.setStep(leafAllocDO.getStep());
            buffer.setMinStep(leafAllocDO.getStep());// leafAlloc中的step为DB中的step
        } else {
            long duration = System.currentTimeMillis() - buffer.getUpdateTimestamp();
            int nextStep = buffer.getStep();
            if (duration < SEGMENT_DURATION) {
                if (nextStep * 2 > MAX_STEP) {
                    // do nothing
                } else {
                    nextStep *= 2;
                }
            } else if (duration < SEGMENT_DURATION * 2) {
                // do nothing with nextStep
            } else {
                nextStep = nextStep / 2 >= buffer.getMinStep() ? nextStep / 2 : nextStep;
            }
            log.info("leafKey[{}], step[{}], duration[{}mins], nextStep[{}]", key, buffer.getStep(),
                String.format("%.2f", ((double)duration / (1000 * 60))), nextStep);
            leafAllocDO = leafAllocService.updateMaxIdByCustomStepAndGetLeafAlloc(key, nextStep);
            buffer.setUpdateTimestamp(System.currentTimeMillis());
            buffer.setStep(nextStep);
            buffer.setMinStep(leafAllocDO.getStep());// leafAlloc的step为DB中的step
        }
        // must set value before set max
        long value = leafAllocDO.getMaxId() - buffer.getStep();
        segment.getValue().set(value);
        segment.setMax(leafAllocDO.getMaxId());
        segment.setStep(buffer.getStep());
    }

    public long getIdFromSegmentBuffer(final SegmentBuffer buffer) {
        while (true) {
            buffer.rLock().lock();
            try {
                final Segment segment = buffer.getCurrent();
                if (!buffer.isNextReady() && (segment.getIdle() < 0.9 * segment.getStep())
                    && buffer.getThreadRunning().compareAndSet(false, true)) {
                    service.execute(() -> {
                        Segment next = buffer.getSegments()[buffer.nextPos()];
                        boolean updateOk = false;
                        try {
                            updateSegmentFromDb(buffer.getKey(), next);
                            updateOk = true;
                            log.info("update segment {} from db {}", buffer.getKey(), next);
                        } catch (Exception e) {
                            log.warn(buffer.getKey() + " updateSegmentFromDb exception", e);
                        } finally {
                            if (updateOk) {
                                buffer.wLock().lock();
                                buffer.setNextReady(true);
                                buffer.getThreadRunning().set(false);
                                buffer.wLock().unlock();
                            } else {
                                buffer.getThreadRunning().set(false);
                            }
                        }
                    });
                }
                long value = segment.getValue().getAndIncrement();
                if (value < segment.getMax()) {
                    return value;
                }
            } finally {
                buffer.rLock().unlock();
            }
            waitAndSleep(buffer);
            buffer.wLock().lock();
            try {
                final Segment segment = buffer.getCurrent();
                long value = segment.getValue().getAndIncrement();
                if (value < segment.getMax()) {
                    return value;
                }
                if (buffer.isNextReady()) {
                    buffer.switchPos();
                    buffer.setNextReady(false);
                } else {
                    log.error("Both two segments in {} are not ready!", buffer);
                    throw new SystemException("ID 生成失败");
                }
            } finally {
                buffer.wLock().unlock();
            }
        }
    }

    private void waitAndSleep(SegmentBuffer buffer) {
        int roll = 0;
        while (buffer.getThreadRunning().get()) {
            roll += 1;
            if (roll > 10000) {
                try {
                    TimeUnit.MILLISECONDS.sleep(10);
                    break;
                } catch (InterruptedException e) {
                    log.warn("Thread {} Interrupted", Thread.currentThread().getName());
                    break;
                }
            }
        }
    }
}
