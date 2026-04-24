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
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.sephy.infra.entity.AbstractAuditableEntity;

/**
 * 短信发送记录
 */
@Schema(description = "系统-短信发送记录")
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_sms_message")
public class SmsMessageDO extends AbstractAuditableEntity {
    /**
     * 发送的手机号码
     */
    @TableField(value = "mobile")
    @Schema(description = "发送的手机号码")
    private String mobile;

    @TableField(value = "template_key")
    @Schema(description = "")
    private String templateKey;

    /**
     * 短信内容
     */
    @TableField(value = "message")
    @Schema(description = "短信内容")
    private String message;

    /**
     * 发送状态, 0-未发送, 1-指令发送成功, 2-指令发送成功
     */
    @TableField(value = "send_status")
    @Schema(description = "发送状态, 0-未发送, 1-指令发送成功, 2-指令发送成功")
    private Integer sendStatus;

    /**
     * 通道发送状态, 0-初始值(未知), 1-成功, 2-失败
     */
    @TableField(value = "deliver_result")
    @Schema(description = "通道发送状态结果")
    private String deliverResult;

    /**
     * 错误信息
     */
    @TableField(value = "error")
    @Schema(description = "错误信息")
    private String error;

    /**
     * 发送通道
     */
    @TableField(value = "channel")
    @Schema(description = "发送通道")
    private String channel;

    /**
     * 通道ID
     */
    @TableField(value = "channel_no")
    @Schema(description = "通道ID")
    private String channelNo;
}