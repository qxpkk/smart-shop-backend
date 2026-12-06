package com.shop.mapper;

import com.shop.entity.ChatMessage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 智能客服消息数据访问接口。
 */
public interface ChatMessageMapper {

    /** 保存一条用户或客服消息。 */
    int insert(ChatMessage chatMessage);

    /** 按时间倒序读取最近若干条消息，用于历史列表和规则上下文。 */
    List<ChatMessage> selectRecent(@Param("userId") Long userId, @Param("limit") int limit);
}
