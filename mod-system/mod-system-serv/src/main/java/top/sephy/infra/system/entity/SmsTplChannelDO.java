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
 * 短信模板发送通道配置
 */
@Schema(description = "系统-短信模板发送通道配置")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_sms_tpl_channel")
public class SmsTplChannelDO extends AbstractAuditableEntity {

    /**
     * 删除标记（0-未删除，非0-已删除）
     */
    @TableLogic(value = "0", delval = "id")
    private Long deleted;
    /**
     * 短信模板id
     */
    @TableField(value = "template_id")
    @Schema(description = "短信模板id")
    private String tplCode;

    /**
     * 用来发送的通道
     */
    @TableField(value = "channel_id")
    @Schema(description = "用来发送的通道")
    private Long channelId;

    /**
     * 是否使用模板发送短信
     */
    @TableField(value = "use_template")
    @Schema(description = "是否使用模板发送短信")
    private Boolean useTemplate;

    /**
     * 通道发送配置
     */
    @TableField(value = "channel_send_config")
    @Schema(description = "通道发送配置")
    private String channelSendConfig;
}