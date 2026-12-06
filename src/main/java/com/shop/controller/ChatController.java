package com.shop.controller;

import com.shop.common.Result;
import com.shop.common.UserContext;
import com.shop.dto.ChatRequest;
import com.shop.entity.ChatMessage;
import com.shop.service.ChatService;
import com.shop.vo.ChatReplyVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 智能客服接口。
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /** 发送一条客服咨询并获取回复。 */
    @PostMapping
    public Result<ChatReplyVO> send(@Valid @RequestBody ChatRequest request) {
        return Result.success(chatService.send(UserContext.getUserId(), request.getMessage()));
    }

    /** 获取当前用户的最近对话历史。 */
    @GetMapping("/history")
    public Result<List<ChatMessage>> history() {
        return Result.success(chatService.history(UserContext.getUserId()));
    }
}
