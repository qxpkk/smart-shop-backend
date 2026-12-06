package com.shop;

import com.shop.entity.ChatMessage;
import com.shop.service.ChatRuleService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 智能客服规则引擎单元测试。
 */
class ChatRuleServiceTest {

    /** 被测规则服务不依赖数据库，可直接实例化。 */
    private final ChatRuleService ruleService = new ChatRuleService();

    /** 常见客服主题应命中对应规则。 */
    @Test
    void shouldMatchCommonCustomerServiceTopics() {
        assertTrue(ruleService.reply("优惠券怎么领取？", List.of()).matched());
        assertTrue(ruleService.reply("订单什么时候发货？", List.of()).matched());
        assertTrue(ruleService.reply("我想申请退货", List.of()).matched());
        assertTrue(ruleService.reply("转人工客服", List.of()).matched());
    }

    /** 省略主语的简单追问应继承上一轮优惠券上下文。 */
    @Test
    void shouldUsePreviousTopicForSimpleFollowUp() {
        ChatMessage previousReply = new ChatMessage();
        previousReply.setRole("bot");
        previousReply.setContent("优惠券可在优惠券页面领取。");

        ChatRuleService.RuleReply reply = ruleService.reply("怎么用？", List.of(previousReply));

        assertTrue(reply.matched());
        assertTrue(reply.reply().contains("有效期内"));
    }

    /** 无法识别的主题应进入兜底话术并返回未命中状态。 */
    @Test
    void shouldFallbackForUnknownQuestion() {
        ChatRuleService.RuleReply reply = ruleService.reply("火星天气怎么样？", List.of());

        assertFalse(reply.matched());
        assertTrue(reply.reply().contains("暂时还没有完全理解"));
    }
}
