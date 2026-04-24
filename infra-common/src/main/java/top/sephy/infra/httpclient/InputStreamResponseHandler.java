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
package top.sephy.infra.httpclient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.hc.client5.http.impl.classic.AbstractHttpClientResponseHandler;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;

/**
 * @author sephy
 * @create 2019-10-22 16:41
 */
public class InputStreamResponseHandler extends AbstractHttpClientResponseHandler<InputStream> {

    public static final InputStreamResponseHandler INSTANCE = new InputStreamResponseHandler();

    @Override
    public InputStream handleEntity(HttpEntity entity) throws IOException {
        return new ByteArrayInputStream(EntityUtils.toByteArray(entity));
    }
}