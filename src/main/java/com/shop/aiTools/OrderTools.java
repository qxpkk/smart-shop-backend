package com.shop.aiTools;

import com.shop.common.UserContext;
import com.shop.dto.OrderCreateRequest;
import com.shop.service.OrderService;
import com.shop.vo.OrderVO;
import com.shop.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderTools {

    private final OrderService orderService;

    @Tool(description = """
            查询当前登录用户的订单列表（分页）。只读操作。
            当用户问"我的订单""我买了什么""待发货的订单""订单列表"时调用。
            status 可选值只有："待发货"、"已发货"、"已完成"。
            用户没指定状态就传 null，不要编造其他状态值。
            """)
    public PageResult<OrderVO> queryMyOrders(
            @ToolParam(description = "页码，从 1 开始，默认 1") int page,
            @ToolParam(description = "每页条数，默认 10，最大 50") int size,
            @ToolParam(description = "订单状态筛选，只能是 待发货/已发货/已完成，可选", required = false) String status) {
        Long userId = UserContext.getUserId();
        return orderService.pageForUser(userId, page, size, status);
    }

    @Tool(description = """
            查询当前登录用户某一笔订单的详情。只读操作。
            当用户问"订单详情""这单到哪了""订单号 xxx 什么情况"时调用。
            """)
    public OrderVO queryOrderDetail(
            @ToolParam(description = "订单 ID（数字）") Long id) {
        Long userId = UserContext.getUserId();
        return orderService.detailForUser(userId, id);
    }

    @Tool(description = """
            为当前登录用户创建一笔订单（购买商品）。这是写操作，会扣库存、可能核销优惠券。
            只有当用户明确表示"我要买""下单""帮我买"且商品 ID、数量、收货人、电话、地址都齐了才调用。
            缺少任何必填信息时，先向用户追问，不要编造参数。
            """)
    public OrderVO createOrder(
            @ToolParam(description = "下单请求，包含 productId、quantity、receiverName、receiverPhone、receiverAddress，可选 userCouponId、remark")
            OrderCreateRequest request) {
        Long userId = UserContext.getUserId();
        return orderService.create(userId, request);
    }

    @Tool(description = """
            取消当前登录用户尚未发货的订单。这是写操作。
            只有订单状态为"待发货"时才能取消；已发货/已完成会失败。
            调用前必须向用户确认订单 ID，确认后才能执行。
            """)
    public String cancelOrder(
            @ToolParam(description = "要取消的订单 ID（数字）") Long id) {
        Long userId = UserContext.getUserId();
        orderService.cancel(userId, id);
        return "订单 " + id + " 已取消，库存和优惠券已恢复。";
    }
}