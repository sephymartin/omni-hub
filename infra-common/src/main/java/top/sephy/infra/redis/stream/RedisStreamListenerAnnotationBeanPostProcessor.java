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

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.aop.framework.AopInfrastructureBean;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.beans.factory.config.EmbeddedValueResolver;
import org.springframework.beans.factory.support.MergedBeanDefinitionPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.Record;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.lang.Nullable;
import org.springframework.messaging.handler.annotation.support.DefaultMessageHandlerMethodFactory;
import org.springframework.messaging.handler.annotation.support.MessageHandlerMethodFactory;
import org.springframework.messaging.handler.invocation.InvocableHandlerMethod;
import org.springframework.util.StringUtils;
import org.springframework.util.StringValueResolver;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.redis.stream.annotation.RedisStreamListener;
import top.sephy.infra.redis.stream.annotation.RedisStreamListeners;

@Slf4j
public class RedisStreamListenerAnnotationBeanPostProcessor<S, V extends Record<S, ?>> implements
    MergedBeanDefinitionPostProcessor, Ordered, BeanFactoryAware, SmartInitializingSingleton, EnvironmentAware {

    private final MessageHandlerMethodFactoryAdapter messageHandlerMethodFactory =
        new MessageHandlerMethodFactoryAdapter();

    private RedisTemplate<java.lang.String, Object> redisTemplate;

    private StreamMessageListenerContainer<S, V> container;

    private Environment environment;

    @Nullable
    private BeanFactory beanFactory;

    @Nullable
    private StringValueResolver embeddedValueResolver;

    private final Set<Class<?>> nonAnnotatedClasses = Collections.newSetFromMap(new ConcurrentHashMap<>(64));

    public RedisStreamListenerAnnotationBeanPostProcessor(RedisTemplate<java.lang.String, Object> redisTemplate,
        StreamMessageListenerContainer<S, V> container) {
        this.redisTemplate = redisTemplate;
        this.container = container;
    }

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }

    /**
     * Set the {@link MessageHandlerMethodFactory} to use to configure the message listener responsible to serve an
     * endpoint detected by this processor.
     * <p>
     * By default, {@link DefaultMessageHandlerMethodFactory} is used and it can be configured further to support
     * additional method arguments or to customize conversion and validation support. See
     * {@link DefaultMessageHandlerMethodFactory} Javadoc for more details.
     */
    public void setMessageHandlerMethodFactory(MessageHandlerMethodFactory messageHandlerMethodFactory) {
        this.messageHandlerMethodFactory.setMessageHandlerMethodFactory(messageHandlerMethodFactory);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
        if (beanFactory instanceof ConfigurableBeanFactory) {
            this.embeddedValueResolver = new EmbeddedValueResolver((ConfigurableBeanFactory)beanFactory);
        }
    }

    @Override
    public void afterSingletonsInstantiated() {
        // Remove resolved singleton classes from cache
        this.nonAnnotatedClasses.clear();
    }

    @Override
    public void postProcessMergedBeanDefinition(RootBeanDefinition beanDefinition, Class<?> beanType,
        java.lang.String beanName) {}

    @Override
    public Object postProcessBeforeInitialization(Object bean, java.lang.String beanName) throws BeansException {
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, java.lang.String beanName) throws BeansException {
        if (bean instanceof AopInfrastructureBean || bean instanceof StreamMessageListenerContainer) {
            // Ignore AOP infrastructure such as scoped proxies.
            return bean;
        }

        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(bean);
        if (!this.nonAnnotatedClasses.contains(targetClass)
            && AnnotationUtils.isCandidateClass(targetClass, RedisStreamListener.class)) {
            Map<Method, Set<RedisStreamListener>> annotatedMethods = MethodIntrospector.selectMethods(targetClass,
                (MethodIntrospector.MetadataLookup<Set<RedisStreamListener>>)method -> {
                    Set<RedisStreamListener> listenerMethods = AnnotatedElementUtils
                        .getMergedRepeatableAnnotations(method, RedisStreamListener.class, RedisStreamListeners.class);
                    return (!listenerMethods.isEmpty() ? listenerMethods : null);
                });
            if (annotatedMethods.isEmpty()) {
                this.nonAnnotatedClasses.add(targetClass);
                if (log.isTraceEnabled()) {
                    log.trace("No @RedisStreamListener annotations found on bean type: " + targetClass);
                }
            } else {
                // Non-empty set of methods
                annotatedMethods.forEach(
                    (method, listeners) -> listeners.forEach(listener -> processListener(listener, method, bean)));
                if (log.isDebugEnabled()) {
                    log.debug(annotatedMethods.size() + " @RedisStreamListener methods processed on bean '" + beanName
                        + "': " + annotatedMethods);
                }
            }
        }
        return bean;
    }

    /**
     * Process the given {@link RedisStreamListener} annotation on the given method, registering a corresponding
     * endpoint for the given bean instance.
     * 
     * @param redisStreamListener the annotation to process
     * @param mostSpecificMethod the annotated method
     * @param bean the instance to invoke the method on = * @see JmsListenerEndpointRegistrar#registerEndpoint
     */
    protected void processListener(RedisStreamListener redisStreamListener, Method mostSpecificMethod, Object bean) {
        Method invocableMethod = AopUtils.selectInvocableMethod(mostSpecificMethod, bean.getClass());
        RedisStreamListenerAdapter adapter = new RedisStreamListenerAdapter(
            this.messageHandlerMethodFactory.createInvocableHandlerMethod(bean, invocableMethod));

        java.lang.String stream = redisStreamListener.stream();

        java.lang.String group = redisStreamListener.group();
        if (!StringUtils.hasText(group)) {
            group = environment.getProperty("spring.application.name");
        }

        java.lang.String consumer = redisStreamListener.consumer();
        if (!StringUtils.hasText(consumer)) {
            try {
                consumer = InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                consumer = "unknown";
            }
        }

        try {
            redisTemplate.opsForStream().createGroup(stream, group);
        } catch (Exception ex) {
            log.warn("create group failed, stream: {}, group: {}", stream, group);
        }

        container.receiveAutoAck(Consumer.from(group, consumer),
            (StreamOffset<S>)StreamOffset.create(stream, ReadOffset.lastConsumed()), (StreamListener<S, V>)adapter);
    }

    @Nullable
    private java.lang.String resolve(java.lang.String value) {
        return (this.embeddedValueResolver != null ? this.embeddedValueResolver.resolveStringValue(value) : value);
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    private class MessageHandlerMethodFactoryAdapter implements MessageHandlerMethodFactory {

        @Nullable
        private MessageHandlerMethodFactory messageHandlerMethodFactory;

        public void setMessageHandlerMethodFactory(MessageHandlerMethodFactory messageHandlerMethodFactory) {
            this.messageHandlerMethodFactory = messageHandlerMethodFactory;
        }

        @Override
        public InvocableHandlerMethod createInvocableHandlerMethod(@NonNull Object bean, @NonNull Method method) {
            return getMessageHandlerMethodFactory().createInvocableHandlerMethod(bean, method);
        }

        private MessageHandlerMethodFactory getMessageHandlerMethodFactory() {
            if (this.messageHandlerMethodFactory == null) {
                this.messageHandlerMethodFactory = createDefaultHandlerMethodFactory();
            }
            return this.messageHandlerMethodFactory;
        }

        private MessageHandlerMethodFactory createDefaultHandlerMethodFactory() {
            DefaultMessageHandlerMethodFactory defaultFactory = new DefaultMessageHandlerMethodFactory();
            if (beanFactory != null) {
                defaultFactory.setBeanFactory(beanFactory);
            }
            defaultFactory.afterPropertiesSet();
            return defaultFactory;
        }
    }
}