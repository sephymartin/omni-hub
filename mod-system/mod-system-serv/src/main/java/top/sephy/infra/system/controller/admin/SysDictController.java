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
package top.sephy.infra.system.controller.admin;

import static top.sephy.infra.consts.URLConstants.ADMIN_API_PREFIX;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.ArrayUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.option.CompositeCachedDictEntryProvider;
import top.sephy.infra.option.DictEntry;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.consts.DictTypeConstants;
import top.sephy.infra.system.dto.SysDictDTO;
import top.sephy.infra.system.dto.cmd.CreateDictItemCmd;
import top.sephy.infra.system.dto.cmd.CreateDictTypeCmd;
import top.sephy.infra.system.dto.cmd.CreateSysDictCmd;
import top.sephy.infra.system.dto.cmd.EditDictItemCmd;
import top.sephy.infra.system.dto.cmd.EditDictTypeCmd;
import top.sephy.infra.system.dto.cmd.EditSysDictCmd;
import top.sephy.infra.system.dto.query.SysDictQuery;
import top.sephy.infra.system.dto.query.SysDictTypeQuery;
import top.sephy.infra.system.entity.SysDictItemDO;
import top.sephy.infra.system.entity.SysDictTypeDO;
import top.sephy.infra.system.service.SysDictService;

@Tag(name = "20. 字典模块")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(ADMIN_API_PREFIX + "/sys/dict")
public class SysDictController {

    private final SysDictService sysDictService;

    private final CompositeCachedDictEntryProvider compositeCachedDictEntryProvider;

    @GetMapping("/types")
    public List<DictEntry<Object, Object>> types() {
        return compositeCachedDictEntryProvider.optionsMap().get(DictTypeConstants.DICT_TYPE_ALL);
    }

    @Operation(summary = "根据字典类型获取字典列表")
    @GetMapping("/getByTypes")
    public Map<String, List<DictEntry<Object, Object>>> getByTypes(@Parameter(description = "字典类型") String[] types) {
        Map<String, List<DictEntry<Object, Object>>> options = compositeCachedDictEntryProvider.optionsMap();
        if (ArrayUtils.isEmpty(types)) {
            return options;
        }
        Map<String, List<DictEntry<Object, Object>>> map = new LinkedHashMap<>();
        for (String type : types) {
            map.put(type, options.get(type));
        }
        return map;
    }

    @Operation(summary = "20. 分页查询字典列表")
    @PostMapping("/query")
    public PagingResult<SysDictDTO> query(@RequestBody(required = false) SysDictQuery query) {
        return sysDictService.querySysDictDTO(query);
    }

    @Operation(summary = "30. 添加字典")
    @PostMapping("/add")
    public void addDict(@RequestBody CreateSysDictCmd cmd) {
        sysDictService.addDict(cmd);
    }

    @Operation(summary = "40. 更新字典")
    @PostMapping("/update")
    public void updateDict(@RequestBody EditSysDictCmd cmd) {
        sysDictService.updateDict(cmd);
    }

    @Operation(summary = "50. 删除字典")
    @PostMapping("/delete")
    public void deleteDict(@RequestParam @Parameter(description = "要删除的字典 id 数组") Set<Long> dictIds) {
        sysDictService.deleteDict(dictIds);
    }

    // ========== 字典分类 API ==========

    @Operation(summary = "60. 获取字典分类列表")
    @GetMapping("/type/list")
    public List<SysDictTypeDO> listDictTypes() {
        return sysDictService.listAllDictTypes();
    }

    @Operation(summary = "61. 分页查询字典分类列表")
    @PostMapping("/type/query")
    public PagingResult<SysDictTypeDO> queryDictTypes(@RequestBody(required = false) SysDictTypeQuery query) {
        return sysDictService.queryDictTypes(query);
    }

    @Operation(summary = "62. 新增字典分类")
    @PostMapping("/type/add")
    public void addDictType(@Valid @RequestBody CreateDictTypeCmd cmd) {
        sysDictService.createDictType(cmd);
    }

    @Operation(summary = "63. 更新字典分类")
    @PostMapping("/type/update")
    public void updateDictType(@Valid @RequestBody EditDictTypeCmd cmd) {
        sysDictService.updateDictType(cmd);
    }

    @Operation(summary = "64. 删除字典分类")
    @PostMapping("/type/delete")
    public void deleteDictType(@RequestParam @Parameter(description = "分类ID") Long id) {
        sysDictService.deleteDictType(id);
    }

    // ========== 字典明细 API ==========

    @Operation(summary = "70. 获取字典明细列表")
    @GetMapping("/item/list")
    public List<SysDictItemDO> listDictItems(@RequestParam @Parameter(description = "分类代码") String typeCode) {
        return sysDictService.listDictItemsByTypeCode(typeCode);
    }

    @Operation(summary = "71. 新增字典明细")
    @PostMapping("/item/add")
    public void addDictItem(@Valid @RequestBody CreateDictItemCmd cmd) {
        sysDictService.createDictItem(cmd);
    }

    @Operation(summary = "72. 更新字典明细")
    @PostMapping("/item/update")
    public void updateDictItem(@Valid @RequestBody EditDictItemCmd cmd) {
        sysDictService.updateDictItem(cmd);
    }

    @Operation(summary = "73. 删除字典明细")
    @PostMapping("/item/delete")
    public void deleteDictItem(@RequestParam @Parameter(description = "明细ID") Long id) {
        sysDictService.deleteDictItem(id);
    }
}
