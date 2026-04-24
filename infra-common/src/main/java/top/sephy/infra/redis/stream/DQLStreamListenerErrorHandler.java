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

import java.nio.charset.StandardCharsets;

import org.springframework.data.redis.connection.stream.ByteRecord;
import org.springframework.data.redis.connection.stream.Record;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.stream.StreamListenerErrorHandler;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DQLStreamListenerErrorHandler implements StreamListenerErrorHandler {

    private final StringRedisTemplate stringRedisTemplate;

    public DQLStreamListenerErrorHandler(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void handleError(ByteRecord record, Throwable t) {
        String streamName = new String(record.getStream(), StandardCharsets.UTF_8);
        String dlqStreamName = streamName + ":dlq";
        log.error("Error occurred while processing record: {}, {}", streamName, record.getId(), t);
        RedisSerializer<String> stringRedisSerializer = RedisSerializer.string();
        Record newRecord = record.withStreamKey(stringRedisSerializer.serialize(dlqStreamName));
        stringRedisTemplate.opsForStream().add(newRecord);
    }
}
