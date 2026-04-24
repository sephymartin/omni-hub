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
package top.sephy.infra.test;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.Collections;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.redisson.Redisson;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RIdGenerator;
import org.redisson.api.RList;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

public class RedissonTest {

    private static RedissonClient redissonClient;

    @BeforeAll
    public static void init() {
        Config config = new Config();
        config.useSingleServer().setAddress("redis://192.168.2.77:6379").setDatabase(3);
        redissonClient = Redisson.create(config);
    }

    @AfterAll
    public static void shutdown() {
        redissonClient.shutdown();
    }

    // @Test
    public void atomicLongTest() {
        RAtomicLong atomicLong = redissonClient.getAtomicLong("test:atomicLong");
        atomicLong.set(2);
        System.out.println(atomicLong.incrementAndGet());
        atomicLong.expire(Duration.ofMinutes(10));
    }

    // @Test
    public void listTest() {
        RList<Object> list = redissonClient.getList("test:list");
        list.add("testValue1");
        list.add("testValue2");
    }

    // @Test
    public void bucketTest() {
        RBucket<Object> bucket = redissonClient.getBucket("test:bucket");
        bucket.set("testValue");
    }

    // @Test
    public void mapTest() {
        RMap<Object, Object> testMap = redissonClient.getMap("test:map");
        testMap.put("testKey1", "testValue1");
        testMap.put("testKey2", 1);
        testMap.put("testKey3", 2L);
        testMap.put("testKey4", 3.0D);
        testMap.put("testKey5", 4.0F);
        testMap.put("testKey6", true);
        testMap.put("testKey7", Collections.emptyList());
    }

    // @Test
    public void idGeneratorTest() throws Exception {
        RIdGenerator testIdGenerator = redissonClient.getIdGenerator("test:idGenerator");
        for (int i = 0; i < 100; i++) {
            System.out.println(testIdGenerator.nextId());
        }
    }

    public static void main(String[] args) throws IOException {
        FileWriter fileWriter = new FileWriter("/Users/sephy/workspace/jmeter_test/sephy-app/app_user_token.csv", true);
        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
        String token = "";
        if (token != null && token.length() > 0)
            bufferedWriter.write(token + "\n");
        bufferedWriter.close();
        fileWriter.close();
    }
}
