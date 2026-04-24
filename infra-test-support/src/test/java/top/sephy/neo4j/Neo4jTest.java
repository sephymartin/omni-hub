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
package top.sephy.neo4j;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.extension.ExtendWith;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.autoconfigure.neo4j.Neo4jAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.annotation.Resource;

@TestPropertySource(locations = {"classpath:application-test.properties"})
@SpringBootTest(classes = Neo4jTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ExtendWith(SpringExtension.class)
public class Neo4jTest {

    @Resource
    private Driver driver;

    @Resource
    private JdbcTemplate jdbcTemplate;

    // @Test
    public void test() {
        String sql = """
            SELECT
            	t1.mobile,
            	t1.id_card_no AS idCardNo,
            	t1.user_name AS realName
            FROM
            	jinfu_user_pro.user_inf t1
            	LEFT JOIN (
            	SELECT
            		id_card_no,
            		count(*)\s
            	FROM
            		jinfu_user_pro.user_inf
            	WHERE
            		ID_CARD_NO IS NOT NULL
            	GROUP BY
            		id_card_no
            	HAVING
            		count(*) > 1
            	) t2 ON t1.ID_CARD_NO = t2.id_card_no
            WHERE
            	t2.id_card_no IS NULL
            	AND t1.create_ts >= '2017-10-26 19:22:47'
            ORDER BY
            	t1.create_ts ASC
            """;
        List<User> list = jdbcTemplate.query(sql, new DataClassRowMapper(User.class));
        try (Session session = driver.session()) {
            for (User user : list) {
                String idCardNo = user.idCardNo;
                String mobile = user.mobile;
                String realName = StringUtils.trimToEmpty(user.realName);
                String exp = null;
                if (StringUtils.isNotBlank(mobile) && mobile.length() == 11) {
                    exp = "MERGE (m:Mobile {number:'%s'})".formatted(mobile);
                    session.run(exp);
                }
                if (StringUtils.isNotBlank(idCardNo) && idCardNo.length() == 18) {
                    exp = "MERGE (p:Person {idCardNo:'%s', realName:'%s'})".formatted(idCardNo, realName);
                    session.run(exp);
                    if (StringUtils.isNotBlank(mobile) && mobile.length() == 11) {
                        exp =
                            "MATCH (p:Person), (m:Mobile) WHERE p.idCardNo ='%s' AND m.number='%s' MERGE (person)-[r:USED_MOBILE]->(mobile)"
                                .formatted(idCardNo, mobile) + "";
                        session.run(exp);
                    }
                }
            }
            System.out.println(list.size());
        }
    }

    // @Test
    public void test2() {
        try (Session session = driver.session()) {
            String query = "MATCH (p:Person {idCardNo:'331081199102061231'}) RETURN p";
            Result result = session.run(query);
            System.out.println(result);
        }
    }

    @ImportAutoConfiguration({ //
        Neo4jAutoConfiguration.class, //
        DataSourceAutoConfiguration.class, //
        JdbcTemplateAutoConfiguration.class, //
    })
    @Configuration
    public static class Config {

    }

    public record User(String mobile, String realName, String idCardNo) {
    }
}
