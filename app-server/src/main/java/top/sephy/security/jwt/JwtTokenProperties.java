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
package top.sephy.security.jwt;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.InitializingBean;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Data;

@Data
public class JwtTokenProperties implements InitializingBean {

    private long accessTokenExpiration;

    private long refreshTokenExpiration;

    private String secret;

    private SecretKey signInKey;

    @Override
    public void afterPropertiesSet() throws Exception {
        byte[] bytes = Decoders.BASE64.decode(secret);
        // SecretKey build = Jwts.SIG.HS256.key().build();
        signInKey = Keys.hmacShaKeyFor(bytes);
    }
}
