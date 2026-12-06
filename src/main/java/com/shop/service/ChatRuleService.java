package com.shop.service;

import com.shop.entity.ChatMessage;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 独立的关键词规则引擎。命中规则时返回固定话术，未命中时给出引导问题。
 */
@Service
public class ChatRuleService {

    /** 未命中规则时给用户展示的推荐问题。 */
    public static final List<String> DEFAULT_SUGGESTIONS = List.of(
            "最近有什么商品推荐？",
            "优惠券怎么使用？",
            "订单一般多久发货？",
            "退换货有什么条件？"
    );

    /**
     * 按优先级匹配问题关键词，并返回是否命中的结果。
     * 人工、售后、物流等明确意图优先于泛化的商品咨询。
     */
    public RuleReply reply(String message, List<ChatMessage> history) {
        String text = message == null ? "" : message.trim().toLowerCase();

        if (containsAny(text, "人工", "真人", "转客服")) {
            return new RuleReply(true,
                    "已为您记录转人工需求。人工客服工作时间为每天 9:00-21:00，繁忙时请稍候。"
                            + "您也可以先描述问题，我会优先帮您处理。");
        }
        if (containsAny(text, "退货", "换货", "退款", "退换")) {
            return new RuleReply(true,
                    "支持 7 天无理由退换货。商品需保持完好、配件齐全，"
                            + "生鲜及已拆封的个护商品除外。您可在订单详情中提交售后申请。");
        }
        if (containsAny(text, "物流", "快递", "发货", "到哪", "配送")) {
            return new RuleReply(true,
                    "订单通常在付款后 48 小时内发货。发货后可在订单详情查看物流单号，"
                            + "一般 2-4 天送达，偏远地区可能延迟。");
        }
        if (containsAny(text, "优惠券", "优惠", "满减", "折扣", "领券")) {
            return new RuleReply(true,
                    "优惠券可在“优惠券”页面领取，结算时达到使用门槛即可抵扣。"
                            + "每张优惠券仅限使用一次，请在有效期内使用，过期后自动失效。");
        }
        if (containsAny(text, "多少钱", "价格", "价钱", "贵", "便宜", "售价")) {
            return new RuleReply(true,
                    "商品售价会实时显示在商品列表中，点击“查看详情”可确认库存与最新价格。"
                            + "如使用优惠券，最终价格会在结算时自动计算。");
        }
        if (containsAny(text, "商品", "产品", "推荐", "有什么", "哪个好", "分类", "规格")) {
            return new RuleReply(true,
                    "您可以根据“数码、家居、食品、美妆、服饰”等分类筛选商品，"
                            + "也可以直接告诉我想要的类别，我会给出选购建议。");
        }
        if (containsAny(text, "你好", "您好", "在吗", "嗨")) {
            return new RuleReply(true, "您好，我是智能购物助手。您想咨询商品、优惠券、订单物流还是售后问题？");
        }

        String contextTopic = resolveFollowUpTopic(text, history);
        if ("coupon".equals(contextTopic)) {
            return new RuleReply(true,
                    "优惠券需要在有效期内使用，并满足对应门槛。每张券仅可使用一次，"
                            + "提交订单时选择可用优惠券即可抵扣。");
        }
        if ("product".equals(contextTopic)) {
            return new RuleReply(true,
                    "您可以在商品页按分类筛选，也可以使用名称搜索。若您告诉我预算和用途，"
                            + "我可以继续帮您缩小范围。");
        }

        return new RuleReply(false,
                "这个问题我暂时还没有完全理解。您可以换个说法，"
                        + "或从下面的问题中选择一个继续咨询。");
    }

    /** 结合上一轮机器人回复，识别“怎么用”这类省略主语的追问。 */
    private String resolveFollowUpTopic(String message, List<ChatMessage> history) {
        boolean followUp = containsAny(message, "怎么用", "如何使用", "有效期", "门槛", "限制", "适合");
        if (!followUp || history == null || history.isEmpty()) {
            return null;
        }
        for (int index = history.size() - 1; index >= 0; index--) {
            ChatMessage item = history.get(index);
            if (!"bot".equals(item.getRole()) || item.getContent() == null) {
                continue;
            }
            if (containsAny(item.getContent(), "优惠券", "满减", "折扣")) {
                return "coupon";
            }
            if (containsAny(item.getContent(), "商品", "分类", "推荐")) {
                return "product";
            }
        }
        return null;
    }

    /** 判断文本中是否包含任一关键词。 */
    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 单次规则匹配结果。
     *
     * @param matched 是否命中明确规则
     * @param reply 客服回复内容
     */
    public record RuleReply(boolean matched, String reply) {
    }
}
