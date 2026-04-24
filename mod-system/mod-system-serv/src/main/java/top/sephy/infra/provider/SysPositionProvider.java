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
import top.sephy.infra.system.dao.SysPositionDao;

@Component
@RequiredArgsConstructor
public class SysPositionProvider implements DictEntryListProvider<Long, String> {

    private final SysPositionDao sysPositionDao;

    @Override
    public String getType() {
        return OptionsTypeConstants.SYS_POSITION;
    }

    @Override
    public List<DictEntry<Long, String>> getOptions() {
        return sysPositionDao.selectAll().stream().map(src -> new DictEntry<>(src.getId(), src.getPositionLabel(),
            src.getDeleted() > 0, OptionsTypeConstants.SYS_POSITION)).collect(Collectors.toList());
    }
}
