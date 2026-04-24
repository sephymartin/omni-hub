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
package top.sephy.infra.provider;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.option.DictEntry;
import top.sephy.infra.option.DictEntryListProvider;
import top.sephy.infra.system.consts.OptionsTypeConstants;
import top.sephy.infra.system.dao.SysDeptDao;

@RequiredArgsConstructor
@Component
public class SysDeptDictProvider implements DictEntryListProvider<Long, String> {

    private final SysDeptDao sysDeptDao;

    @Override
    public String getType() {
        return OptionsTypeConstants.SYS_DEPT;
    }

    @Override
    public List<DictEntry<Long, String>> getOptions() {
        return sysDeptDao.selectAll().stream()
            .map(src -> new DictEntry<>(src.getId(), src.getDeptLabel(), Boolean.FALSE, OptionsTypeConstants.SYS_DEPT))
            .collect(Collectors.toList());
    }
}
