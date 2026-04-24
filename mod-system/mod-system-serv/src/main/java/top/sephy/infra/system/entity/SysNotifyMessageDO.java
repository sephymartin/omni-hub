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

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 消息通知记录
 */
@Schema(description = "系统-消息通知记录")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_notify_message")
public class SysNotifyMessageDO extends AbstractAuditableEntity {

    /**
     * 通道ID
     */
    @TableField(value = "channel_id")
    @Schema(description = "通道ID")
    private Long channelId;

    /**
     * 通道编码
     */
    @TableField(value = "channel_code")
    @Schema(description = "通道编码")
    private String channelCode;

    /**
     * 模板编码
     */
    @TableField(value = "template_code")
    @Schema(description = "模板编码")
    private String templateCode;

    /**
     * 消息内容
     */
    @TableField(value = "message_content")
    @Schema(description = "消息内容")
    private String messageContent;

    /**
     * 业务类型
     */
    @TableField(value = "biz_type")
    @Schema(description = "业务类型")
    private String bizType;

    /**
     * 业务编号
     */
    @TableField(value = "biz_no")
    @Schema(description = "业务编号")
    private String bizNo;

    /**
     * 发送状态（0-待发送，1-发送中，2-发送成功，3-发送失败）
     */
    @TableField(value = "send_status")
    @Schema(description = "发送状态（0-待发送，1-发送中，2-发送成功，3-发送失败）")
    private Integer sendStatus;

    /**
     * 发送时间
     */
    @TableField(value = "send_time")
    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    /**
     * 错误信息
     */
    @TableField(value = "error_msg")
    @Schema(description = "错误信息")
    private String errorMsg;

    /**
     * 去重过期时间
     */
    @TableField(value = "dedup_expire_time")
    @Schema(description = "去重过期时间")
    private LocalDateTime dedupExpireTime;
}
