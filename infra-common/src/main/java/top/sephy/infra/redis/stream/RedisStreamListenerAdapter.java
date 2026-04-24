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

import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.listener.adapter.RedisListenerExecutionFailedException;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.messaging.handler.invocation.InvocableHandlerMethod;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.util.Assert;

public class RedisStreamListenerAdapter implements StreamListener<String, ObjectRecord<String, RedisStreamObject>> {

    private InvocableHandlerMethod handlerMethod;

    public RedisStreamListenerAdapter(InvocableHandlerMethod handlerMethod) {
        this.handlerMethod = handlerMethod;
    }

    private InvocableHandlerMethod getHandlerMethod() {
        Assert.state(this.handlerMethod != null, "No HandlerMethod set");
        return this.handlerMethod;
    }

    @Override
    public void onMessage(ObjectRecord<String, RedisStreamObject> message) {
        InvocableHandlerMethod handlerMethod = getHandlerMethod();
        try {
            RedisStreamObject redisStreamObject = message.getValue();
            handlerMethod.invoke(new GenericMessage<>(redisStreamObject.getPayload(), redisStreamObject.getHeaders()));
        } catch (Exception ex) {
            throw new RedisListenerExecutionFailedException(
                "Listener method '" + handlerMethod.getMethod().toGenericString() + "' threw exception", ex);
        }
    }
}
