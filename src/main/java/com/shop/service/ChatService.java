package com.shop.service;

import com.shop.entity.ChatMessage;
import com.shop.vo.ChatReplyVO;

import java.util.List;

/**
 * 智能客服会话服务。
 */
public interface ChatService {

    /** 处理一次提问，保存双方消息并返回回复。 */
    ChatReplyVO send(Long userId, String message);

    /** 查询当前用户最近的对话历史。 */
    List<ChatMessage> history(Long userId);
}
