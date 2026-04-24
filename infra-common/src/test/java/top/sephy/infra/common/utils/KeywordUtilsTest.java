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
package top.sephy.infra.common.utils;

import java.util.Map;

import com.google.common.collect.Lists;

import top.sephy.infra.utils.KeywordUtils;

class KeywordUtilsTest {

    public static void main(String[] args) {

        Map<Integer, KeywordUtils.KeywordTreeNode> keywordsTree =
            KeywordUtils.constructKeywordsTree(Lists.newArrayList("日本人", "日本鬼子", "哈喽单车", "长春市长", "市民"));

        System.out.println(keywordsTree);

        String searchString = "传说中的日本鬼子";
        System.out.println(searchString + " : " + KeywordUtils.matchKeywords(searchString, keywordsTree));

        searchString = "传说中的日本鬼";
        System.out.println(searchString + " : " + KeywordUtils.matchKeywords(searchString, keywordsTree));

        searchString = "传说中的日本武士";
        System.out.println(searchString + " : " + KeywordUtils.matchKeywords(searchString, keywordsTree));

        searchString = "长春市民爱长春";
        System.out.println(searchString + " : " + KeywordUtils.matchKeywords(searchString, keywordsTree));

    }

}