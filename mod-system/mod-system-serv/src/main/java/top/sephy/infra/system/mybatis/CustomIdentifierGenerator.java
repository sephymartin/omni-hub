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
package top.sephy.infra.system.mybatis;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.jdbc.core.JdbcOperations;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;

import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.api.IdGenerator;
import top.sephy.infra.system.dto.IdInitDTO;

@RequiredArgsConstructor
@Slf4j
public class CustomIdentifierGenerator implements IdentifierGenerator, ApplicationListener<ContextRefreshedEvent> {

    @Lazy
    @Resource
    private IdGenerator idGenerator;

    private final JdbcOperations jdbcOperations;

    @Override
    public Number nextId(Object entity) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entity.getClass());
        return idGenerator.getNextId(tableInfo.getTableName());
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        Map<String, IdInitDTO> map = new HashMap<>();
        for (TableInfo tableInfo : TableInfoHelper.getTableInfos()) {
            if (tableInfo.havePK() && tableInfo.getIdType() == IdType.ASSIGN_ID) {
                log.info("init id for table: {}", tableInfo.getTableName());
                String sql = "select ifnull(max(" + tableInfo.getKeyColumn() + "), 0) from " + tableInfo.getTableName();
                long maxId = jdbcOperations.queryForObject(sql, Long.class);
                map.put(tableInfo.getTableName(), new IdInitDTO(tableInfo.getTableName(), maxId, 100, ""));
            }
        }
        idGenerator.initIds(map);
    }
}
