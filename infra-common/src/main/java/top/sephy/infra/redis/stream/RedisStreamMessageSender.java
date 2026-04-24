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
package top.sephy.infra.redis.stream;

import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;

import top.sephy.infra.mq.MQMessageSender;

public class RedisStreamMessageSender implements MQMessageSender {

    private StringRedisTemplate stringRedisTemplate;

    public RedisStreamMessageSender(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void send(@NonNull String topic, @NonNull Object message) {
        RedisStreamObject streamObject = new RedisStreamObject(null, message);
        stringRedisTemplate.opsForStream().add(StreamRecords.objectBacked(streamObject).withStreamKey(topic));
    }
}
