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
package top.sephy.infra.system.controller;

import static top.sephy.infra.consts.URLConstants.API_PREFIX;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.thread.NamedThreadFactory;

@Slf4j
// @RestController
@RequestMapping(API_PREFIX + "/sse")
public class SseController {

    private Map<String, SseEmitter> sseEmitterMap = new ConcurrentHashMap<>();

    private static final String HEARTBEAT_EVENT = "HEARTBEAT";

    private final ScheduledExecutorService executorService =
        Executors.newScheduledThreadPool(1, new NamedThreadFactory("sse" + "-heartbeat", true));

    @GetMapping(value = "/getEvents", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getEvents(String identity) {
        return sseEmitterMap.computeIfAbsent(identity, k -> {
            SseEmitter sseEmitter = new SseEmitter(30 * 1000L);
            sseEmitter.onCompletion(() -> sseEmitterMap.remove(identity));
            sseEmitter.onError((e) -> sseEmitterMap.remove(identity));
            sseEmitter.onTimeout(() -> sseEmitterMap.remove(identity));
            return sseEmitter;
        });
    }

    @PostConstruct
    public void init() {
        executorService.scheduleWithFixedDelay(() -> {
            log.info("send heartbeat...");
            // 使用 ConcurrentHashMap 的线程安全迭代方式
            for (Map.Entry<String, SseEmitter> entry : sseEmitterMap.entrySet()) {
                try {
                    entry.getValue().send(SseEmitter.event().name(HEARTBEAT_EVENT).data("OK"));
                } catch (Exception e) {
                    log.warn("Failed to send heartbeat to client: {}, removing emitter", entry.getKey(), e);
                    sseEmitterMap.remove(entry.getKey());
                }
            }
        }, 0, 5, java.util.concurrent.TimeUnit.SECONDS);
    }

    @ToString
    @Getter
    public static class SseEmitterWrapper extends SseEmitter {

        private final String identify;

        public SseEmitterWrapper(String identify, long timeout) {
            super(timeout);
            this.identify = identify;
        }
    }
}
