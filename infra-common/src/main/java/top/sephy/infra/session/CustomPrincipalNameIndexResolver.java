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
package top.sephy.infra.session;

import java.util.Map;

import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.SingleIndexResolver;

/**
 * 解决默认的 PrincipalNameIndexResolver 在遇到 map 类型的 principal 时，无法获取到 principalName 的问题
 * 
 * @param <S>
 */
public class CustomPrincipalNameIndexResolver<S extends Session> extends SingleIndexResolver<S> {

    private static final String SPRING_SECURITY_CONTEXT = "SPRING_SECURITY_CONTEXT";

    private static final Expression expression = new SpelExpressionParser().parseExpression("authentication?.name");

    public CustomPrincipalNameIndexResolver() {
        super(FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME);
    }

    public String resolveIndexValueFor(S session) {
        String principalName = session.getAttribute(getIndexName());
        if (principalName != null) {
            return principalName;
        }
        Object context = session.getAttribute(SPRING_SECURITY_CONTEXT);
        if (context != null) {
            if (context instanceof Map<?, ?> map) {
                Object authentication = map.get("authentication");
                if (authentication instanceof Map<?, ?> innerMap) {
                    return (String)innerMap.get("name");
                }
            }
            return expression.getValue(context, String.class);
        }
        return null;
    }

}
