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
package top.sephy.lucene;

import java.util.ArrayList;

import org.apache.lucene.util.RamUsageEstimator;

import com.google.common.collect.Lists;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RamUsageEstimatorTest {

    public static void main(String[] args) {
        // https://segmentfault.com/a/1190000015009289#item-4
        // 计算指定对象及其引用树上的所有对象的综合大小，单位字节
        Long maxValue = Long.MAX_VALUE;
        System.out.println(RamUsageEstimator.sizeOf(maxValue));
        System.out.println(RamUsageEstimator.humanReadableUnits(RamUsageEstimator.sizeOf(maxValue)));

        // 计算指定对象本身在堆空间的大小，单位字节
        System.out.println(RamUsageEstimator.shallowSizeOf(maxValue));
        System.out.println(RamUsageEstimator.humanReadableUnits(RamUsageEstimator.shallowSizeOf(maxValue)));

        ArrayList<String> list = Lists.newArrayList("1", "2", "3");
        log.info("list: {}", list);
    }
}
