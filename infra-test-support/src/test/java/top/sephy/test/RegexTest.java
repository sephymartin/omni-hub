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
package top.sephy.test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 *
 * @see io.debezium.transforms.ByLogicalTableRouter
 */
public class RegexTest {

    @Test
    void test() {
        Pattern topicRegexPattern = Pattern.compile("(\\S+)\\.(\\S+)\\.(\\S+)");
        Matcher matcher = topicRegexPattern.matcher("topicPrefix.database.schema");
        Assertions.assertTrue(matcher.matches());
        Assertions.assertEquals(matcher.replaceFirst("$0"), "topicPrefix.database.schema");
        Assertions.assertEquals(matcher.replaceFirst("$1"), "topicPrefix");
        Assertions.assertEquals(matcher.replaceFirst("$2"), "database");
        Assertions.assertEquals(matcher.replaceFirst("$3"), "schema");
        Assertions.assertEquals(matcher.replaceFirst("$1.$2.debezium_cdc"), "topicPrefix.database.debezium_cdc");

        matcher = topicRegexPattern.matcher("topicPrefix");
        Assertions.assertFalse(matcher.matches());

        matcher = topicRegexPattern.matcher("debeziumdemo.qnvip-rent.rent_order");
        Assertions.assertTrue(matcher.matches());
        Assertions.assertEquals(matcher.replaceFirst("$0"), "debeziumdemo.qnvip-rent.rent_order");
        Assertions.assertEquals(matcher.replaceFirst("$1"), "debeziumdemo");
        Assertions.assertEquals(matcher.replaceFirst("$2"), "qnvip-rent");
        Assertions.assertEquals(matcher.replaceFirst("$3"), "rent_order");
        Assertions.assertEquals(matcher.replaceFirst("$1.$2.debezium_cdc"), "debeziumdemo.qnvip-rent.debezium_cdc");

        matcher = topicRegexPattern.matcher("topicPrefix");
        Assertions.assertFalse(matcher.matches());
    }
}
