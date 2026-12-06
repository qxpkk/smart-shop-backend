package com.shop.service.impl;

import com.shop.aiTools.CouponTools;
import com.shop.aiTools.OrderTools;
import com.shop.aiTools.ProductTools;
import com.shop.aiTools.UserAddressTools;
import com.shop.entity.ChatMessage;
import com.shop.mapper.ChatMessageMapper;
import com.shop.service.ChatService;
import com.shop.vo.ChatReplyVO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageMapper chatMessageMapper;
    private final ChatClient chatClient;
    private final CouponTools couponTools;
    private final OrderTools orderTools;
    private final ProductTools productTools;
    private final UserAddressTools userAddressTools;

    @Override
    public ChatReplyVO send(Long userId, String message) {
        // 1. 保存用户消息
        saveMessage(userId, "user", message);

        String reply = chatClient.prompt()
                .user(message)
                .tools(couponTools, orderTools, productTools, userAddressTools)
                .advisors(a -> a.param("chat_memory_conversation_id", userId.toString()))
                .call()
                .content();

        saveMessage(userId, "bot", reply);
        return new ChatReplyVO(reply, List.of());
    }

    @Override
    public List<ChatMessage> history(Long userId) {
        List<ChatMessage> messages = new ArrayList<>(
                chatMessageMapper.selectRecent(userId, 20));
        Collections.reverse(messages);
        return messages;
    }

    private void saveMessage(Long userId, String role, String content) {
        ChatMessage m = new ChatMessage();
        m.setUserId(userId);
        m.setRole(role);
        m.setContent(content);
        chatMessageMapper.insert(m);
    }
}