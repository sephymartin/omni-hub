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
package top.sephy.infra.system.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import lombok.NonNull;
import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.entity.SysDictItemDO;

/**
 * 字典明细 Dao
 *
 * @author sephy
 */
public interface SysDictItemDao extends CustomBaseMapper<SysDictItemDO> {

    /**
     * 根据分类代码查询所有明细
     *
     * @param typeCode 分类代码
     * @return 字典明细列表
     */
    default List<SysDictItemDO> listByTypeCode(@NonNull String typeCode) {
        return this.selectList(Wrappers.lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode)
            .orderByAsc(SysDictItemDO::getSortOrder));
    }

    /**
     * 根据分类代码和启用状态查询明细
     *
     * @param typeCode 分类代码
     * @param enabled  是否启用
     * @return 字典明细列表
     */
    default List<SysDictItemDO> listByTypeCodeAndEnabled(@NonNull String typeCode, Boolean enabled) {
        return this.selectList(Wrappers.lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode)
            .eq(enabled != null, SysDictItemDO::getEnabled, enabled).orderByAsc(SysDictItemDO::getSortOrder));
    }

    /**
     * 根据分类代码和父明细代码查询子明细列表
     *
     * @param typeCode       分类代码
     * @param parentItemCode 父明细代码，null 或空字符串表示查询顶级明细
     * @return 字典明细列表
     */
    default List<SysDictItemDO> listByParentItemCode(@NonNull String typeCode, String parentItemCode) {
        if (parentItemCode == null || parentItemCode.isEmpty()) {
            return this.selectList(Wrappers
                .lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode).and(wrapper -> wrapper
                    .isNull(SysDictItemDO::getParentItemCode).or().eq(SysDictItemDO::getParentItemCode, ""))
                .orderByAsc(SysDictItemDO::getSortOrder));
        }
        return this.selectList(Wrappers.lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode)
            .eq(SysDictItemDO::getParentItemCode, parentItemCode).orderByAsc(SysDictItemDO::getSortOrder));
    }

    /**
     * 根据分类代码和明细代码查询
     *
     * @param typeCode 分类代码
     * @param itemCode 明细代码
     * @return 字典明细实体，不存在返回 null
     */
    default SysDictItemDO getByTypeCodeAndItemCode(@NonNull String typeCode, @NonNull String itemCode) {
        return this.selectOne(Wrappers.lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode)
            .eq(SysDictItemDO::getItemCode, itemCode));
    }

    /**
     * 查询指定分类下的顶级明细（parentItemCode 为 NULL 或空字符串）
     *
     * @param typeCode 分类代码
     * @return 字典明细列表
     */
    default List<SysDictItemDO> listRootItems(@NonNull String typeCode) {
        return this.selectList(Wrappers.lambdaQuery(SysDictItemDO.class).eq(SysDictItemDO::getTypeCode, typeCode).and(
            wrapper -> wrapper.isNull(SysDictItemDO::getParentItemCode).or().eq(SysDictItemDO::getParentItemCode, ""))
            .orderByAsc(SysDictItemDO::getSortOrder));
    }
}
