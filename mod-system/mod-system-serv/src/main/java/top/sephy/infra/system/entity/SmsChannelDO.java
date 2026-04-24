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
package top.sephy.infra.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 短信通道配置
 */
@Schema(description = "系统-短信通道配置")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_sms_channel")
public class SmsChannelDO extends AbstractAuditableEntity {

    /**
     * 删除标记（0-未删除，非0-已删除）
     */
    @TableLogic(value = "0", delval = "id")
    private Long deleted;
    /**
     * 短信通道厂商
     */
    @TableField(value = "channel_type")
    @Schema(description = "短信通道厂商")
    private String channelType;

    /**
     * 通道状态,1-开启,0-关闭
     */
    @TableField(value = "channel_status")
    @Schema(description = "通道状态,1-开启,0-关闭")
    private Boolean channelStatus;

    /**
     * 通道配置json
     */
    @TableField(value = "channel_config")
    @Schema(description = "通道配置json")
    private String channelConfig;
}