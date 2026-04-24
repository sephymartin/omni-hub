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
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import top.sephy.infra.option.DictEntry;
import top.sephy.infra.option.MultiDictEntryListProvider;
import top.sephy.infra.system.dao.SysDictDao;
import top.sephy.infra.system.entity.SysDictDO;

@RequiredArgsConstructor
@Component
public class SysDictProvider implements MultiDictEntryListProvider<String, String> {

    private final SysDictDao sysDictDao;

    @Override
    public Map<String, List<DictEntry<String, String>>> optionsMap() {
        List<SysDictDO> list = sysDictDao.selectAll();
        return list.stream().map(source -> new DictEntry<>(source.getDictCode(), source.getDictLabel(),
            source.getDisabled(), source.getDictType())).collect(Collectors.groupingBy(DictEntry::getType));
    }

    @Override
    public Set<String> types() {
        return sysDictDao.selectAllTypes().stream().map(SysDictDO::getDictType).collect(Collectors.toSet());
    }
}
