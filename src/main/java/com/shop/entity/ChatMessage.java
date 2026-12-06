package com.shop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服消息实体，对应数据库 chat_message 表。
 */
@Data
public class ChatMessage {

    /** 消息主键。 */
    private Long id;

    /** 所属用户 ID。 */
    private Long userId;

    /** 消息角色：user 表示用户，bot 表示客服。 */
    private String role;

    /** 消息正文。 */
    private String content;

    /** 消息产生时间。 */
    private LocalDateTime createTime;
}
