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
package top.sephy.infra.system.exception;

import java.io.Serial;

import top.sephy.infra.exception.SystemException;

/**
 * 消息通知异常类
 * 
 * @author sephy
 * @date 2026-03-04
 */
public class NotifyException extends SystemException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String channelCode;
    private final String errorCode;

    public NotifyException(String channelCode, String errorCode, String message) {
        super(message);
        this.channelCode = channelCode;
        this.errorCode = errorCode;
    }

    public NotifyException(String channelCode, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.channelCode = channelCode;
        this.errorCode = errorCode;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
