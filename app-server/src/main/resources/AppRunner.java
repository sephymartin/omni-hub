/* Copyright 2022-2026 sephy.top
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License. */
package top.sephy;

import java.util.HashMap;
import java.util.Map;

import org.redisson.api.RedissonClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Component
public class AppRunner implements CommandLineRunner {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // @Resource
    // private MobileService mobileService;

    @Override
    public void run(String... args) throws Exception {

        // mobileService.initMobileDocData();

        // mobileService.initMobileSegmentData();

        Map<String, Object> headers = new HashMap<>();
        headers.put("traceId", "123456");
        // RStream<Object, Object> stream = redissonClient.getStream("app:stream:secKill");
        // stream.add(
        // StreamAddArgs.entries(Map.of("payload", "hello world redisson", "headers", JacksonUtils.toJson(headers))));
        // redisTemplate.opsForStream().createGroup("app:stream:secKill", "web-server");
        // redisTemplate.opsForStream().add(MapRecord.create("app:stream:secKill",
        // Map.of("payload", "hello world resttemplate", "headers", JacksonUtils.toJson(headers))));

        GenericMessage message = new GenericMessage("hello world resttemplate", headers);

        // MapRecord<String, String, Object> record = MapRecord.create("app:stream:secKill", map);
        // MapRecord<String, String, Object> record = MapRecord.create("app:stream:secKill", map);
        // stringRedisTemplate.opsForStream().add(StreamRecords.objectBacked(message).withStreamKey("app:stream:secKill"));
    }
}
