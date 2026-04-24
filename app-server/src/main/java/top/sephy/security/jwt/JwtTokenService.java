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

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JwtTokenService {

    private final JwtTokenProperties tokenProperties;

    private final JwtTokenRepository jwtTokenRepository;

    public JwtTokenService(JwtTokenProperties tokenProperties, JwtTokenRepository jwtTokenRepository) {
        this.tokenProperties = tokenProperties;
        this.jwtTokenRepository = jwtTokenRepository;
    }

    public JwtTokenPair generateTokenPair(Map<String, Object> claims) {

        // todo 基于 jti 版本做黑名单和并发控制
        claims.put("jti", generateJti());
        claims.put("version", 0);

        Date now = new Date();
        String accessToken = Jwts.builder().issuedAt(now)
            .expiration(new Date(now.getTime() + tokenProperties.getAccessTokenExpiration())).claims(claims)
            .signWith(tokenProperties.getSignInKey()).compact();

        String refreshToken = Jwts.builder().issuedAt(now)
            .expiration(new Date(now.getTime() + tokenProperties.getRefreshTokenExpiration())).claims(claims)
            .signWith(tokenProperties.getSignInKey()).compact();

        return new JwtTokenPair(accessToken, refreshToken);
    }

    String generateJti() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public Map<String, Object> parse(String token) {
        try {
            return (Map<String, Object>)Jwts.parser().verifyWith(tokenProperties.getSignInKey()).build().parse(token)
                .getPayload();
        } catch (Exception ex) {
            log.info("Token: {} 解析无效 {}", token, ex.getMessage());
            return null;
        }
    }

    public static void main(String[] args) throws Exception {
        JwtTokenProperties properties = new JwtTokenProperties();
        properties.setAccessTokenExpiration(86400_000);
        properties.setRefreshTokenExpiration(86400_000 * 7);
        properties.setSecret("se+OXZ+FL5jzDWMcXV4doSli9oVZCXQvnj6ox4VgAFYZ8=");
        properties.afterPropertiesSet();

        Date now = new Date();
        String username = "admin";
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("userId", 10001L);

        String accessToken = Jwts.builder().subject(username).claims(claims).issuedAt(now)
            .expiration(new Date(now.getTime() + properties.getAccessTokenExpiration()))
            .signWith(properties.getSignInKey()).compact();

        String refreshToken = Jwts.builder().subject(username).claims(claims).issuedAt(now)
            .expiration(new Date(now.getTime() + properties.getRefreshTokenExpiration()))
            .signWith(properties.getSignInKey()).compact();

        log.info("Access Token: {}", accessToken);
        log.info("Refresh Token: {}", refreshToken);

        // assertj 判断是否为 true
        // AssertJ Jwts.parser().verifyWith(properties.getSignInKey()).build().isSigned(accessToken);
        JwtParser jwtParser = Jwts.parser().verifyWith(properties.getSignInKey()).build();
        log.info("Access Token is signed: {}", jwtParser.isSigned(accessToken));
        log.info("Refresh Token is signed: {}", jwtParser.isSigned(refreshToken));
        Jwt<?, ?> parse = jwtParser.parse(accessToken);
        Header header = parse.getHeader();
        Object payload = parse.getPayload();

        Jwt<?, ?> parse2 = jwtParser.parse(refreshToken);

        System.out.println("");
    }
}
