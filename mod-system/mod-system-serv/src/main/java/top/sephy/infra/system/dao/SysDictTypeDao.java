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

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.NonNull;
import top.sephy.infra.mybatis.plus.CustomBaseMapper;
import top.sephy.infra.system.dto.query.SysDictTypeQuery;
import top.sephy.infra.system.entity.SysDictTypeDO;

/**
 * 字典分类 Dao
 *
 * @author sephy
 */
public interface SysDictTypeDao extends CustomBaseMapper<SysDictTypeDO> {

    /**
     * 根据分类代码查询分类
     *
     * @param typeCode 分类代码
     * @return 字典分类实体，不存在返回 null
     */
    default SysDictTypeDO getByTypeCode(@NonNull String typeCode) {
        return this.selectOne(Wrappers.lambdaQuery(SysDictTypeDO.class).eq(SysDictTypeDO::getTypeCode, typeCode));
    }

    /**
     * 根据父分类代码查询子分类列表
     *
     * @param parentTypeCode 父分类代码，null 或空字符串表示查询顶级分类
     * @return 字典分类列表
     */
    default List<SysDictTypeDO> listByParentTypeCode(String parentTypeCode) {
        if (parentTypeCode == null || parentTypeCode.isEmpty()) {
            return this
                .selectList(
                    Wrappers
                        .lambdaQuery(SysDictTypeDO.class).and(wrapper -> wrapper
                            .isNull(SysDictTypeDO::getParentTypeCode).or().eq(SysDictTypeDO::getParentTypeCode, ""))
                        .orderByAsc(SysDictTypeDO::getSortOrder));
        }
        return this.selectList(Wrappers.lambdaQuery(SysDictTypeDO.class)
            .eq(SysDictTypeDO::getParentTypeCode, parentTypeCode).orderByAsc(SysDictTypeDO::getSortOrder));
    }

    /**
     * 查询所有启用的分类
     *
     * @return 字典分类列表
     */
    default List<SysDictTypeDO> listEnabled() {
        return this.selectList(Wrappers.lambdaQuery(SysDictTypeDO.class).eq(SysDictTypeDO::getEnabled, true)
            .orderByAsc(SysDictTypeDO::getSortOrder));
    }

    /**
     * 查询所有顶级分类（parentTypeCode 为 NULL 或空字符串）
     *
     * @return 字典分类列表
     */
    default List<SysDictTypeDO> listRootTypes() {
        return this.selectList(Wrappers.lambdaQuery(SysDictTypeDO.class).and(
            wrapper -> wrapper.isNull(SysDictTypeDO::getParentTypeCode).or().eq(SysDictTypeDO::getParentTypeCode, ""))
            .orderByAsc(SysDictTypeDO::getSortOrder));
    }

    /**
     * 分页查询字典分类
     *
     * @param page 分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    Page<SysDictTypeDO> queryDictTypes(Page<SysDictTypeDO> page, @Param("query") SysDictTypeQuery query);
}
