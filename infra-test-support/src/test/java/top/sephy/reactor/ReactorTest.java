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
package top.sephy.reactor;

import java.util.function.Function;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.StepVerifierOptions;
import reactor.util.context.Context;

public class ReactorTest {

    @Test
    public void test() {
        StepVerifier.create(Mono.just(1).map(new Function<Integer, Integer>() {
            @Override
            public Integer apply(Integer integer) {
                System.out.println("map called");
                return integer + 10;
            }
        }).filter(new Predicate<Integer>() {
            @Override
            public boolean test(Integer integer) {
                System.out.println("filter called");
                return integer < 10;
            }
        }).filter(new Predicate<Integer>() {
            @Override
            public boolean test(Integer integer) {
                System.out.println("filter2 called");
                return integer > 10;
            }
        }).switchIfEmpty(Mono.just(1)), StepVerifierOptions.create().withInitialContext(Context.of("thing1", "thing2")))
            .expectAccessibleContext().contains("thing1", "thing2").then().expectNext(1).verifyComplete();

    }
}
