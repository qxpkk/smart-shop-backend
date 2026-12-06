package com.shop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 智能客服单次回复结果。
 */
@Data
@AllArgsConstructor
public class ChatReplyVO {

    /** 客服回复正文。 */
    private String reply;

    /** 规则未命中时展示的推荐问题。 */
    private List<String> suggestedQuestions;
}
